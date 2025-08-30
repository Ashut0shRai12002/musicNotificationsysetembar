package com.example.spotifies.presentation.search

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context.NOTIFICATION_SERVICE
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import androidx.core.content.ContextCompat.getSystemService
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.spotifies.OnSearchItemClickListener
import com.example.spotifies.data.local.entity.searchData.SearchEntity
import com.example.spotifies.presentation.adapter.SearchAdapter
import com.example.spotifies.presentation.viewmodel.SearchViewModel
import com.pro.spotifies.R

class CurrentSongFragment : Fragment() {

    private lateinit var searchEditText: EditText
    private lateinit var searchedTextlist: RecyclerView
    private lateinit var searchListAdapter: SearchAdapter
    private val channelId = "i.apps.notifications" // Unique channel ID for notifications
    private val description = "Test notification" // Description for the notification channel
    private val notificationId = 1234 // Unique identifier for the notification
    private val currentSongViewModel: SearchViewModel by activityViewModels() // Use ViewModel from activity scope

    private val TAG = "FragmentLifeCycle"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView CurrentSongFragment")
        return inflater.inflate(R.layout.fragment_current_song, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated CurrentSongFragment")

        searchEditText = view.findViewById(R.id.searchText)
        searchedTextlist = view.findViewById(R.id.search_text)

        // Observe the LiveData from the ViewModel
        currentSongViewModel.allSearchHistory.observe(viewLifecycleOwner, { users ->
            searchListAdapter = SearchAdapter(requireActivity(), users, object : OnSearchItemClickListener {
                override fun onSearchItemClick(searchEntity: SearchEntity) {
                    // open update fragment here
                    val fragment = UpdateFragment.newInstance(searchEntity.id, searchEntity.searchText)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit()
                }
            })
            searchedTextlist.adapter = searchListAdapter
            searchedTextlist.layoutManager = LinearLayoutManager(requireContext())
        })

        val searchIcon = view.findViewById<ImageView>(R.id.searchIcon)
        searchIcon.setOnClickListener {
            val searchQuery = SearchEntity(id , searchEditText.text.toString())
            Log.d(TAG, "Search clicked: $searchQuery")
            currentSongViewModel.insertSearchText(searchQuery)  // Use ViewModel to insert the data
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val channelName = "Custom Notification"
                    val importance = NotificationManager.IMPORTANCE_DEFAULT
                    val channel = NotificationChannel(channelId, channelName, importance).apply {
                        description = this@CurrentSongFragment.description
                    }

                    val notificationManager = requireContext().getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                    notificationManager.createNotificationChannel(channel)
                }

                // Build the notification
                val builder = androidx.core.app.NotificationCompat.Builder(requireContext(), channelId)
                    .setSmallIcon(R.drawable.pause_icon) // Replace with your own icon
                    .setContentTitle("Search Added")
                    .setContentText("You searched for: ${searchQuery.searchText}")
                    .setPriority(androidx.core.app.NotificationCompat.PRIORITY_DEFAULT)

                // Send the notification
                val notificationManager = requireContext().getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                notificationManager.notify(notificationId, builder.build())
            }
            }
        }
}

