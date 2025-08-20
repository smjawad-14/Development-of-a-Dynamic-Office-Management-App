package com.example.icedepartment

import android.app.Application
import com.jakewharton.threetenabp.AndroidThreeTen

class ICEDepartmentApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AndroidThreeTen.init(this)
    }
} 