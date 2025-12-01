package com.rustore.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller

class InstallResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, -1)
        when (status) {
            PackageInstaller.STATUS_SUCCESS -> {
                // Установка успешна
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                // Установка отменена
            }
            PackageInstaller.STATUS_FAILURE_BLOCKED -> {
                // Установка заблокирована
            }
            PackageInstaller.STATUS_FAILURE_INVALID -> {
                // Неверный APK
            }
            PackageInstaller.STATUS_FAILURE_CONFLICT -> {
                // Конфликт с существующим приложением
            }
            PackageInstaller.STATUS_FAILURE_STORAGE -> {
                // Недостаточно места
            }
            PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> {
                // Несовместимо с устройством
            }
        }
    }
}

