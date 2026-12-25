package com.example

import com.example.model.CalculationMethod
import com.example.model.JuristicMethod
import com.example.util.CityData
import com.example.util.PrayerCalculator
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun testPrayerCalculationForMakkahAndCairo() {
        // Makkah
        val timesMakkah = PrayerCalculator.calculateTimes(
            year = 2026,
            month = 11,
            day = 1,
            lat = 21.4225,
            lng = 39.8262,
            timeZone = 3.0,
            method = CalculationMethod.MAKKAH,
            juristic = JuristicMethod.STANDARD
        )

        assertNotNull(timesMakkah)
        val regex12 = Regex("\\d{2}:\\d{2} [صم]")
        assertTrue("Fajr should match 12h format: ${timesMakkah.fajr}", timesMakkah.fajr.matches(regex12))
        assertTrue("Sunrise should match 12h format: ${timesMakkah.sunrise}", timesMakkah.sunrise.matches(regex12))
        assertTrue("Dhuhr should match 12h format: ${timesMakkah.dhuhr}", timesMakkah.dhuhr.matches(regex12))
        assertTrue("Asr should match 12h format: ${timesMakkah.asr}", timesMakkah.asr.matches(regex12))
        assertTrue("Maghrib should match 12h format: ${timesMakkah.maghrib}", timesMakkah.maghrib.matches(regex12))
        assertTrue("Isha should match 12h format: ${timesMakkah.isha}", timesMakkah.isha.matches(regex12))
        assertEquals(6, timesMakkah.items.size)

        // Cairo
        val timesCairo = PrayerCalculator.calculateTimes(
            year = 2026,
            month = 11,
            day = 1,
            lat = 30.0444,
            lng = 31.2357,
            timeZone = 2.0,
            method = CalculationMethod.EGYPT,
            juristic = JuristicMethod.STANDARD
        )
        assertNotNull(timesCairo)
        assertTrue(timesCairo.fajr.matches(regex12))
    }

    @Test
    fun test12HourFormatWithArabicAmPm() {
        assertEquals("12:25 ص", PrayerCalculator.format12FromHourMinute(0, 25))
        assertEquals("01:25 ص", PrayerCalculator.format12FromHourMinute(1, 25))
        assertEquals("05:10 ص", PrayerCalculator.format12FromHourMinute(5, 10))
        assertEquals("12:00 م", PrayerCalculator.format12FromHourMinute(12, 0))
        assertEquals("03:45 م", PrayerCalculator.format12FromHourMinute(15, 45))
        assertEquals("07:30 م", PrayerCalculator.format12FromHourMinute(19, 30))
    }

    @Test
    fun testMosulCityAndPrayerTimes() {
        val mosulList = CityData.findCity("الموصل")
        assertTrue("Mosul should exist in CityData", mosulList.isNotEmpty())
        val mosul = mosulList.first()
        assertEquals("الموصل", mosul.nameAr)
        assertEquals("العراق", mosul.countryAr)
        assertEquals(3.0, mosul.timezone, 0.001)

        val mosulTimes = PrayerCalculator.calculateTimes(
            year = 2026,
            month = 11,
            day = 1,
            lat = mosul.latitude,
            lng = mosul.longitude,
            timeZone = mosul.timezone,
            method = CalculationMethod.MAKKAH,
            juristic = JuristicMethod.STANDARD
        )

        assertNotNull(mosulTimes)
        val regex12 = Regex("\\d{2}:\\d{2} [صم]")
        assertTrue("Fajr: ${mosulTimes.fajr}", mosulTimes.fajr.matches(regex12))
        assertTrue("Dhuhr: ${mosulTimes.dhuhr}", mosulTimes.dhuhr.matches(regex12))
        assertTrue("Asr: ${mosulTimes.asr}", mosulTimes.asr.matches(regex12))
        assertTrue("Maghrib: ${mosulTimes.maghrib}", mosulTimes.maghrib.matches(regex12))
        assertTrue("Isha: ${mosulTimes.isha}", mosulTimes.isha.matches(regex12))
    }

    @Test
    fun testQiblaAngleCalculation() {
        val qiblaCairo = PrayerCalculator.getQiblaAngle(30.0444, 31.2357)
        // Cairo to Mecca is roughly 136 degrees south-southeast
        assertTrue(qiblaCairo in 125.0..145.0)

        val distance = PrayerCalculator.getKaabaDistanceKm(30.0444, 31.2357)
        assertTrue(distance in 1200..1400)
    }

    @Test
    fun testGlobalCountriesAndCitiesLoaded() {
        assertTrue(CityData.allCities.size >= 80)
        val makkah = CityData.findCity("مكة")
        assertTrue(makkah.isNotEmpty())
        assertEquals("مكة المكرمة", makkah.first().nameAr)

        val cairo = CityData.findCity("Cairo")
        assertTrue(cairo.isNotEmpty())
        assertEquals("مصر", cairo.first().countryAr)

        val algeria = CityData.findCity("الجزائر")
        assertTrue(algeria.isNotEmpty())
    }

    @Test
    fun testAdhanVoicesListAndLookup() {
        val voices = com.example.model.AdhanVoice.ALL_VOICES
        assertTrue("At least 5 imams available", voices.size >= 5)

        val alafasy = com.example.model.AdhanVoice.getById("alafasy")
        assertEquals("الشيخ مشاري راشد العفاسي", alafasy.nameAr)
        assertEquals("adhan_alafasy", alafasy.rawName)

        val abdulbasit = com.example.model.AdhanVoice.getById("abdulbasit")
        assertEquals("الشيخ عبد الباسط عبد الصمد", abdulbasit.nameAr)
        assertEquals("adhan_abdulbasit", abdulbasit.rawName)

        val makkah = com.example.model.AdhanVoice.getById("makkah")
        assertEquals("الشيخ علي أحمد ملا", makkah.nameAr)
        assertEquals("adhan_makkah", makkah.rawName)

        val madinah = com.example.model.AdhanVoice.getById("madinah")
        assertTrue(madinah.nameAr.contains("النبوي"))

        val alaqsa = com.example.model.AdhanVoice.getById("alaqsa")
        assertTrue(alaqsa.nameAr.contains("الأقصى"))
    }

    @Test
    fun testDailyDuaRotationAndOfflineLibrary() {
        val dailyDuas = com.example.model.DuaData.dailyDuasLibrary
        assertTrue("Daily library should have at least 31 rotating duas", dailyDuas.size >= 31)

        for (dua in dailyDuas) {
            assertTrue("Dua arabic text must not be empty", dua.arabicText.isNotBlank())
            assertTrue("Dua title must not be empty", dua.titleAr.isNotBlank())
            assertTrue("Dua source must not be empty", dua.source.isNotBlank())
            assertTrue("Dua meaning must not be empty", dua.meaningAr.isNotBlank())
        }

        val calDay1 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 1)
        }
        val calDay2 = java.util.Calendar.getInstance().apply {
            set(2026, java.util.Calendar.NOVEMBER, 2)
        }

        val duaDay1 = com.example.model.DuaData.getDailyDuaForDate(calDay1, shuffleOffset = 0)
        val duaDay2 = com.example.model.DuaData.getDailyDuaForDate(calDay2, shuffleOffset = 0)

        assertNotNull("Dua for Day 1 should not be null", duaDay1)
        assertNotNull("Dua for Day 2 should not be null", duaDay2)
        assertNotEquals("Day 1 and Day 2 should have different rotating duas", duaDay1.id, duaDay2.id)

        // Test manual shuffle / cycle
        val shuffledDua = com.example.model.DuaData.getDailyDuaForDate(calDay1, shuffleOffset = 1)
        assertNotNull(shuffledDua)
        assertNotEquals("Offset 1 should yield different dua than offset 0", duaDay1.id, shuffledDua.id)
    }

    @Test
    fun testAppUpdateInfoAndLogic() {
        val updateInfo = com.example.model.AppUpdateInfo(
            isUpdateAvailable = true,
            currentVersionCode = 1,
            currentVersionName = "1.2.0",
            latestVersionCode = 2,
            latestVersionName = "1.3.0",
            releaseNotesAr = "ميزات إضافية جديدة",
            telegramChannelUrl = com.example.util.AppUpdateChecker.TELEGRAM_CHANNEL_URL,
            directApkDownloadUrl = com.example.util.AppUpdateChecker.DIRECT_APK_DOWNLOAD_URL,
            isMandatory = false
        )

        assertTrue(updateInfo.isUpdateAvailable)
        assertEquals(1, updateInfo.currentVersionCode)
        assertEquals(2, updateInfo.latestVersionCode)
        assertTrue(updateInfo.latestVersionCode > updateInfo.currentVersionCode)
        assertEquals("https://t.me/AS3SA", updateInfo.telegramChannelUrl)
        assertTrue(updateInfo.directApkDownloadUrl.endsWith("salati-app.apk"))

        val downloadingInfo = updateInfo.copy(
            isDownloading = true,
            downloadProgress = 0.5f,
            downloadPercentage = 50,
            downloadProgressText = "14.5 ميغابايت / 29.0 ميغابايت"
        )
        assertTrue(downloadingInfo.isDownloading)
        assertEquals(0.5f, downloadingInfo.downloadProgress, 0.001f)
        assertEquals(50, downloadingInfo.downloadPercentage)
        assertEquals("14.5 ميغابايت / 29.0 ميغابايت", downloadingInfo.downloadProgressText)
    }

    @Test
    fun testQuranWirdAndInteractiveAdhkarData() {
        val surahs = com.example.model.QuranWirdData.surahs
        assertTrue("Should have curated Quran Wird surahs", surahs.size >= 5)
        assertTrue("Kahf should be Friday recommended", surahs.any { it.id == "kahf_wird" && it.isFridayRecommended })

        val periods = com.example.model.InteractiveAdhkarData.periods
        assertEquals(4, periods.size)
        for (period in periods) {
            val items = com.example.model.InteractiveAdhkarData.allItems.filter { it.period == period }
            assertTrue("Period $period should have items", items.isNotEmpty())
            assertTrue("All items in $period must have positive target", items.all { it.targetCount > 0 && it.arabicText.isNotBlank() })
        }
    }

    @Test
    fun testQiblaAtMakkahAndVersionConstants() {
        // Check Mosul Iraq Qibla angle roughly south (~190 degrees)
        val qiblaMosul = PrayerCalculator.getQiblaAngle(36.3489, 43.1577)
        assertTrue("Mosul Qibla should point South/Southwest (~190 deg), got $qiblaMosul", qiblaMosul in 180.0..200.0)
        assertEquals(17, com.example.util.AppUpdateChecker.CURRENT_VERSION_CODE)
        assertEquals("1.4.13", com.example.util.AppUpdateChecker.CURRENT_VERSION_NAME)
    }

    @Test
    fun testMosulPrayerAccuracyEquinoxOffsetsAndHijri() {
        // Mosul 2026-12-24 MWL (matches AlAdhan API exact minutes)
        val winter = PrayerCalculator.calculateTimes(
            year = 2026,
            month = 12,
            day = 24,
            lat = 36.34,
            lng = 43.13,
            timeZone = 3.0,
            method = CalculationMethod.MWL,
            juristic = JuristicMethod.STANDARD
        )
        assertEquals("05:44 ص", winter.fajr)
        assertEquals("07:16 ص", winter.sunrise)
        assertEquals("12:07 م", winter.dhuhr)
        assertEquals("02:40 م", winter.asr)
        assertEquals("04:58 م", winter.maghrib)
        assertEquals("06:25 م", winter.isha)

        // Manual +5 min Dhuhr Iraq mosque precaution offset
        val winterWithOffset = PrayerCalculator.calculateTimes(
            year = 2026,
            month = 12,
            day = 24,
            lat = 36.34,
            lng = 43.13,
            timeZone = 3.0,
            method = CalculationMethod.MWL,
            juristic = JuristicMethod.STANDARD,
            dhuhrOffset = 5
        )
        assertEquals("12:12 م", winterWithOffset.dhuhr)

        // Mosul 2026-03-21 Equinox (regression test for old Equation of Time 24h wrap bug)
        val equinox = PrayerCalculator.calculateTimes(
            year = 2026,
            month = 3,
            day = 21,
            lat = 36.34,
            lng = 43.13,
            timeZone = 3.0,
            method = CalculationMethod.MWL,
            juristic = JuristicMethod.STANDARD
        )
        assertEquals("04:44 ص", equinox.fajr)
        assertEquals("06:10 ص", equinox.sunrise)
        assertEquals("12:15 م", equinox.dhuhr)
        assertEquals("03:42 م", equinox.asr)
        assertEquals("06:20 م", equinox.maghrib)
        assertEquals("07:41 م", equinox.isha)

        // Time parsing & offset helpers
        assertEquals(Pair(12, 7), PrayerCalculator.parseTimeToHourMinute("12:07 م"))
        assertEquals(Pair(0, 5), PrayerCalculator.parseTimeToHourMinute("12:05 ص"))
        assertEquals(Pair(12, 12), PrayerCalculator.applyMinuteOffset("12:07", 5))
        assertEquals(Pair(23, 55), PrayerCalculator.applyMinuteOffset("00:05", -10))

        // Hijri date accuracy (no off-by-1 truncation)
        val hijri = PrayerCalculator.getHijriDate(2026, 12, 24)
        assertTrue("Expected 1448 هـ in $hijri", hijri.contains("1448 هـ"))
        assertTrue("Expected رجب in $hijri", hijri.contains("رجب"))
        assertTrue("Expected 14 رجب in $hijri", hijri.startsWith("14 "))
    }

    @Test
    fun testApkArchiveMetadataValidation() {
        val pkg = "com.aistudio.vakittesbih.kzqwpm"
        assertNull(
            com.example.util.AppUpdateChecker.validateArchiveMetadata(
                expectedPackageName = pkg,
                archivePackageName = pkg,
                installedVersionCode = 16L,
                archiveVersionCode = 17L,
                installedCertDigests = setOf("abc123"),
                archiveCertDigests = setOf("abc123")
            )
        )
        assertNotNull(
            com.example.util.AppUpdateChecker.validateArchiveMetadata(
                expectedPackageName = pkg,
                archivePackageName = "com.other.app",
                installedVersionCode = 16L,
                archiveVersionCode = 17L
            )
        )
        assertNotNull(
            com.example.util.AppUpdateChecker.validateArchiveMetadata(
                expectedPackageName = pkg,
                archivePackageName = pkg,
                installedVersionCode = 16L,
                archiveVersionCode = 16L
            )
        )
        assertNotNull(
            com.example.util.AppUpdateChecker.validateArchiveMetadata(
                expectedPackageName = pkg,
                archivePackageName = pkg,
                installedVersionCode = 16L,
                archiveVersionCode = 17L,
                installedCertDigests = setOf("abc123"),
                archiveCertDigests = setOf("def456")
            )
        )
    }

    @Test
    fun testGitHubUpdateUrlResolutionAndVersionComparison() {
        val urls = com.example.util.AppUpdateChecker.resolveCandidateUpdateUrls("https://github.com/myuser/salati-app")
        assertTrue(urls.any { it == "https://raw.githubusercontent.com/myuser/salati-app/main/docs/version.json" })
        assertTrue(urls.any { it == "https://raw.githubusercontent.com/myuser/salati-app/main/download-web/version.json" })
        assertTrue(urls.any { it == "https://raw.githubusercontent.com/myuser/salati-app/master/download-web/version.json" })
        assertTrue(urls.any { it == "https://api.github.com/repos/myuser/salati-app/releases/latest" })

        assertTrue(com.example.util.AppUpdateChecker.isRemoteVersionNewer(13, 13, "1.5.0", "1.4.9"))
        assertTrue(com.example.util.AppUpdateChecker.isRemoteVersionNewer(12, 13, "1.5.0", "1.4.9"))
        assertFalse(com.example.util.AppUpdateChecker.isRemoteVersionNewer(14, 13, "1.4.8", "1.4.9"))
        assertFalse(com.example.util.AppUpdateChecker.isRemoteVersionNewer(13, 13, "1.4.9", "1.4.9"))
        assertTrue(com.example.util.AppUpdateChecker.isRemoteVersionNewer(14, 13, "1.4.9", "1.4.9"))

        assertEquals(
            "https://k9rde.github.io/Kurdex/version.json?t=12345",
            com.example.util.AppUpdateChecker.appendCacheBuster("https://k9rde.github.io/Kurdex/version.json", 12345L)
        )
        assertEquals(
            "https://k9rde.github.io/Kurdex/version.json?v=1&t=12345",
            com.example.util.AppUpdateChecker.appendCacheBuster("https://k9rde.github.io/Kurdex/version.json?v=1", 12345L)
        )
    }

    @Test
    fun testReleaseNotesEmojiFormattingAndExtraction() {
        val raw = "• إضافة بوصلة القبلة الذكية\n- تحديث الأدعية والأذكار اليومية\n• مزامنة دورية عبر WorkManager عند تغير الموقع"
        val items = com.example.util.AppUpdateChecker.extractReleaseNoteItems(raw)
        assertEquals(3, items.size)
        assertEquals("🧭", items[0].first)
        assertEquals("🤲", items[1].first)
        assertEquals("🔄", items[2].first)

        val alreadyPrefixed = "🔔 إشعار الأذان التلقائي\n📱 تصميم زجاجي محسن"
        val parsed = com.example.util.AppUpdateChecker.extractReleaseNoteItems(alreadyPrefixed)
        assertEquals("🔔", parsed[0].first)
        assertEquals("إشعار الأذان التلقائي", parsed[0].second)
        assertEquals("📱", parsed[1].first)
        assertEquals("تصميم زجاجي محسن", parsed[1].second)
    }
}
