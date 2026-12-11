package com.applications.toms.misdocsseguros.lock

import androidx.lifecycle.ViewModel
import com.applications.toms.misdocsseguros.core.security.lock.AppLock

class AppLockViewModel : ViewModel() {
    val appLock = AppLock()
}
