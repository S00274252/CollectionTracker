package com.example.collectiontracker

import android.app.Application
import com.example.collectiontracker.data.AppContainer
import com.example.collectiontracker.data.DefaultAppContainer
import com.example.collectiontracker.work.SummaryNotification

/** Custom Application class, created once before any screen. Owns the AppContainer */
class CollectionTrackerApp : Application() {
    // lateinit - assigned in onCreate, before anything uses it
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        // The channel must exist before any notification is posted
        SummaryNotification.createChannel(this)
    }
}