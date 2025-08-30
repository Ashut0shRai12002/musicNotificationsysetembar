package com.example.spotifies.presentation.adapter

import android.app.Activity
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.spotifies.data.local.entity.songData.Data
import com.example.spotifies.utils.MusicPlayerManager
import com.example.spotifies.utils.MusicService
import com.pro.spotifies.R
import com.squareup.picasso.Picasso

class MusicAdapter(
    private val context: Activity,
    private var data: List<Data>,
    private val onSongClick: (Data) -> Unit ,
        private val onSetCurrentSong: (Data) -> Unit
) : RecyclerView.Adapter<MusicAdapter.MyViewHolder>() {

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingPosition = -1
    private var isPlaying = false

    init {
        MusicPlayerManager.onPlay = {
            isPlaying = true
            notifyDataSetChanged()
        }
        MusicPlayerManager.onPause = {
            isPlaying = false
            notifyDataSetChanged()
        }
        MusicPlayerManager.onCompletion = {
            val prev = currentPlayingPosition
            val nextPosition = prev + 1

            isPlaying = false
            notifyItemChanged(prev)

            if (nextPosition < data.size) {
                val nextSong = data[nextPosition]
                MusicPlayerManager.currentSong = nextSong
//                onSetCurrentSong(nextSong)
                onSongClick(nextSong)

                val playIntent = Intent(context, MusicService::class.java).apply {
                    action = MusicService.ACTION_PLAY
                }
                ContextCompat.startForegroundService(context, playIntent)

                MusicPlayerManager.play(context, nextSong.preview)

                currentPlayingPosition = nextPosition
                isPlaying = true
                notifyItemChanged(nextPosition)
            } else {
                // End of queue
                currentPlayingPosition = -1
                isPlaying = false
            }
        }

    }


    inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.artistName)
        val artistImage: ImageView = itemView.findViewById(R.id.artistImage)
        val playBtn: ImageView = itemView.findViewById(R.id.playButon)
        val cardBtn : CardView = itemView.findViewById(R.id.music_card)
        val pauseButton: ImageView = itemView.findViewById(R.id.pauseButon)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.roundcard, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val currentData = data[position]

        if(currentData.title.length > 18){
            holder.title.text = currentData.title.substring(0, 18 ) + ".."
        }else{
            holder.title.text = currentData.title;
        }
        Picasso.get().load(currentData.album.cover).into(holder.artistImage)
        if (position == currentPlayingPosition && isPlaying) {
            holder.playBtn.visibility = View.GONE
            holder.pauseButton.visibility = View.VISIBLE
        } else {
            holder.playBtn.visibility = View.VISIBLE
            holder.pauseButton.visibility = View.GONE
        }
        holder.cardBtn.setOnClickListener {
            onSongClicked(holder , currentData)
        }
        holder.playBtn.setOnClickListener{
            onSongClicked(holder,currentData)
        }

        holder.pauseButton.setOnClickListener {
            val pauseIntent = Intent(context, MusicService::class.java).apply {
                action = MusicService.ACTION_PAUSE
            }
            ContextCompat.startForegroundService(context, pauseIntent)

            MusicPlayerManager.pause(context)
            isPlaying = false
            notifyItemChanged(holder.adapterPosition)
        }


    }
    fun onSongClicked(holder: MyViewHolder, currentData: Data) {
        val pos = holder.adapterPosition
        if (pos == RecyclerView.NO_POSITION) return  // ← Fix: no need for @setOnClickListener here

        Log.d("CURRENTSONG", "Setting current song: ${currentData.title}")
        MusicPlayerManager.currentSong = currentData
        onSongClick(currentData)

        // Stop previous if needed
        if (currentPlayingPosition != -1 && currentPlayingPosition != pos) {
            MusicPlayerManager.pause(context)
            notifyItemChanged(currentPlayingPosition)
        }

        val playIntent = Intent(context, MusicService::class.java).apply {
            action = MusicService.ACTION_PLAY
        }
        ContextCompat.startForegroundService(context, playIntent)

        MusicPlayerManager.play(context, currentData.preview)

        currentPlayingPosition = pos
        isPlaying = true
        notifyDataSetChanged()
    }


    override fun getItemCount(): Int = data.size

    fun updateData(newData: List<Data>) {
        data = newData
        notifyDataSetChanged()
    }

    private fun playAudio(previewUrl: String, position: Int) {
        stopCurrentAudio()

        mediaPlayer = MediaPlayer().apply {
            setDataSource(context, Uri.parse(previewUrl))
            prepare()
            start()
            setOnCompletionListener {
                stopCurrentAudio()
                notifyItemChanged(position) // Reset icon on completion
            }
        }
    }


    private fun stopCurrentAudio() {
        mediaPlayer?.apply {
            if (isPlaying) stop()
            release()
        }
        val previousPosition = currentPlayingPosition
        mediaPlayer = null
        currentPlayingPosition = -1
        isPlaying = false
        notifyItemChanged(previousPosition)
    }

}
