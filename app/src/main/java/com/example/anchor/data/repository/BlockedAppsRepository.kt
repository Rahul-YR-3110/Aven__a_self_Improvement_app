package com.example.anchor.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "blocked_apps_prefs")

class BlockedAppsRepository private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val blockedPackagesKey = stringSetPreferencesKey("blocked_packages")

    // In-memory map storing expiration timestamp in milliseconds for temporarily unlocked apps
    private val unlockedSessions = ConcurrentHashMap<String, Long>()

    val blockedPackagesFlow: Flow<Set<String>> = appContext.dataStore.data.map { preferences ->
        preferences[blockedPackagesKey] ?: emptySet()
    }

    suspend fun getBlockedPackages(): Set<String> {
        return blockedPackagesFlow.first()
    }

    suspend fun setAppBlocked(packageName: String, isBlocked: Boolean) {
        appContext.dataStore.edit { preferences ->
            val currentSet = preferences[blockedPackagesKey] ?: emptySet()
            val newSet = if (isBlocked) {
                currentSet + packageName
            } else {
                currentSet - packageName
            }
            preferences[blockedPackagesKey] = newSet
        }
    }

    fun isSessionActive(packageName: String): Boolean {
        val expirationTime = unlockedSessions[packageName] ?: return false
        return if (System.currentTimeMillis() < expirationTime) {
            true
        } else {
            unlockedSessions.remove(packageName)
            false
        }
    }

    fun grantTemporarySession(packageName: String, durationMinutes: Int = 15) {
        val expirationTime = System.currentTimeMillis() + (durationMinutes * 60 * 1000L)
        unlockedSessions[packageName] = expirationTime
    }

    companion object {
        @Volatile
        private var INSTANCE: BlockedAppsRepository? = null

        fun getInstance(context: Context): BlockedAppsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: BlockedAppsRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
