package com.possatstack.app.store

import android.content.Context
import android.content.SharedPreferences
import com.possatstack.app.wallet.rate.CurrencyCode
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPreferencesStoreSettings
    @Inject
    constructor(
        @ApplicationContext context: Context,
    ) : StoreSettings {
        private val preferences: SharedPreferences =
            context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

        private val _profile = MutableStateFlow(readProfile())
        override val profile: StateFlow<StoreProfile?> = _profile.asStateFlow()

        private val _isBackupConfirmed = MutableStateFlow(preferences.getBoolean(KEY_BACKUP, false))
        override val isBackupConfirmed: StateFlow<Boolean> = _isBackupConfirmed.asStateFlow()

        private val _isBackupOffered = MutableStateFlow(preferences.getBoolean(KEY_BACKUP_OFFERED, false))
        override val isBackupOffered: StateFlow<Boolean> = _isBackupOffered.asStateFlow()

        private val _isDollarPending = MutableStateFlow(preferences.getBoolean(KEY_DOLLAR_PENDING, false))
        override val isDollarPending: StateFlow<Boolean> = _isDollarPending.asStateFlow()

        override fun saveProfile(profile: StoreProfile) {
            preferences.edit()
                .putString(KEY_NAME, profile.name)
                .putString(KEY_CURRENCY, profile.currency.value)
                .apply()
            _profile.value = profile
        }

        override fun setBackupConfirmed(confirmed: Boolean) {
            preferences.edit().putBoolean(KEY_BACKUP, confirmed).apply()
            _isBackupConfirmed.value = confirmed
        }

        override fun setBackupOffered(offered: Boolean) {
            preferences.edit().putBoolean(KEY_BACKUP_OFFERED, offered).apply()
            _isBackupOffered.value = offered
        }

        override fun setDollarPending(pending: Boolean) {
            preferences.edit().putBoolean(KEY_DOLLAR_PENDING, pending).apply()
            _isDollarPending.value = pending
        }

        private fun readProfile(): StoreProfile? {
            val name = preferences.getString(KEY_NAME, null) ?: return null
            return StoreProfile(name, CurrencyCode.supportedOrDefault(preferences.getString(KEY_CURRENCY, null)))
        }

        private companion object {
            const val FILE_NAME = "store_settings"
            const val KEY_NAME = "name"
            const val KEY_CURRENCY = "currency"
            const val KEY_BACKUP = "backup_words_confirmed"
            const val KEY_BACKUP_OFFERED = "backup_offered"
            const val KEY_DOLLAR_PENDING = "dollar_pending"
        }
    }
