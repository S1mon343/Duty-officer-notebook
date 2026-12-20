package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.data.HandbookPreferences
import com.example.ui.DutyOfficerApp
import com.example.viewmodel.HandbookViewModel

class MainActivity : ComponentActivity() {

    private val handbookViewModel: HandbookViewModel by viewModels {
        HandbookViewModel.Factory(HandbookPreferences(applicationContext))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            DutyOfficerApp(viewModel = handbookViewModel)
        }
    }
}
