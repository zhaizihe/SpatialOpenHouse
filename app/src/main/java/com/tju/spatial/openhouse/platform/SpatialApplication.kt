package com.tju.spatial.openhouse.platform

import android.app.Application
import com.pico.spatial.ui.foundation.dsl.launch
import com.tju.spatial.openhouse.mainApp

class SpatialApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        launch(::mainApp)
    }
}
