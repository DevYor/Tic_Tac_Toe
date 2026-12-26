package com.devyor.tictacyor

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.devyor.tictacyor.audio.RetroSoundManager
import com.devyor.tictacyor.ui.TicTacYorScreen
import com.devyor.tictacyor.ui.theme.TicTacYorTheme

class MainActivity : ComponentActivity() {

  private lateinit var soundManager: RetroSoundManager

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    soundManager = RetroSoundManager(this)

    enableEdgeToEdge(
      statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
      navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
    )
    setContent {
      TicTacYorTheme {
        Surface(
          modifier = Modifier.fillMaxSize(),
          color = MaterialTheme.colorScheme.background,
        ) {
          TicTacYorScreen(
            audioController = soundManager,
            onExitApp = { finish() },
          )
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    soundManager.onResume()
  }

  override fun onPause() {
    soundManager.onPause()
    super.onPause()
  }

  override fun onDestroy() {
    soundManager.release()
    super.onDestroy()
  }
}
