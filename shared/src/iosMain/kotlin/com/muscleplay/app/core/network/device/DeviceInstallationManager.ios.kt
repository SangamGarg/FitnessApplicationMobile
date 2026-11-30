@file:OptIn(ExperimentalForeignApi::class)

package com.muscleplay.app.core.network.device

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.toKString
import platform.Foundation.NSBundle
import platform.Foundation.NSUUID
import platform.UIKit.UIDevice
import platform.posix.uname
import platform.posix.utsname

actual class DeviceInstallationManager {
    private var cachedDeviceId: String? = null

    actual fun getDeviceId(): String {
        cachedDeviceId?.let { return it }
        val id = UIDevice.currentDevice.identifierForVendor?.UUIDString ?: NSUUID().UUIDString
        cachedDeviceId = id
        return id
    }

    actual fun getDeviceInfo(): DeviceInfo {
        val bundle = NSBundle.mainBundle
        val appVersionName =
            (bundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String)?.ifBlank { "1.0.0" }
                ?: "1.0.0"
        val buildNumber =
            (bundle.objectForInfoDictionaryKey("CFBundleVersion") as? String)?.ifBlank { "1" }
                ?: "1"

        val systemVersion = UIDevice.currentDevice.systemVersion
        val osVersionFormatted = "iOS $systemVersion (Build $buildNumber)"

        val modelCode = "${getMachineModel()} (${DevicePlatform.IOS})"
        val deviceName = UIDevice.currentDevice.name.ifBlank { modelCode }

        return DeviceInfo(
            deviceId = getDeviceId(),
            platform = DevicePlatform.IOS,
            deviceName = deviceName,
            appVersion = appVersionName,
            osVersion = osVersionFormatted,
            deviceModel = modelCode,
            manufacturer = "Apple"
        )
    }

    private fun getMachineModel(): String {
        return memScoped {
            val systemInfo = alloc<utsname>()
            if (uname(systemInfo.ptr) == 0) {
                systemInfo.machine.toKString().ifBlank { UIDevice.currentDevice.model }
            } else {
                UIDevice.currentDevice.model
            }
        }
    }
}
