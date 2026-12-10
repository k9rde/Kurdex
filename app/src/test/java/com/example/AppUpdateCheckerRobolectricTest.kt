package com.example

import com.example.util.AppUpdateChecker
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppUpdateCheckerRobolectricTest {

    @Test
    fun parseVersionManifestAndGithubReleasePayload() {
        val parsedManifest = AppUpdateChecker.parseVersionOrGithubJson(
            JSONObject(
                """
                {
                  "versionCode": 13,
                  "versionName": "1.5.0",
                  "releaseDate": "2026-12-10",
                  "apkSizeMb": "29.3 MB",
                  "releaseNotes": "• تحسين الأداء",
                  "downloadUrl": "https://k9rde.github.io/Kurdex/salati-app.apk"
                }
                """.trimIndent()
            ),
            installedCode = 13,
            installedName = "1.4.9"
        )

        assertNotNull(parsedManifest)
        // Semantic version 1.5.0 > 1.4.9 must trigger update even when versionCode matches
        assertTrue(parsedManifest!!.isUpdateAvailable)
        assertEquals("2026-12-10", parsedManifest.releaseDate)
        assertEquals("29.3 MB", parsedManifest.packageSizeMb)

        val sameVersionManifest = AppUpdateChecker.parseVersionOrGithubJson(
            JSONObject(
                """
                {
                  "versionCode": 13,
                  "versionName": "1.4.9",
                  "releaseDate": "2026-12-10",
                  "apkSizeMb": "29.3 MB",
                  "releaseNotes": "• نسخة مطابقة",
                  "downloadUrl": "https://k9rde.github.io/Kurdex/salati-app.apk"
                }
                """.trimIndent()
            ),
            installedCode = 13,
            installedName = "1.4.9"
        )
        assertNotNull(sameVersionManifest)
        assertFalse(sameVersionManifest!!.isUpdateAvailable)

        val parsedGithub = AppUpdateChecker.parseVersionOrGithubJson(
            JSONObject(
                """
                {
                  "tag_name": "v1.5.1",
                  "published_at": "2026-12-10T18:30:00Z",
                  "body": "• إصلاح شامل",
                  "assets": [
                    {
                      "name": "salati-app.apk",
                      "size": 30723276,
                      "browser_download_url": "https://github.com/k9rde/Kurdex/releases/download/v1.5.1/salati-app.apk"
                    }
                  ]
                }
                """.trimIndent()
            ),
            installedCode = 13,
            installedName = "1.4.9"
        )
        assertNotNull(parsedGithub)
        assertTrue(parsedGithub!!.isUpdateAvailable)
        assertEquals("2026-12-10", parsedGithub.releaseDate)
        assertEquals("29.3 MB", parsedGithub.packageSizeMb)
        assertEquals(
            "https://github.com/k9rde/Kurdex/releases/download/v1.5.1/salati-app.apk",
            parsedGithub.directApkDownloadUrl
        )
    }
}
