package com.example.model

import com.example.BuildConfig

/**
 * Model representing remote and local application update information.
 */
data class AppUpdateInfo(
    val isUpdateAvailable: Boolean = false,
    val isCheckFailed: Boolean = false,
    val isDevServerAuthLocked: Boolean = false,
    val currentVersionCode: Int = BuildConfig.VERSION_CODE,
    val currentVersionName: String = BuildConfig.VERSION_NAME,
    val latestVersionCode: Int = BuildConfig.VERSION_CODE,
    val latestVersionName: String = BuildConfig.VERSION_NAME,
    val releaseDate: String = "",
    val packageSizeMb: String = "",
    val releaseNotesAr: String = "",
    val telegramChannelUrl: String = "https://t.me/AS3SA",
    val directApkDownloadUrl: String = "https://k9rde.github.io/Kurdex/salati-app.apk",
    val isMandatory: Boolean = false,
    val isPreview: Boolean = false,
    val checkStatusMessage: String = "",

    // In-App Direct Download State (Progress from 0% to 100%)
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val downloadPercentage: Int = 0,
    val downloadProgressText: String = "",
    val isDownloadComplete: Boolean = false,
    val downloadedApkPath: String? = null,
    val downloadErrorMessage: String? = null
)
