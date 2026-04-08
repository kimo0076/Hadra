package com.whidpdonk.hadre

import android.app.Application
import com.whidpdonk.hadre.data.remote.CloudinaryService
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class HadreApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        CloudinaryService.initialize(this)
    }
}
