package com.applications.toms.misdocsseguros.core.security.di

import org.koin.dsl.module

/**
 * Koin module of :core:security (ADR-0003). Empty in HU-8: INI-2 adds the Keystore master key,
 * the AES-256-GCM file cipher, the SQLCipher database key and the BiometricPrompt wrapper here.
 */
val coreSecurityModule = module { }
