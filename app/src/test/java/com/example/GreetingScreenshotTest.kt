package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.ui.screens.home.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    composeTestRule.setContent {
      MyApplicationTheme {
        HomeScreen(
          selectedPresetTitle = "Квадратное дыхание (4-4-4-4)",
          inhaleSec = 4,
          holdInhaleSec = 4,
          exhaleSec = 4,
          holdExhaleSec = 4,
          sessionMinutes = 5,
          presets = emptyList(),
          clickVolume = 0.8f,
          isSoundEnabled = true,
          isVibrationEnabled = true,
          onInhaleChange = {},
          onHoldInhaleChange = {},
          onExhaleChange = {},
          onHoldExhaleChange = {},
          onMinutesChange = {},
          onSelectPreset = {},
          onEditPresetClick = {},
          onDeletePreset = {},
          onMovePreset = { _, _ -> },
          onStartSession = {},
          onSavePresetClick = {},
          onVolumeChange = {},
          onSoundToggle = {},
          onVibrationToggle = {}
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
