package com.adamdrabo.eggtimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels

class MainActivity : ComponentActivity() {
    private val viewModel by viewModels<EggTimerViewModel>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EggTimerTheme {
                EggTimerScreen(
                    timer = viewModel.timer,
                    onSelect = viewModel::select,
                    onToggle = viewModel::toggle,
                    onReset = viewModel::reset
                )
            }
        }
    }
}
