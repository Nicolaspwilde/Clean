package com.example.pomodorotimerfornothing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.example.pomodorotimerfornothing.ui.theme.PomodoroTimerForNothingTheme

class MainActivity : ComponentActivity() {

    private val viewModel: PomodoroTimerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            // theme state saved during configuration changes
            var isDarkTheme by remember { mutableStateOf(true) }

            PomodoroTimerForNothingTheme(darkTheme = isDarkTheme) {

                var showSplash by remember { mutableStateOf(true) }

                if (showSplash) {
                    SplashScreen(
                        onSplashComplete = { showSplash = false }
                    )
                } else {
                    PomodoroTimerScreen(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = { isDarkTheme = !isDarkTheme }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PomodoroTimerPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dummyViewModel = PomodoroTimerViewModel(context.applicationContext as android.app.Application)

    PomodoroTimerForNothingTheme {
        PomodoroTimerScreen(
            viewModel = dummyViewModel,
            isDarkTheme = true,
            onThemeToggle = {}
        )
    }
}
