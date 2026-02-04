package com.aqtanb.abc.utils

import android.graphics.BitmapFactory
import android.widget.ImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

fun ImageView.loadUrl(url: String) {
    CoroutineScope(Dispatchers.IO).launch {
        val bitmap = URL(url).openStream().use { BitmapFactory.decodeStream(it) }
        withContext(Dispatchers.Main) {
            setImageBitmap(bitmap)
        }
    }
}
