package com.example.student.ui.theme

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Application.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class ThemeViewModel(application: Application) : AndroidViewModel(application) {
    private val dataStore = application.dataStore
    
    var isDarkTheme by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            isDarkTheme = dataStore.data.first()[DARK_THEME_KEY] ?: false
        }
    }

    fun toggleTheme() {
        viewModelScope.launch {
            isDarkTheme = !isDarkTheme
            dataStore.edit { preferences ->
                preferences[DARK_THEME_KEY] = isDarkTheme
            }
        }
    }

    companion object {
        private val DARK_THEME_KEY = booleanPreferencesKey("dark_theme")
    }
} 