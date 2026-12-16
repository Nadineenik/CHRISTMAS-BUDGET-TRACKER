package com.nadinee.christmasbudgettracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.nadinee.christmasbudgettracker.navigation.AppNavigation
import com.nadinee.christmasbudgettracker.ui.theme.ChristmasBudgetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ChristmasBudgetApplication
        setContent {
            ChristmasBudgetTheme {
                AppNavigation(repository = app.repository)
            }
        }
    }
}
