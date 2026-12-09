package com.example.collectiontracker

import android.app.Application
import com.example.collectiontracker.data.AppContainer
import com.example.collectiontracker.data.DefaultAppContainer
import com.example.collectiontracker.work.SummaryNotification

class CollectionTrackerApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        // The channel must exist before any notification is posted
        SummaryNotification.createChannel(this)
    }
}