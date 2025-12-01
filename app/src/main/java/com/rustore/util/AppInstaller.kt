package com.rustore.util

import android.content.Context
import android.content.pm.PackageInstaller
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.net.URL

class AppInstaller(private val context: Context) {
    
    @RequiresApi(Build.VERSION_CODES.LOLLIPOP)
    suspend fun installApp(apkUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val packageInstaller = context.packageManager.packageInstaller
            val sessionParams = PackageInstaller.SessionParams(
                PackageInstaller.SessionParams.MODE_FULL_INSTALL
            )
            val sessionId = packageInstaller.createSession(sessionParams)
            val session = packageInstaller.openSession(sessionId)
            
            // Скачиваем APK файл
            val apkFile = downloadApk(apkUrl)
            
            // Копируем APK в сессию установки
            val inputStream = FileInputStream(apkFile)
            val outputStream = session.openWrite("app.apk", 0, -1)
            
            inputStream.copyTo(outputStream)
            session.fsync(outputStream)
            inputStream.close()
            outputStream.close()
            
            // Создаем Intent для получения результата установки
            val intent = android.content.Intent(context, InstallResultReceiver::class.java)
            val pendingIntent = android.app.PendingIntent.getBroadcast(
                context,
                0,
                intent,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
            )
            
            // Запускаем установку
            session.commit(pendingIntent.intentSender)
            session.close()
            
            // Удаляем временный файл
            apkFile.delete()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun downloadApk(url: String): File = withContext(Dispatchers.IO) {
        val urlConnection = URL(url).openConnection()
        val inputStream = urlConnection.getInputStream()
        val outputFile = File(context.cacheDir, "temp_app.apk")
        outputFile.outputStream().use { output ->
            inputStream.copyTo(output)
        }
        inputStream.close()
        outputFile
    }
}

