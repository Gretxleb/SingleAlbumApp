package com.example.singlealbumapp.repository

import com.example.singlealbumapp.model.Album
import com.example.singlealbumapp.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException

class AlbumRepository {
    private val client = OkHttpClient()

    suspend fun loadAlbum(url: String): Album = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(url).build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Request failed: ${response.code}")
            }
            val body = response.body?.string() ?: throw IOException("Empty response body")
            parseAlbum(body)
        }
    }

    private fun parseAlbum(body: String): Album {
        val json = JSONObject(body)
        val tracks = mutableListOf<Track>()
        val tracksJson = json.getJSONArray("tracks")
        for (index in 0 until tracksJson.length()) {
            val trackJson = tracksJson.getJSONObject(index)
            tracks.add(
                Track(
                    id = trackJson.getInt("id"),
                    file = trackJson.getString("file")
                )
            )
        }
        return Album(
            id = json.getInt("id"),
            title = json.getString("title"),
            subtitle = json.getString("subtitle"),
            artist = json.getString("artist"),
            published = json.getString("published"),
            genre = json.getString("genre"),
            tracks = tracks
        )
    }
}
