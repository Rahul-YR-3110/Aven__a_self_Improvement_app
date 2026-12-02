package com.example.anchor

import android.app.Application
import com.example.anchor.data.di.AppContainer
import com.example.anchor.data.di.DefaultAppContainer

class AnchorApplication : Application() {
    lateinit var container: AppContainer

     override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
