package com.applications.toms.misdocsseguros

import android.app.Application
import com.applications.toms.misdocsseguros.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class MisDocsSegurosApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // sqlcipher-android registers its JNI methods only after its library is loaded; nothing loads it implicitly.
        System.loadLibrary("sqlcipher")
        // No workManagerFactory(): the MVP has no background sync (ADR-0002).
        startKoin {
            androidContext(this@MisDocsSegurosApp)
            modules(appModules)
        }
    }
}
