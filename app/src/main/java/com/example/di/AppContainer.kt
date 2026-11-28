package com.example.di

import android.app.Application
import android.content.Context
import com.example.data.AppDatabase
import com.example.data.repository.PresetRepository
import com.example.data.repository.PresetRepositoryImpl
import com.example.data.repository.SettingsRepository
import com.example.playback.service.SessionManager
import com.example.playback.service.SessionManagerImpl

interface AppContainer {
    val presetRepository: PresetRepository
    val settingsRepository: SettingsRepository
    val sessionManager: SessionManager
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val application: Application = context.applicationContext as Application

    override val presetRepository: PresetRepository by lazy {
        PresetRepositoryImpl(AppDatabase.getInstance(context).presetDao())
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(context)
    }

    override val sessionManager: SessionManager by lazy {
        SessionManagerImpl(application)
    }
}
