package com.rustore.ui.screens.appdetails

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun AppDetailsScreen(
    appId: String,
    viewModel: AppDetailsViewModel = viewModel(),
    onNavigateBack: () -> Unit,
    onNavigateToScreenshots: (List<String>, Int) -> Unit = { _, _ -> }
) {
    val app by viewModel.app.collectAsState()
    val installState by viewModel.installState.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showPermissionDialog by remember { mutableStateOf(false) }
    
    LaunchedEffect(appId) {
        viewModel.loadApp(appId)
    }
    
    LaunchedEffect(installState) {
        if (installState is InstallState.Success) {
            // Можно показать уведомление об успешной установке
        }
    }
    
    if (isLoading) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else if (app == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = errorMessage ?: "Приложение не найдено",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    } else {
        app?.let { appData ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                    
                    Spacer(modifier = Modifier.weight(1f))
                }
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        AsyncImage(
                            model = appData.icon,
                            contentDescription = appData.name,
                            modifier = Modifier.size(96.dp),
                            contentScale = ContentScale.Fit
                        )
                        
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = appData.name,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold
                            )
                            
                            Text(
                                text = appData.developer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Text(
                                text = appData.category.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            
                            Text(
                                text = appData.ageRating.displayName,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    
                    when (installState) {
                        is InstallState.Installing -> {
                            Button(
                                onClick = { },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = false
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Text("Установка...", modifier = Modifier.padding(start = 8.dp))
                            }
                        }
                        is InstallState.PermissionRequired -> {
                            Button(
                                onClick = { showPermissionDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Установить")
                            }
                        }
                        else -> {
                            Button(
                                onClick = { viewModel.installApp(appData.apkUrl) },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = appData.apkUrl != null
                            ) {
                                Text(if (appData.apkUrl != null) "Установить" else "APK недоступен")
                            }
                        }
                    }
                    
                    if (installState is InstallState.Error) {
                        Text(
                            text = (installState as InstallState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    
                    if (appData.screenshots.isNotEmpty()) {
                        Text(
                            text = "Скриншоты",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            itemsIndexed(appData.screenshots) { index, screenshot ->
                                Card(
                                    modifier = Modifier
                                        .size(width = 200.dp, height = 350.dp)
                                        .clickable {
                                            onNavigateToScreenshots(appData.screenshots, index)
                                        }
                                ) {
                                    AsyncImage(
                                        model = screenshot,
                                        contentDescription = "Скриншот",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                    
                    Text(
                        text = "Описание",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Text(
                        text = appData.fullDescription,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
            
            if (showPermissionDialog) {
                AlertDialog(
                    onDismissRequest = { showPermissionDialog = false },
                    title = { Text("Разрешение на установку") },
                    text = { Text("Для установки приложений необходимо разрешить установку из неизвестных источников в настройках.") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showPermissionDialog = false
                                viewModel.requestInstallPermission()
                            }
                        ) {
                            Text("Открыть настройки")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showPermissionDialog = false }
                        ) {
                            Text("Отмена")
                        }
                    }
                )
            }
        }
    }
}

