package com.northfield.notanview

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.notanview.domain.ValueMode
import com.northfield.notanview.ui.ActiveSheet
import com.northfield.notanview.ui.NotanViewModel
import com.northfield.notanview.ui.screens.WorkbenchScreen
import com.northfield.notanview.ui.theme.NotanViewTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class NotanViewUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    private fun waitWithLooper(
        label: String,
        vm: NotanViewModel,
        timeoutMillis: Long = 10_000,
        condition: () -> Boolean,
    ) {
        val deadlineMs = System.currentTimeMillis() + timeoutMillis
        while (System.currentTimeMillis() < deadlineMs) {
            ShadowLooper.idleMainLooper()
            composeRule.waitForIdle()
            if (condition()) return
            Thread.sleep(25)
        }
        ShadowLooper.idleMainLooper()
        composeRule.waitForIdle()
        val s = vm.uiState.value
        assertTrue(
            "Timed out [$label]: mode=${s.mode}, studies=${s.studies.size}, " +
                "pigments=${s.pigmentCards.size}, sheet=${s.activeSheet}, banner=${s.transientBanner}",
            condition(),
        )
    }

    @Test
    fun workbenchRendersAndSwitchesMode() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NotanViewModel(app)

        composeRule.setContent {
            NotanViewTheme {
                WorkbenchScreen(viewModel = vm, activity = null, onImportPhotoUri = {})
            }
        }

        composeRule.onNodeWithTag("txt_active_mode").assertIsDisplayed()
        composeRule.onNodeWithTag("threshold_arc_dial").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_shutter_capture").assertIsDisplayed()

        composeRule.onNodeWithTag("chip_mode_MUNSELL_5")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitWithLooper("mode_munsell_5", vm, 5_000) { vm.uiState.value.mode == ValueMode.MUNSELL_5 }
        assertEquals(ValueMode.MUNSELL_5, vm.uiState.value.mode)
        composeRule.onNodeWithTag("txt_active_mode").assertTextEquals("5-Value")
    }

    @Test
    fun shutterCapturesStudyIntoRoom() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NotanViewModel(app)

        composeRule.setContent {
            NotanViewTheme {
                WorkbenchScreen(viewModel = vm, activity = null, onImportPhotoUri = {})
            }
        }

        composeRule.onNodeWithTag("btn_shutter_capture")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitWithLooper("capture_study", vm, 15_000) { vm.uiState.value.studies.isNotEmpty() }
        assertTrue(vm.uiState.value.studies.isNotEmpty())
    }

    @Test
    fun pigmentSheetSavesMixCard() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = NotanViewModel(app)

        composeRule.setContent {
            NotanViewTheme {
                WorkbenchScreen(viewModel = vm, activity = null, onImportPhotoUri = {})
            }
        }

        composeRule.onNodeWithTag("btn_open_pigments")
            .assertIsDisplayed()
            .assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitWithLooper("open_pigments", vm, 5_000) { vm.uiState.value.activeSheet == ActiveSheet.PIGMENTS }
        composeRule.onNodeWithTag("input_pigment_spot")
            .performScrollTo()
            .performTextReplacement("Granite Point")
        composeRule.onNodeWithTag("input_pigment_mix")
            .performScrollTo()
            .performTextReplacement("Ultramarine 60% + Burnt Sienna 40%")
        composeRule.onNodeWithTag("btn_save_pigment_card")
            .performScrollTo()
            .assertIsEnabled()
            .assertHasClickAction()
            .performSemanticsAction(SemanticsActions.OnClick)
        waitWithLooper("save_pigment", vm, 15_000) { vm.uiState.value.pigmentCards.isNotEmpty() }
        assertEquals("Granite Point", vm.uiState.value.pigmentCards.first().spotTitle)
    }
}
