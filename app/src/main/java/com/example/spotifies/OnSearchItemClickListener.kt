package com.example.spotifies

import com.example.spotifies.data.local.entity.searchData.SearchEntity

interface OnSearchItemClickListener {
    fun onSearchItemClick(searchEntity: SearchEntity)
}