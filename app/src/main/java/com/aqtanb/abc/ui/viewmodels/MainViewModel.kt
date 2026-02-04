package com.aqtanb.abc.ui.viewmodels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aqtanb.abc.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainViewModel : ViewModel() {
    private val allUsers = mutableListOf<User>()

    private val _carouselUsers = MutableLiveData<List<User>>()
    val carouselUsers: LiveData<List<User>> = _carouselUsers

    private val _filteredUsers = MutableLiveData<List<User>>()
    val filteredUsers: LiveData<List<User>> = _filteredUsers

    fun fetchUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            val url = URL("https://randomuser.me/api/?results=100")
            val connection = url.openConnection() as HttpURLConnection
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
                _carouselUsers.value = users
                _filteredUsers.value = users
            }
        }
    }

    fun filterUsers(query: String) {
        _filteredUsers.value = if (query.isBlank()) {
            allUsers.toList()
        } else {
            allUsers.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                it.email.contains(query, ignoreCase = true)
            }
        }
    }
}
