package com.example.spotifies.presentation.main


import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.spotifies.presentation.adapter.MusicAdapter
import com.example.spotifies.ApiService.ApiClient
import com.example.spotifies.data.local.entity.songData.SearchClass
import com.example.spotifies.presentation.viewmodel.ListViewModel
import com.example.spotifies.roomdb.MyApplication
import com.example.spotifies.data.local.dao.SearchDao
import com.example.spotifies.presentation.viewmodel.CurrentSongViewModel
import com.pro.spotifies.databinding.FragmentSongsBinding

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class SongsFragment : Fragment()  {
    private lateinit var currentSongViewModel: CurrentSongViewModel

    private val musicViewModel: ListViewModel by viewModels()
    private var _binding: FragmentSongsBinding? = null
    private val binding get() = _binding!!

    private lateinit var searchHistoryDao: SearchDao
    private lateinit var musicAdapter: MusicAdapter

    private val TAG = "FragmentLifeCycle"

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d(TAG, "onAttach SongsFragment")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate SongsFragment")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        Log.d(TAG, "onCreateView SongsFragment")
        _binding = FragmentSongsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated SongsFragment")
        searchHistoryDao = MyApplication.db.searchDao()
        currentSongViewModel = ViewModelProvider(requireActivity())[CurrentSongViewModel::class.java]

        setupRecyclerView()
        observeMusicList()
        fetchMusicData()
        loadSearchHistory()
        currentSongViewModel.currentSong.observe(viewLifecycleOwner) { song ->
            Log.d("CURRENTSONG", "Observed current song: ${song?.title}")
        }
    }

    private fun setupRecyclerView() {
        musicAdapter = MusicAdapter(
            requireActivity(), emptyList(),
            { song -> },
            { song ->
                Log.d("AdapterCallback", "Clicked song: ${song.title}")
//                currentSongViewModel.setCurrentSong(song)
            }

        )


        binding.songList.apply {
            adapter = musicAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }


    private fun observeMusicList() {
        musicViewModel.musicList.observe(viewLifecycleOwner) { musicDataList ->
            musicAdapter.updateData(musicDataList)
        }
    }

    private fun fetchMusicData() {
        Log.d(TAG, "fetchMusicData called SongsFragment")
        ApiClient.retrofit1.getData("eminem").enqueue(object : Callback<SearchClass> {
            override fun onResponse(call: Call<SearchClass>, response: Response<SearchClass>) {
                if (response.isSuccessful) {
                    val data = response.body()?.data ?: emptyList()
                    musicViewModel.setMusicList(data)
                    Handler().postDelayed({
                        musicViewModel.getMusicList() ;
                    } ,1000)
                } else {
                    Log.e(TAG, "Error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<SearchClass>, t: Throwable) {
                Log.e(TAG, "Failure: ${t.message}")
            }
        })
    }

    private fun loadSearchHistory() {
        lifecycleScope.launch(Dispatchers.IO) {
            val searchData = searchHistoryDao.getAllSearchText()
            withContext(Dispatchers.Main) {
                Log.d(TAG, "onViewCreated: $searchData")
            }
        }
    }

    override fun onStart() {
        super.onStart()

        Log.d(TAG, "onStart SongsFragment")
    }

    override fun onResume() {
        super.onResume()

        Log.d(TAG, "onResume SongsFragment")
    }

    override fun onPause() {
        super.onPause()

        Log.d(TAG, "onPause SongsFragment")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop SongsFragment")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        Log.d(TAG, "onDestroyView SongsFragment")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy SongsFragment")
    }

    override fun onDetach() {
        super.onDetach()
        Log.d(TAG, "onDetach SongsFragment")
    }

}
