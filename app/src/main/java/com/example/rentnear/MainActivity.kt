package com.example.rentnear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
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

            val loggedIn by  sessionManager.isLoggedIn.collectAsStateWithLifecycle(initialValue = false)
            RentNearTheme {
                 if(!loggedIn)
                 {
                     AuthScreen(authState, authViewModel)
                 }else
                 {
                     RentNearNavHost()
                 }
                }
            }
        }

}
