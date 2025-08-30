package com.example.spotifies.data.local.entity.searchData

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity("search_data")
data class SearchEntity     (
    @PrimaryKey(autoGenerate = true)
    val id : Int ,
    val searchText : String
)