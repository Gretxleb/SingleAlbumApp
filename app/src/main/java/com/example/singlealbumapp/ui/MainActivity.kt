package com.example.singlealbumapp.ui

import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.singlealbumapp.R
import com.example.singlealbumapp.databinding.ActivityMainBinding
import com.example.singlealbumapp.model.Album
import com.example.singlealbumapp.model.Track
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: AlbumViewModel
    private lateinit var adapter: TrackAdapter
    private var mediaPlayer: MediaPlayer? = null
    private var currentTrackIndex: Int = -1
    private var isPlaying: Boolean = false
    private val baseUrl = "https://raw.githubusercontent.com/netology-code/andad-homeworks/master/09_multimedia/data/"
    private val coverUrl = "https://raw.githubusercontent.com/netology-code/andad-homeworks/master/09_multimedia/data/cover.jpg"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[AlbumViewModel::class.java]
        adapter = TrackAdapter(::onTrackClicked)
        binding.tracksRecyclerView.layoutManager = LinearLayoutManager(this)
        binding.tracksRecyclerView.adapter = adapter

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.albumState.collect { state ->
                    when (state) {
                        is AlbumUiState.Loading -> renderLoading()
                        is AlbumUiState.Success -> renderAlbum(state.album)
                        is AlbumUiState.Error -> renderError()
                    }
                }
            }
        }

        viewModel.loadAlbum("https://github.com/netology-code/andad-homeworks/raw/master/09_multimedia/data/album.json")
    }

    private fun renderLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.errorText.visibility = View.GONE
        binding.tracksRecyclerView.visibility = View.GONE
    }

    private fun renderAlbum(album: Album) {
        binding.progressBar.visibility = View.GONE
        binding.errorText.visibility = View.GONE
        binding.tracksRecyclerView.visibility = View.VISIBLE

        binding.titleText.text = album.title
        binding.artistText.text = album.artist
        binding.genreText.text = getString(R.string.genre_label) + ": " + album.genre
        binding.yearText.text = getString(R.string.year_label) + ": " + album.published

        Glide.with(this)
            .load(coverUrl)
            .placeholder(R.drawable.ic_play)
            .error(R.drawable.ic_play)
            .into(binding.coverImage)

        adapter.submitList(album.tracks)
        adapter.setSelectedTrack(if (currentTrackIndex >= 0) album.tracks.getOrNull(currentTrackIndex)?.id else null)
    }

    private fun renderError() {
        binding.progressBar.visibility = View.GONE
        binding.tracksRecyclerView.visibility = View.GONE
        binding.errorText.visibility = View.VISIBLE
    }

    private fun onTrackClicked(track: Track) {
        val album = viewModel.getCurrentAlbum() ?: return
        val index = album.tracks.indexOfFirst { it.id == track.id }
        if (index == -1) {
            return
        }
        if (mediaPlayer?.isPlaying == true && currentTrackIndex == index) {
            mediaPlayer?.pause()
            isPlaying = false
            adapter.setSelectedTrack(null)
            return
        }
        if (currentTrackIndex != index) {
            stopCurrentPlayback()
            currentTrackIndex = index
            playTrack(album.tracks[index])
            adapter.setSelectedTrack(track.id)
            viewModel.onTrackSelected(index)
        }
    }

    private fun playTrack(track: Track) {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
            setDataSource(baseUrl + track.file)
            setOnPreparedListener {
                start()
                isPlaying = true
            }
            setOnCompletionListener {
                val album = viewModel.getCurrentAlbum() ?: return@setOnCompletionListener
                val nextIndex = (currentTrackIndex + 1) % album.tracks.size
                currentTrackIndex = nextIndex
                playTrack(album.tracks[nextIndex])
                adapter.setSelectedTrack(album.tracks[nextIndex].id)
            }
            prepareAsync()
        }
    }

    private fun stopCurrentPlayback() {
        mediaPlayer?.apply {
            if (isPlaying) {
                stop()
            }
            release()
        }
        mediaPlayer = null
        isPlaying = false
    }

    override fun onDestroy() {
        stopCurrentPlayback()
        super.onDestroy()
    }
}
