package com.example.singlealbumapp.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.singlealbumapp.model.Album
import com.example.singlealbumapp.repository.AlbumRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AlbumViewModel(
    private val repository: AlbumRepository = AlbumRepository()
) : ViewModel() {

    private val _albumState = MutableStateFlow<AlbumUiState>(AlbumUiState.Loading)
    val albumState: StateFlow<AlbumUiState> = _albumState.asStateFlow()

    private var currentAlbum: Album? = null
    private var currentTrackIndex: Int = -1

    fun loadAlbum(url: String) {
        viewModelScope.launch {
            _albumState.value = AlbumUiState.Loading
            try {
                val album = repository.loadAlbum(url)
                currentAlbum = album
                _albumState.value = AlbumUiState.Success(album)
            } catch (_: Exception) {
                _albumState.value = AlbumUiState.Error
            }
        }
    }

    fun onTrackSelected(trackIndex: Int) {
        currentTrackIndex = trackIndex
    }

    fun currentTrackIndex(): Int = currentTrackIndex

    fun getCurrentAlbum(): Album? = currentAlbum
}

sealed interface AlbumUiState {
    data object Loading : AlbumUiState
    data class Success(val album: Album) : AlbumUiState
    data object Error : AlbumUiState
}
