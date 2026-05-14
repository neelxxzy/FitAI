package com.fitai.fitai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.fitai.fitai.navigation.FitAINavGraph
import com.fitai.fitai.navigation.Routes
import com.fitai.fitai.ui.theme.FitAITheme
import com.google.firebase.auth.FirebaseAuth


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FitAITheme {
                Surface(modifier = Modifier.fillMaxSize()) {

                    val navController = rememberNavController()

                    // If user is already logged in, go straight to Dashboard
                    val startDestination by remember {
                        mutableStateOf(
                            if (FirebaseAuth.getInstance().currentUser != null)
                                Routes.DASHBOARD
                            else
                                Routes.LOGIN
                        )
                    }

                    FitAINavGraph(
                        navController = navController,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}
