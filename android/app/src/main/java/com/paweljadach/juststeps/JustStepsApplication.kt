package com.paweljadach.juststeps

import android.app.Application

class JustStepsApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        StepCounterWorker.schedule(this)
    }
}
