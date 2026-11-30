package com.example.collectiontracker

import android.app.Application
import com.example.collectiontracker.data.AppContainer
import com.example.collectiontracker.data.DefaultAppContainer

class CollectionTrackerApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}