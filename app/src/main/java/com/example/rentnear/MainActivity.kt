package com.example.rentnear

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.navigation.RentNearNavHost
import com.example.rentnear.ui.auth.AuthScreen
import com.example.rentnear.ui.viewModels.AuthviewModel
import com.example.rentnear.ui.theme.RentNearTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val authViewModel: AuthviewModel by viewModels()

    @Inject
    lateinit var sessionManager: SessionManager
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {

            val authState by authViewModel.authState.collectAsStateWithLifecycle()
            val currentSession by authViewModel.currentSesssion.collectAsStateWithLifecycle()
            val sessionRestorationState by authViewModel.sessionRestorationStatus.collectAsStateWithLifecycle()
            val loggedIn by sessionManager.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)

            Log.d("session", "currentSession: ${currentSession}, sessionRestorationState: ${sessionRestorationState}, loggedIn: ${loggedIn}")
            RentNearTheme {
//                 if(!loggedIn)
//                 {
//                     AuthScreen(authState, authViewModel)
//                 }else
//                 {
//                     RentNearNavHost()
//                 }
                when {
                    currentSession != null && loggedIn-> RentNearNavHost()
//                    true -> RentNearNavHost()
                    sessionRestorationState -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,

                        ) {

                            CircularProgressIndicator()
                        }
                    }
                    else -> {
                        AuthScreen(authState, authViewModel)
                    }

                }
            }
        }
    }
}
