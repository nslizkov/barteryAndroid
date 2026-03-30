package com.example.bartery

import android.app.Application

class BarteryApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AppGraph.init(this)
    }
}

