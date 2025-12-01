package com.rustore

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.rustore.navigation.NavGraph
import com.rustore.ui.theme.RuStoreTheme
import com.rustore.util.RuStoreApiInitializer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Инициализация RuStore API при запуске приложения
        RuStoreApiInitializer.initialize(
            context = this,
            onTokenReceived = { token ->
                Log.d("RuStore", "Access token received successfully")
                // Токен автоматически установлен в RetrofitClient
            },
            onError = { error ->
                Log.e("RuStore", "Failed to get access token", error)
                // При ошибке приложение будет использовать статические данные
            }
        )
        
        enableEdgeToEdge()
        setContent {
            RuStoreTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController, context = this)
            }
        }
    }
}