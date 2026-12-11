package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "upadhi_union_prefs")

class AppPreferences(private val context: Context) {

    private object Keys {
        val LAST_SEEN_NOTICE_ID = stringPreferencesKey("last_seen_notice_id")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PRAYER_ALERTS_ENABLED = booleanPreferencesKey("prayer_alerts_enabled")
        val GUEST_WARD_NUMBER = intPreferencesKey("guest_ward_number")
        val GUEST_MODE_ENABLED = booleanPreferencesKey("guest_mode_enabled")
    }

    val lastSeenNoticeId: Flow<String> = context.dataStore.data
        .map { it[Keys.LAST_SEEN_NOTICE_ID] ?: "" }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.NOTIFICATIONS_ENABLED] ?: true }

    val prayerAlertsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.PRAYER_ALERTS_ENABLED] ?: true }

    val guestWardNumber: Flow<Int> = context.dataStore.data
        .map { (it[Keys.GUEST_WARD_NUMBER] ?: 1).coerceIn(1, 9) }

    val guestModeEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.GUEST_MODE_ENABLED] ?: false }

    suspend fun setLastSeenNoticeId(id: String) {
        context.dataStore.edit { it[Keys.LAST_SEEN_NOTICE_ID] = id }
    }

    suspend fun setNotificationPreferences(noticesEnabled: Boolean, prayerEnabled: Boolean) {
        context.dataStore.edit {
            it[Keys.NOTIFICATIONS_ENABLED] = noticesEnabled
            it[Keys.PRAYER_ALERTS_ENABLED] = prayerEnabled
        }
    }

    suspend fun setGuestWardNumber(wardNumber: Int) {
        context.dataStore.edit { it[Keys.GUEST_WARD_NUMBER] = wardNumber.coerceIn(1, 9) }
    }

    suspend fun setGuestModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GUEST_MODE_ENABLED] = enabled }
    }
}
