package com.example.spotifies.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.spotifies.data.local.dao.SearchDao
import com.example.spotifies.data.local.entity.searchData.SearchEntity

@Database(entities = [SearchEntity::class] , version = 1 , exportSchema = false)
abstract class SearchDB : RoomDatabase() {
    abstract fun searchDao(): SearchDao
}