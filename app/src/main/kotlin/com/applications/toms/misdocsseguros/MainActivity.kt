package com.applications.toms.misdocsseguros

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.applications.toms.misdocsseguros.core.security.migration.MigrateEncryptionUseCase
import com.applications.toms.misdocsseguros.core.ui.designsystem.theme.AppTheme
import com.applications.toms.misdocsseguros.migration.EncryptionMigrationGate
import com.applications.toms.misdocsseguros.navigation.AppNavigationHost
import org.koin.android.ext.android.inject

class MainActivity : ComponentActivity() {
    private val migrateEncryption: MigrateEncryptionUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                EncryptionMigrationGate(migrateEncryption) {
                    AppNavigationHost()
                }
            }
        }
    }
}
