package com.example.spotifies.roomdb

import android.app.Application
import androidx.room.Room
import com.example.spotifies.data.local.database.SearchDB

class MyApplication : Application() {
    companion object {
        lateinit var db: SearchDB
    }

    override fun onCreate() {
        super.onCreate()
        db = Room.databaseBuilder(
            applicationContext,
            SearchDB::class.java,
            "search_database"
        ).build()
    }
}


