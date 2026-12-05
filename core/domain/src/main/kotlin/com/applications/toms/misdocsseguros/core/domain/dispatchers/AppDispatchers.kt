package com.applications.toms.misdocsseguros.core.domain.dispatchers

import kotlinx.coroutines.CoroutineDispatcher

/** Injected everywhere instead of hardcoding `Dispatchers.*`, so tests can swap in test dispatchers. */
interface AppDispatchers {
    val io: CoroutineDispatcher
    val default: CoroutineDispatcher
    val main: CoroutineDispatcher
}
