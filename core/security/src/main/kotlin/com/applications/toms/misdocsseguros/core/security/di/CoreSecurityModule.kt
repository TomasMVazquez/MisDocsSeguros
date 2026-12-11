package com.applications.toms.misdocsseguros.core.security.di

import com.applications.toms.misdocsseguros.core.security.cipher.FileCipher
import com.applications.toms.misdocsseguros.core.security.database.DatabaseKeyProvider
import com.applications.toms.misdocsseguros.core.security.keystore.EncryptionKeyProvider
import java.io.File
import javax.crypto.SecretKey
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

/**
 * Koin module of :core:security (ADR-0003): the AES-256-GCM file cipher and the database passphrase,
 * both wrapped by the Keystore master key. The BiometricPrompt wrapper comes in a later story.
 */
val coreSecurityModule = module {
    // The key is its own definition, so the cipher's constructor resolves from the graph.
    single<SecretKey> { EncryptionKeyProvider().key() }
    singleOf(::FileCipher)
    single {
        DatabaseKeyProvider(
            keyFile = File(androidContext().noBackupFilesDir, DATABASE_KEY_FILE),
            cipher = get<FileCipher>(),
        )
    }
}

private const val DATABASE_KEY_FILE = "database.key"
