package com.turbobrowser.app

import android.app.Application
import com.turbobrowser.app.data.AppContainer

class TurboApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
