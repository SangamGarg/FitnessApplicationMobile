package com.muscleplay.app.core.network.device

import android.os.Build
import androidx.core.content.pm.PackageInfoCompat
import com.muscleplay.app.core.network.auth.AndroidAppContext
import java.util.Locale
import java.util.UUID

actual class DeviceInstallationManager {
    private var cachedDeviceId: String? = null

    actual fun getDeviceId(): String {
        cachedDeviceId?.let { return it }
        val newId = UUID.randomUUID().toString()
        cachedDeviceId = newId
        return newId
    }

    actual fun getDeviceInfo(): DeviceInfo {
        val ctx = AndroidAppContext.applicationContext
        val packageInfo = try {
            ctx?.let { it.packageManager.getPackageInfo(it.packageName, 0) }
        } catch (e: Throwable) {
            null
        }

        val appVersionName = packageInfo?.versionName?.ifBlank { "1.0.0" } ?: "1.0.0"

        val versionCode = if (packageInfo != null) {
            try {
                PackageInfoCompat.getLongVersionCode(packageInfo)
            } catch (e: Throwable) {
                @Suppress("DEPRECATION")
                packageInfo.versionCode.toLong()
            }
        } else {
            1L
        }

        val sdkInt = Build.VERSION.SDK_INT
        val releaseVersion = Build.VERSION.RELEASE ?: "Android"
        val osVersionFormatted = "OS: $releaseVersion, SDK: $sdkInt, Build: $versionCode"

        val model = "${Build.MODEL} (${DevicePlatform.ANDROID})" ?: "Android Device"
        val manufacturer = Build.MANUFACTURER ?: "Android"
        val manufacturerReturn = Build.MANUFACTURER?.uppercase(Locale.ROOT) ?: "Android"

        val deviceName = if (model.startsWith(manufacturer, ignoreCase = true)) {
            model.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        } else {
            "${manufacturer.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }} $model".trim()
        }

        return DeviceInfo(
            deviceId = getDeviceId(),
            platform = DevicePlatform.ANDROID,
            deviceName = deviceName.ifBlank { "Android Device" },
            appVersion = appVersionName,
            osVersion = osVersionFormatted,
            deviceModel = model,
            manufacturer = manufacturerReturn
        )
    }
}
