package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.FreightQuoteViewModel
import com.example.ui.JaebenezerScreen
import com.example.ui.theme.JaebenezerTheme

class MainActivity : ComponentActivity() {
  private val viewModel: FreightQuoteViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      JaebenezerTheme {
        JaebenezerScreen(viewModel = viewModel)
      }
    }
  }
}
