package com.aqtanb.abc

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.aqtanb.abc.ui.MainScreen
import com.aqtanb.abc.ui.theme.MainTheme
import com.aqtanb.abc.ui.viewmodels.MainViewModel

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val viewModel = ViewModelProvider(this)[MainViewModel::class.java]
        setContent {
            MainTheme {
                MainScreen(viewModel)
            }
        }
    }
}
