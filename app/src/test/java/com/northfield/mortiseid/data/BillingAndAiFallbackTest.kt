package com.northfield.mortiseid.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.mortiseid.data.ai.JoineryAiRepository
import com.northfield.mortiseid.data.billing.ProPlanOption
import com.northfield.mortiseid.data.local.EstateWalkthroughEntity
import com.northfield.mortiseid.data.local.FurniturePieceEntity
import com.northfield.mortiseid.data.local.MortiseDatabase
import com.northfield.mortiseid.domain.model.DovetailType
import com.northfield.mortiseid.domain.model.InspectionEvidence
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BillingAndAiFallbackTest {
    private lateinit var context: Context
    private lateinit var db: MortiseDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        db = Room.inMemoryDatabaseBuilder(context, MortiseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun `billing product ids match commercial play catalog`() {
        val ids = ProPlanOption.entries.map { it.productId }
        assertEquals(
            listOf("mortiseid_pro_monthly", "mortiseid_pro_yearly", "mortiseid_pro_lifetime"),
            ids,
        )
        assertTrue(ProPlanOption.YEARLY.isBestValue)
    }

    @Test
    fun `ai repository returns deterministic offline preview when firebase absent`() = runTest {
        val repo = JoineryAiRepository(context)
        val result = repo.inspectMacroPhoto(
            evidence = InspectionEvidence(dovetail = DovetailType.KNAPP_SCALLOP),
            photoUri = null,
            userHint = "Stamped Grand Rapids on drawer bottom",
        )
        assertFalse(result.isLiveGemini)
        assertTrue(result.suspectedEra.contains("1867") || result.suspectedEra.contains("18"))
        assertTrue(result.confidenceNotes.contains("Grand Rapids"))
    }

    @Test
    fun `room upsert preserves walkthrough parent and cascade relationships`() = runTest {
        val wt = EstateWalkthroughEntity("wt-1", "Heritage Barn", "Lancaster, PA", 1000L)
        db.walkthroughDao().upsert(wt)
        val piece = FurniturePieceEntity(
            id = "p-1",
            walkthroughId = "wt-1",
            title = "Eastlake Washstand",
            speciesId = "WALNUT",
            dovetailId = "KNAPP_SCALLOP",
            sawMarkId = "EARLY_CIRCULAR_ARC",
            veneerId = "SAWN_THICK_VENEER",
            screwId = "GIMLET_POINT_UNIFORM_SLOT",
            pullMotifId = "PRESSED_BRASS_EASTLAKE",
            caliperRatio = 6.5f,
            kerfMm = 1.1f,
            eraStartYear = 1867,
            eraEndYear = 1900,
            eraLabel = "Victorian Factory & Eastlake (Knapp Era)",
            confidencePercent = 91,
            askPriceUsd = 140.0,
            estimatedRetailUsd = 750.0,
            projectedNetProfitUsd = 420.0,
            photoUri = null,
            notes = "Clean original mirror brackets",
            createdAtEpochMs = 2000L,
        )
        db.pieceDao().upsert(piece)
        // Re-upsert parent walkthrough must NOT cascade-delete piece!
        db.walkthroughDao().upsert(wt.copy(locationLabel = "Lancaster Barn B"))
        val loaded = db.pieceDao().getAllOnce()
        assertEquals(1, loaded.size)
        assertEquals("Eastlake Washstand", loaded.first().title)
    }
}
