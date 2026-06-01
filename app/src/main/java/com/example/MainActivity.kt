package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.screens.InprepMainApp
import com.example.viewmodel.InprepViewModel
import com.example.viewmodel.InprepViewModelFactory

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    val viewModel: InprepViewModel by viewModels { InprepViewModelFactory(applicationContext) }
    
    setContent {
      InprepMainApp(viewModel = viewModel)
    }
  }
}
