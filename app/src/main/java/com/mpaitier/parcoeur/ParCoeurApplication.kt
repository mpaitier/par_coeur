package com.mpaitier.parcoeur

import android.app.Application
import com.mpaitier.parcoeur.core.di.AppContainer

class ParCoeurApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.init(this)
    }
}
