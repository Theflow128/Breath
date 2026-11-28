package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.BreathSettingsState
import com.example.data.AppDatabase
import com.example.data.BreathPreset
import com.example.data.repository.SettingsRepository
import com.example.playback.engine.BreathPhase
import com.example.playback.engine.BreathSessionState
import com.example.ui.state.BreathPresetState
import com.example.ui.state.BreathUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Breath", appName)
  }

  @Test
  fun `in-memory room database operations`() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    val dao = db.presetDao()

    val preset = BreathPreset(
      id = 1,
      title = "Custom Box Breathing",
      inhaleSec = 4,
      holdInhaleSec = 4,
      exhaleSec = 4,
      holdExhaleSec = 4,
      sessionMinutes = 5,
      isDefault = false,
      orderIndex = 0
    )

    dao.insertPreset(preset)
    val list = dao.getAllPresets().first()
    assertEquals(1, list.size)
    assertEquals("Custom Box Breathing", list[0].title)

    dao.updatePreset(preset.copy(title = "Updated Box Breathing"))
    val updatedList = dao.getAllPresets().first()
    assertEquals("Updated Box Breathing", updatedList[0].title)

    dao.deletePreset(updatedList[0])
    val emptyList = dao.getAllPresets().first()
    assertTrue(emptyList.isEmpty())

    db.close()
  }

  @Test
  fun `settings repository store and retrieve`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val settingsRepo = SettingsRepository(context)

    settingsRepo.setCustomInhale(7)
    assertEquals(7, settingsRepo.getCustomInhale())

    settingsRepo.setCustomExhale(8)
    assertEquals(8, settingsRepo.getCustomExhale())

    settingsRepo.setClickVolume(0.5f)
    assertEquals(0.5f, settingsRepo.clickVolume.value, 0.01f)

    settingsRepo.setSoundEnabled(false)
    assertFalse(settingsRepo.isSoundEnabled.value)

    settingsRepo.setVibrationEnabled(true)
    assertTrue(settingsRepo.isVibrationEnabled.value)
  }

  @Test
  fun `ui state data class structure and copy`() {
    val session = BreathSessionState(
      isRunning = true,
      currentPhase = BreathPhase.INHALE,
      phaseSecondsRemaining = 4
    )
    val preset = BreathPresetState(
      selectedTitle = "Test Preset",
      inhaleSec = 4,
      holdInhaleSec = 2,
      exhaleSec = 4,
      holdExhaleSec = 2
    )
    val settings = BreathSettingsState(
      clickVolume = 0.8f,
      isSoundEnabled = true
    )

    val uiState = BreathUiState(
      session = session,
      preset = preset,
      settings = settings
    )

    assertTrue(uiState.session.isRunning)
    assertEquals(BreathPhase.INHALE, uiState.session.currentPhase)
    assertEquals(4, uiState.preset.inhaleSec)
    assertEquals(0.8f, uiState.settings.clickVolume, 0.01f)
  }
}

