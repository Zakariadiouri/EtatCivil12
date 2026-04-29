package com.morocco.etatcivil

import android.app.Application
import com.google.firebase.FirebaseApp
import timber.log.Timber

/**
 * Application class - initializes global libraries and Firebase.
 */
class EtatCivilApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
    }
}
