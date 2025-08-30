package com.example.spotifies.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.spotifies.data.local.entity.songData.Data
import com.example.spotifies.utils.MusicPlayerManager

class CurrentSongViewModel : ViewModel() {
    val currentSong = MutableLiveData<Data?>()

}
