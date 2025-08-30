package com.example.spotifies.data.local.entity.songData

data class SearchClass(
    val `data`: List<Data>,
    val next: String,
    val total: Int
)