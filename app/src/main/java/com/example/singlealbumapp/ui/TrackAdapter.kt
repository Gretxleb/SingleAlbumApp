package com.example.singlealbumapp.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.singlealbumapp.databinding.ItemTrackBinding
import com.example.singlealbumapp.model.Track

class TrackAdapter(
    private val onTrackClicked: (Track) -> Unit
) : ListAdapter<Track, TrackAdapter.TrackViewHolder>(TrackDiffCallback()) {

    private var selectedTrackId: Int? = null

    fun setSelectedTrack(trackId: Int?) {
        val previousSelectedTrackId = selectedTrackId
        selectedTrackId = trackId
        if (previousSelectedTrackId != trackId) {
            notifyItemChanged(currentList.indexOfFirst { it.id == previousSelectedTrackId })
            notifyItemChanged(currentList.indexOfFirst { it.id == trackId })
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TrackViewHolder {
        val binding = ItemTrackBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TrackViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TrackViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TrackViewHolder(
        private val binding: ItemTrackBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onTrackClicked(getItem(position))
                }
            }
        }

        fun bind(track: Track) {
            binding.trackNumber.text = track.id.toString()
            binding.trackTitle.text = track.file.removeSuffix(".mp3")
            binding.playButton.setImageResource(
                if (track.id == selectedTrackId) com.example.singlealbumapp.R.drawable.ic_pause else com.example.singlealbumapp.R.drawable.ic_play
            )
            binding.playButton.contentDescription = if (track.id == selectedTrackId) "Pause" else "Play"
            binding.trackTitle.setTextColor(
                if (track.id == selectedTrackId) binding.root.context.getColor(com.example.singlealbumapp.R.color.accent) else binding.root.context.getColor(com.example.singlealbumapp.R.color.text_primary)
            )
        }
    }

    class TrackDiffCallback : DiffUtil.ItemCallback<Track>() {
        override fun areItemsTheSame(oldItem: Track, newItem: Track): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Track, newItem: Track): Boolean = oldItem == newItem
    }
}
