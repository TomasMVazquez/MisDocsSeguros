package com.applications.toms.misdocsseguros.core.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile

/** Non-sensitive preferences only (lock enabled, first run). Never documents or keys. */
internal object DataStoreFactory {
    private const val FILE_NAME = "app_preferences"

    fun createPreferences(context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile(FILE_NAME) }
}
