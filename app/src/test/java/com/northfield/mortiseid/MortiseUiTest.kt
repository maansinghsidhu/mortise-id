package com.northfield.mortiseid

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.northfield.mortiseid.ui.MortiseApp
import com.northfield.mortiseid.ui.MortiseViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class MortiseUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `cold start renders comparator wizard and switches tabs cleanly`() {
        val vm = MortiseViewModel(ApplicationProvider.getApplicationContext())
        composeRule.setContent {
            MortiseApp(viewModel = vm)
        }

        composeRule.onNodeWithTag("canvas_joinery_comparator").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_joint_hand").performClick()
        composeRule.onNodeWithTag("btn_wizard_next").performScrollTo().performClick()
        composeRule.onNodeWithTag("chip_saw_pit_hand_reciprocating").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_species").performClick()
        composeRule.onNodeWithTag("canvas_wood_patina").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_estimate").performClick()
        composeRule.onNodeWithTag("txt_calc_roi").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("nav_studio").performClick()
        composeRule.onNodeWithTag("btn_open_paywall").assertIsDisplayed()
    }

    @Test
    fun `pro preview unlocks ai macro inspection and hang tag preview`() {
        val vm = MortiseViewModel(ApplicationProvider.getApplicationContext())
        composeRule.setContent {
            MortiseApp(viewModel = vm)
        }

        composeRule.onNodeWithTag("nav_studio").performClick()
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("MortiseID Pro Active").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("btn_run_ai_inspect").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_ai_result").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_ai_result").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("btn_generate_hang_tag").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_hang_tag_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("card_hang_tag_preview").performScrollTo().assertIsDisplayed()
    }
}
