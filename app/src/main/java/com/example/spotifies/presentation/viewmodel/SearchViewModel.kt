package com.example.spotifies.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.spotifies.data.local.dao.SearchDao
import com.example.spotifies.data.local.entity.searchData.SearchEntity
import com.example.spotifies.roomdb.MyApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SearchViewModel(application: Application) : AndroidViewModel(application) {

        private val searchDao: SearchDao = MyApplication.db.searchDao()

        // LiveData to observe search history
        val allSearchHistory: LiveData<List<SearchEntity>> = searchDao.getAllSearchTextLiveData()

        // Function to insert new search text
        fun insertSearchText(searchEntity: SearchEntity) {
            viewModelScope.launch(Dispatchers.IO) {
                searchDao.insertSearchText(searchEntity)
            }
        }


    // Function to get all search history
        fun getAllSearchHistory() {
            viewModelScope.launch {
                // LiveData is already observed from the Fragment
                // No need to manually update it here
            }
        }
    }
