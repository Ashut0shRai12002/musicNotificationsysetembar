package com.example.spotifies.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.spotifies.data.local.entity.songData.Data

class ListViewModel : ViewModel() {
    val musicList = MutableLiveData<List<Data>>()

    // Function to set data
    fun setMusicList(data: List<Data>) {
        musicList.value = data
    }
    fun getMusicList(){
        Log.d("GETMUSICLIST", "getMusicList:::: ${musicList.value} ")
        Log.d("GETMUSICLIST", "getMusicList: ${musicList}")

    }

}