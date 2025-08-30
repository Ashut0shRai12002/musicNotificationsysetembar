package com.example.spotifies.presentation.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.spotifies.OnSearchItemClickListener
import com.example.spotifies.roomdb.MyApplication
import com.example.spotifies.data.local.dao.SearchDao
import com.example.spotifies.data.local.entity.searchData.SearchEntity
import com.pro.spotifies.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchAdapter(
    private val context: Activity,
    private val data: List<SearchEntity>,
    private val listener: OnSearchItemClickListener
) : RecyclerView.Adapter<SearchAdapter.MySearchViewHolder>() {

    private val searchHistoryDao: SearchDao = MyApplication.db.searchDao()

    class MySearchViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.searched_text_data)
        val closeIcon: ImageView = itemView.findViewById(R.id.close_icon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MySearchViewHolder {
        val itemView = LayoutInflater.from(context).inflate(R.layout.search_list_card, parent, false)
        return MySearchViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: MySearchViewHolder, position: Int) {
        val currentData = data[position]
        holder.title.text = currentData.searchText

        holder.closeIcon.setOnClickListener {
            deleteSearchHistory(currentData.id)
        }

        holder.title.setOnClickListener {
            listener.onSearchItemClick(currentData)
        }
    }

    override fun getItemCount(): Int = data.size

    private fun deleteSearchHistory(id: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                searchHistoryDao.deleteById(id)
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Deleted", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
