package com.northfield.mortiseid.data.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ProPlanOption(
    val productId: String,
    val productType: String,
    val fallbackPrice: String,
    val isBestValue: Boolean,
) {
    MONTHLY(
        productId = "mortiseid_pro_monthly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$4.99/mo",
        isBestValue = false,
    ),
    YEARLY(
        productId = "mortiseid_pro_yearly",
        productType = BillingClient.ProductType.SUBS,
        fallbackPrice = "$29.99/yr",
        isBestValue = true,
    ),
    LIFETIME(
        productId = "mortiseid_pro_lifetime",
        productType = BillingClient.ProductType.INAPP,
        fallbackPrice = "$54.99",
        isBestValue = false,
    ),
}

enum class BillingStatus {
    IDLE,
    CONNECTING,
    READY,
    PENDING_PURCHASE,
    PRO_ACTIVE,
    UNAVAILABLE,
}

data class BillingState(
    val status: BillingStatus = BillingStatus.IDLE,
    val hasPlayProEntitlement: Boolean = false,
    val hasPendingPurchase: Boolean = false,
    val formattedPrices: Map<String, String> = ProPlanOption.entries.associate { it.productId to it.fallbackPrice },
    val statusMessage: String? = null,
)

class BillingRepository(
    context: Context,
) : PurchasesUpdatedListener {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(BillingState())
    val state: StateFlow<BillingState> = _state.asStateFlow()

    private val cachedProducts = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .enablePrepaidPlans()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryCatalogAndPurchases()
            return
        }
        _state.update { it.copy(status = BillingStatus.CONNECTING) }
        billingClient.startConnection(
            object : BillingClientStateListener {
                override fun onBillingSetupFinished(result: BillingResult) {
                    if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                        _state.update { it.copy(status = BillingStatus.READY) }
                        queryCatalogAndPurchases()
                    } else {
                        _state.update {
                            it.copy(
                                status = BillingStatus.UNAVAILABLE,
                                statusMessage = result.debugMessage.ifBlank { "Play Billing offline" },
                            )
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    _state.update { it.copy(status = BillingStatus.IDLE) }
                }
            },
        )
    }

    fun onResumeRefresh() {
        if (billingClient.isReady) {
            queryPurchasesOnly()
        } else {
            connectAndRefresh()
        }
    }

    fun launchPurchase(
        activity: Activity,
        plan: ProPlanOption,
    ): Boolean {
        val details = cachedProducts[plan.productId]
        val offerToken = if (plan.productType == BillingClient.ProductType.SUBS) {
            details?.subscriptionOfferDetails?.firstOrNull()?.offerToken
        } else {
            ""
        }
        val launched = when {
            !billingClient.isReady || details == null -> {
                _state.update {
                    it.copy(statusMessage = "Play Store product catalog unavailable in offline environment.")
                }
                false
            }
            plan.productType == BillingClient.ProductType.SUBS && offerToken.isNullOrBlank() -> {
                _state.update { it.copy(statusMessage = "Subscription offer not configured yet.") }
                false
            }
            else -> {
                val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
                    .setProductDetails(details)
                if (plan.productType == BillingClient.ProductType.SUBS && !offerToken.isNullOrBlank()) {
                    productParamsBuilder.setOfferToken(offerToken)
                }
                val flowParams = BillingFlowParams.newBuilder()
                    .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
                    .build()
                billingClient.launchBillingFlow(activity, flowParams).responseCode ==
                    BillingClient.BillingResponseCode.OK
            }
        }
        return launched
    }

    fun restorePurchases() {
        if (billingClient.isReady) {
            queryPurchasesOnly()
        } else {
            connectAndRefresh()
        }
    }

    override fun onPurchasesUpdated(
        result: BillingResult,
        purchases: MutableList<Purchase>?,
    ) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                handlePurchases(purchases.orEmpty())
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.update { it.copy(statusMessage = "Purchase canceled.") }
            }
            else -> {
                _state.update {
                    it.copy(statusMessage = result.debugMessage.ifBlank { "Billing error (${result.responseCode})" })
                }
            }
        }
    }

    private fun queryCatalogAndPurchases() {
        queryProductsForType(
            BillingClient.ProductType.SUBS,
            ProPlanOption.entries.filter {
                it.productType == BillingClient.ProductType.SUBS
            },
        )
        queryProductsForType(
            BillingClient.ProductType.INAPP,
            ProPlanOption.entries.filter {
                it.productType == BillingClient.ProductType.INAPP
            },
        )
        queryPurchasesOnly()
    }

    private fun queryProductsForType(
        productType: String,
        plans: List<ProPlanOption>,
    ) {
        val products = plans.map { plan ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(plan.productId)
                .setProductType(productType)
                .build()
        }
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()

        billingClient.queryProductDetailsAsync(params) { billingResult, result ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                val updatedPrices = _state.value.formattedPrices.toMutableMap()
                result.productDetailsList.forEach { details ->
                    cachedProducts[details.productId] = details
                    val price = details.subscriptionOfferDetails
                        ?.firstOrNull()
                        ?.pricingPhases
                        ?.pricingPhaseList
                        ?.firstOrNull()
                        ?.formattedPrice
                        ?: details.oneTimePurchaseOfferDetails?.formattedPrice
                    if (!price.isNullOrBlank()) {
                        updatedPrices[details.productId] = price
                    }
                }
                _state.update { it.copy(formattedPrices = updatedPrices) }
            }
        }
    }

    private fun queryPurchasesOnly() {
        val collected = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build(),
        ) { subsResult, subsPurchases ->
            if (subsResult.responseCode == BillingClient.BillingResponseCode.OK) {
                collected += subsPurchases
            }
            billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build(),
            ) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    collected += inAppPurchases
                }
                handlePurchases(collected)
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>) {
        var hasPurchased = false
        var hasPending = false
        val validIds = ProPlanOption.entries.map { it.productId }.toSet()

        purchases.forEach { purchase ->
            if (purchase.products.none { it in validIds }) return@forEach
            when (purchase.purchaseState) {
                Purchase.PurchaseState.PURCHASED -> {
                    hasPurchased = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
                Purchase.PurchaseState.PENDING -> {
                    hasPending = true
                }
            }
        }

        _state.update { current ->
            current.copy(
                hasPlayProEntitlement = hasPurchased,
                hasPendingPurchase = hasPending,
                status = when {
                    hasPurchased -> BillingStatus.PRO_ACTIVE
                    hasPending -> BillingStatus.PENDING_PURCHASE
                    else -> BillingStatus.READY
                },
            )
        }
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
