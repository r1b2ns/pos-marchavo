package com.possatstack.app.store

import kotlinx.coroutines.flow.MutableStateFlow

class FakeStoreSettings(
    profile: StoreProfile? = null,
    isBackupConfirmed: Boolean = false,
    isDollarPending: Boolean = false,
) : StoreSettings {
    override val profile = MutableStateFlow(profile)
    override val isBackupConfirmed = MutableStateFlow(isBackupConfirmed)
    override val isBackupOffered = MutableStateFlow(false)
    override val isDollarPending = MutableStateFlow(isDollarPending)

    override fun saveProfile(profile: StoreProfile) {
        this.profile.value = profile
    }

    override fun setBackupConfirmed(confirmed: Boolean) {
        isBackupConfirmed.value = confirmed
    }

    override fun setBackupOffered(offered: Boolean) {
        isBackupOffered.value = offered
    }

    override fun setDollarPending(pending: Boolean) {
        isDollarPending.value = pending
    }
}
