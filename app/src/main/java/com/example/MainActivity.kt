package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ui.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  private val viewModel: AppViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val isDark by viewModel.isDarkMode.collectAsState()
      MyApplicationTheme(darkTheme = isDark) {
        val page by viewModel.activePage.collectAsState()

        when (page) {
          ActivePage.Splash -> {
            SplashScreen(onTimeout = {
              viewModel.navigateTo(ActivePage.Login)
            })
          }
          ActivePage.Login -> {
            LoginScreen(viewModel = viewModel)
          }
          ActivePage.Onboarding -> {
            OnboardingScreen(viewModel = viewModel)
          }
          else -> {
            MainLayout(viewModel = viewModel) {
              when (page) {
                ActivePage.Dashboard -> DashboardScreen(viewModel = viewModel)
                ActivePage.Chat -> ChatScreen(viewModel = viewModel)
                ActivePage.ExtremeCoding -> ExtremeCodingScreen(viewModel = viewModel)
                ActivePage.Research -> ResearchCenterScreen(viewModel = viewModel)
                ActivePage.Imagestudio -> ImageStudioScreen(viewModel = viewModel)
                ActivePage.Videostudio -> VideoStudioScreen(viewModel = viewModel)
                ActivePage.Weather -> WeatherCenterScreen(viewModel = viewModel)
                ActivePage.Games -> GamesScreen(viewModel = viewModel)
                ActivePage.Settings -> SettingsScreen(viewModel = viewModel)
                ActivePage.Admin -> AdminPanelScreen(viewModel = viewModel)
                else -> DashboardScreen(viewModel = viewModel)
              }
            }
          }
        }
      }
    }
  }
}
