package com.aqtanb.abc.ui.viewmodels

import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aqtanb.abc.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.net.HttpURLConnection
import java.net.URL

class MainViewModel : ViewModel() {
    private val allUsers = mutableListOf<User>()

    private val _carouselUsers = MutableStateFlow<List<User>>(emptyList())
    val carouselUsers: StateFlow<List<User>> = _carouselUsers.asStateFlow()

    private val _filteredUsers = MutableStateFlow<List<User>>(emptyList())
    val filteredUsers: StateFlow<List<User>> = _filteredUsers.asStateFlow()

    private val _top3Characters = MutableStateFlow<List<Pair<Char, Int>>>(emptyList())
    val top3Characters: StateFlow<List<Pair<Char, Int>>> = _top3Characters.asStateFlow()

    private val _images = MutableStateFlow<Map<String, ImageBitmap>>(emptyMap())
    val images: StateFlow<Map<String, ImageBitmap>> = _images.asStateFlow()

    fun fetchUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            val url = URL("https://randomuser.me/api/?results=100")
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"

                val response = connection.inputStream.bufferedReader().readText()
                val json = JSONObject(response)
                val results = json.getJSONArray("results")

                val users = mutableListOf<User>()
                for (i in 0 until results.length()) {
                    val result = results.getJSONObject(i)
                    val name = result.getJSONObject("name")
                    val picture = result.getJSONObject("picture")

                    users.add(User(
                        fullName = "${name.getString("first")} ${name.getString("last")}",
                        email = result.getString("email"),
                        imageUrl = picture.getString("large")
                    ))
                }

                withContext(Dispatchers.Main) {
                    allUsers.clear()
                    allUsers.addAll(users)
                    _carouselUsers.update { users }
                    _filteredUsers.update { users }
                    recalculateStats(users)
                }
            } finally {
                connection.disconnect()
            }
        }
    }

    fun filterUsers(query: String) {
        _filteredUsers.update {
            if (query.isBlank()) {
                allUsers.toList()
            } else {
                allUsers.filter {
                    it.fullName.contains(query, ignoreCase = true) ||
                        it.email.contains(query, ignoreCase = true)
                }
            }
        }
        recalculateStats(_filteredUsers.value)
    }

    fun loadImage(url: String) {
        if (_images.value.containsKey(url)) return

        viewModelScope.launch(Dispatchers.IO) {
            val connection = URL(url).openConnection() as HttpURLConnection
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 5000
                val bitmap = connection.inputStream.use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                }
                if (bitmap != null) {
                    _images.update { it + (url to bitmap) }
                }
            } catch (_: Exception) {
            } finally {
                connection.disconnect()
            }
        }
    }

    private fun recalculateStats(users: List<User>) {
        val charCount = mutableMapOf<Char, Int>()
        for (user in users) {
            for (char in user.fullName.lowercase()) {
                if (!char.isWhitespace()) {
                    charCount[char] = (charCount[char] ?: 0) + 1
                }
            }
        }
        _top3Characters.update { charCount.entries.sortedByDescending { it.value }.take(3).map { it.key to it.value } }
    }
}
