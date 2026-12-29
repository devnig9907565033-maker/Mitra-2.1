package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ai.MitraAiService
import com.example.ai.configureAppCheck
import com.example.data.local.LanguagePreferences
import com.example.data.local.RoomMitraDatabase
import com.example.data.remote.FirestoreCloudSync
import com.example.data.repository.RoomMitraRepository
import com.example.ui.screen.RoomMitraScreen
import com.example.ui.state.RoomMitraViewModel
import com.example.ui.theme.RoomMitraTheme

class MainActivity : ComponentActivity() {
    private val viewModel: RoomMitraViewModel by viewModels {
        val database = RoomMitraDatabase.getInstance(applicationContext)
        val repository = RoomMitraRepository(database.roomMitraDao())
        val languagePreferences = LanguagePreferences(applicationContext)
        val aiService = MitraAiService()
        val cloudSync = FirestoreCloudSync(applicationContext)
        RoomMitraViewModel.Factory(repository, languagePreferences, aiService, cloudSync)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Always ensure window opens cleanly & visibly (never blocked by stale FLAG_SECURE)
        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        // Initialize Firebase App Check BEFORE any Firebase AI or ViewModel invocation
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            RoomMitraTheme {
                RoomMitraScreen(viewModel = viewModel)
            }
        }
    }
}
