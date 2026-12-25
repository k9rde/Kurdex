package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.model.CalculationMethod
import com.example.model.City
import com.example.model.DayPrayerTimes
import com.example.model.JuristicMethod
import com.example.model.PrayerItem
import com.example.model.PrayerType
import com.example.util.PrayerCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class OnlinePrayerFetchResult(
    val dayTimes: DayPrayerTimes,
    val rawCacheJson: String
)

object OnlinePrayerSyncManager {
    private const val TAG = "OnlinePrayerSync"

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun isNetworkAvailable(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            val network = cm?.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    fun buildCacheKey(
        cityId: String,
        year: Int,
        month: Int,
        day: Int,
        method: CalculationMethod,
        juristic: JuristicMethod
    ): String = "${cityId}_${year}_${month}_${day}_${method.name}_${juristic.name}"

    fun buildRawCacheJson(
        fajrRaw: String,
        sunriseRaw: String,
        dhuhrRaw: String,
        asrRaw: String,
        maghribRaw: String,
        ishaRaw: String,
        midnightRaw: String,
        hijriFormatted: String
    ): String {
        return JSONObject().apply {
            put("fajr", fajrRaw)
            put("sunrise", sunriseRaw)
            put("dhuhr", dhuhrRaw)
            put("asr", asrRaw)
            put("maghrib", maghribRaw)
            put("isha", ishaRaw)
            put("midnight", midnightRaw)
            put("hijri", hijriFormatted)
        }.toString()
    }

    /**
     * Single source of truth for assembling a day's prayer times from raw (un-offset) HH:mm strings
     * while consistently applying user-configured manual minute offsets across UI, alarms, widgets,
     * and background notifications.
     */
    fun assembleDayTimesFromRaw(
        year: Int,
        month: Int,
        day: Int,
        timeZone: Double,
        fajrRaw: String,
        sunriseRaw: String,
        dhuhrRaw: String,
        asrRaw: String,
        maghribRaw: String,
        ishaRaw: String,
        midnightRaw: String,
        hijriFormatted: String,
        isOnline: Boolean,
        fajrOffset: Int = 0,
        sunriseOffset: Int = 0,
        dhuhrOffset: Int = 0,
        asrOffset: Int = 0,
        maghribOffset: Int = 0,
        ishaOffset: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): DayPrayerTimes {
        val cityTz = PrayerCalculator.getTimeZoneForOffset(timeZone)

        val (fajrH, fajrM) = PrayerCalculator.applyMinuteOffset(fajrRaw, fajrOffset)
        val (sunriseH, sunriseM) = PrayerCalculator.applyMinuteOffset(sunriseRaw, sunriseOffset)
        val (dhuhrH, dhuhrM) = PrayerCalculator.applyMinuteOffset(dhuhrRaw, dhuhrOffset)
        val (asrH, asrM) = PrayerCalculator.applyMinuteOffset(asrRaw, asrOffset)
        val (maghribH, maghribM) = PrayerCalculator.applyMinuteOffset(maghribRaw, maghribOffset)
        val (ishaH, ishaM) = PrayerCalculator.applyMinuteOffset(ishaRaw, ishaOffset)
        val (midH, midM) = PrayerCalculator.parseTimeToHourMinute(midnightRaw)

        val fajr12 = PrayerCalculator.format12FromHourMinute(fajrH, fajrM)
        val sunrise12 = PrayerCalculator.format12FromHourMinute(sunriseH, sunriseM)
        val dhuhr12 = PrayerCalculator.format12FromHourMinute(dhuhrH, dhuhrM)
        val asr12 = PrayerCalculator.format12FromHourMinute(asrH, asrM)
        val maghrib12 = PrayerCalculator.format12FromHourMinute(maghribH, maghribM)
        val isha12 = PrayerCalculator.format12FromHourMinute(ishaH, ishaM)
        val midnight12 = PrayerCalculator.format12FromHourMinute(midH, midM)

        fun toTimestamp(h: Int, m: Int): Long {
            val c = Calendar.getInstance(cityTz)
            c.set(year, month - 1, day, h, m, 0)
            c.set(Calendar.MILLISECOND, 0)
            return c.timeInMillis
        }

        val rawItems = listOf(
            PrayerItem(PrayerType.FAJR, fajr12, fajrH, fajrM, toTimestamp(fajrH, fajrM)),
            PrayerItem(PrayerType.SUNRISE, sunrise12, sunriseH, sunriseM, toTimestamp(sunriseH, sunriseM)),
            PrayerItem(PrayerType.DHUHR, dhuhr12, dhuhrH, dhuhrM, toTimestamp(dhuhrH, dhuhrM)),
            PrayerItem(PrayerType.ASR, asr12, asrH, asrM, toTimestamp(asrH, asrM)),
            PrayerItem(PrayerType.MAGHRIB, maghrib12, maghribH, maghribM, toTimestamp(maghribH, maghribM)),
            PrayerItem(PrayerType.ISHA, isha12, ishaH, ishaM, toTimestamp(ishaH, ishaM))
        )

        var nextItem: PrayerItem? = null
        var prevItem: PrayerItem? = null

        for (i in rawItems.indices) {
            if (nowMillis < rawItems[i].timestampMillis) {
                nextItem = rawItems[i]
                prevItem = if (i > 0) rawItems[i - 1] else rawItems.last()
                break
            }
        }

        if (nextItem == null) {
            val tomorrowCal = Calendar.getInstance(cityTz)
            tomorrowCal.set(year, month - 1, day, fajrH, fajrM, 0)
            tomorrowCal.set(Calendar.MILLISECOND, 0)
            tomorrowCal.add(Calendar.DAY_OF_YEAR, 1)
            nextItem = rawItems.first().copy(timestampMillis = tomorrowCal.timeInMillis)
            prevItem = rawItems.last()
        }

        val markedItems = rawItems.map { item ->
            item.copy(
                isCurrent = item.type == prevItem?.type,
                isNext = item.type == nextItem.type
            )
        }

        val diffMillis = (nextItem.timestampMillis - nowMillis).coerceAtLeast(0L)
        val remainingSecs = diffMillis / 1000
        val remH = remainingSecs / 3600
        val remM = (remainingSecs % 3600) / 60
        val remS = remainingSecs % 60
        val countdown = String.format(Locale.US, "%02d:%02d:%02d", remH, remM, remS)

        val totalInterval = (nextItem.timestampMillis - (prevItem?.timestampMillis ?: (nextItem.timestampMillis - 1000L))).toFloat()
        val elapsed = (nowMillis - (prevItem?.timestampMillis ?: nowMillis)).toFloat().coerceAtLeast(0f)
        val progress = if (totalInterval > 0f) (elapsed / totalInterval).coerceIn(0f, 1f) else 0f

        val sunriseTime = rawItems.find { it.type == PrayerType.SUNRISE }?.timestampMillis ?: 0L
        val dhuhrTime = rawItems.find { it.type == PrayerType.DHUHR }?.timestampMillis ?: 0L
        val maghribTime = rawItems.find { it.type == PrayerType.MAGHRIB }?.timestampMillis ?: 0L
        val kerahat45Min = 45 * 60 * 1000L

        var isKerahat = false
        var kerahatMsg: String? = null
        if (nowMillis in sunriseTime..(sunriseTime + kerahat45Min)) {
            isKerahat = true
            kerahatMsg = "وقت كراهة (شروق الشمس)"
        } else if (nowMillis in (dhuhrTime - kerahat45Min)..dhuhrTime) {
            isKerahat = true
            kerahatMsg = "وقت كراهة (استواء الشمس قبل الظهر)"
        } else if (nowMillis in (maghribTime - kerahat45Min)..maghribTime) {
            isKerahat = true
            kerahatMsg = "وقت كراهة (احمرار وغروب الشمس)"
        }

        val dateFormatted = String.format(Locale.US, "%02d.%02d.%04d", day, month, year)
        val resolvedHijri = if (hijriFormatted.isNotBlank()) {
            hijriFormatted
        } else {
            PrayerCalculator.getHijriDate(year, month, day)
        }

        return DayPrayerTimes(
            dateFormatted = dateFormatted,
            hijriFormatted = resolvedHijri,
            fajr = fajr12,
            sunrise = sunrise12,
            dhuhr = dhuhr12,
            asr = asr12,
            maghrib = maghrib12,
            isha = isha12,
            midnight = midnight12,
            items = markedItems,
            nextPrayer = nextItem,
            previousPrayer = prevItem,
            countdownFormatted = countdown,
            progress = progress,
            isKerahat = isKerahat,
            kerahatMessage = kerahatMsg,
            isOnlineVerified = isOnline
        )
    }

    /**
     * Resolves prayer times for a saved city/date using cached v2 AlAdhan online timings first
     * (with live manual offsets applied) and falling back cleanly to the offline astronomical engine.
     */
    fun resolveDayPrayerTimes(
        prefs: PreferencesManager,
        city: City,
        year: Int,
        month: Int,
        day: Int,
        method: CalculationMethod,
        juristic: JuristicMethod,
        nowMillis: Long = System.currentTimeMillis()
    ): DayPrayerTimes {
        val resolvedTz = PrayerCalculator.resolveCityTimeZoneOffset(city, nowMillis)
        val fajrOffset = prefs.getPrayerOffset("fajr")
        val sunriseOffset = prefs.getPrayerOffset("sunrise")
        val dhuhrOffset = prefs.getPrayerOffset("dhuhr")
        val asrOffset = prefs.getPrayerOffset("asr")
        val maghribOffset = prefs.getPrayerOffset("maghrib")
        val ishaOffset = prefs.getPrayerOffset("isha")

        val cacheKey = buildCacheKey(city.id, year, month, day, method, juristic)
        val cachedJson = prefs.getCachedDayTimings(cacheKey)
        if (!cachedJson.isNullOrBlank()) {
            try {
                val obj = JSONObject(cachedJson)
                return assembleDayTimesFromRaw(
                    year = year,
                    month = month,
                    day = day,
                    timeZone = resolvedTz,
                    fajrRaw = obj.getString("fajr"),
                    sunriseRaw = obj.getString("sunrise"),
                    dhuhrRaw = obj.getString("dhuhr"),
                    asrRaw = obj.getString("asr"),
                    maghribRaw = obj.getString("maghrib"),
                    ishaRaw = obj.getString("isha"),
                    midnightRaw = obj.optString("midnight", "23:45"),
                    hijriFormatted = obj.optString("hijri", ""),
                    isOnline = true,
                    fajrOffset = fajrOffset,
                    sunriseOffset = sunriseOffset,
                    dhuhrOffset = dhuhrOffset,
                    asrOffset = asrOffset,
                    maghribOffset = maghribOffset,
                    ishaOffset = ishaOffset,
                    nowMillis = nowMillis
                )
            } catch (_: Exception) {
                // Fall back to offline astronomical calculation if cached JSON is malformed
            }
        }

        return PrayerCalculator.calculateTimes(
            year = year,
            month = month,
            day = day,
            lat = city.latitude,
            lng = city.longitude,
            timeZone = resolvedTz,
            method = method,
            juristic = juristic,
            fajrOffset = fajrOffset,
            sunriseOffset = sunriseOffset,
            dhuhrOffset = dhuhrOffset,
            asrOffset = asrOffset,
            maghribOffset = maghribOffset,
            ishaOffset = ishaOffset,
            nowMillis = nowMillis
        )
    }

    /**
     * Fetches exact official prayer times for a specific explicit city date from AlAdhan API.
     * Returns both the offset-applied DayPrayerTimes and raw un-offset cache JSON so manual offset
     * changes never corrupt cached official times.
     */
    suspend fun fetchOnlineDayPrayerResult(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZone: Double,
        methodId: Int,
        juristicFactor: Double,
        fajrOffset: Int = 0,
        sunriseOffset: Int = 0,
        dhuhrOffset: Int = 0,
        asrOffset: Int = 0,
        maghribOffset: Int = 0,
        ishaOffset: Int = 0,
        nowMillis: Long = System.currentTimeMillis()
    ): OnlinePrayerFetchResult? = withContext(Dispatchers.IO) {
        val school = if (juristicFactor >= 2.0) 1 else 0 // 0 = Shafi/Standard, 1 = Hanafi
        val dateSegment = String.format(Locale.US, "%02d-%02d-%04d", day, month, year)
        val url = "https://api.aladhan.com/v1/timings/$dateSegment?latitude=$latitude&longitude=$longitude&method=$methodId&school=$school"

        try {
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "SalatiPrayerTimesApp/1.0")
                .header("Cache-Control", "no-cache, no-store, must-revalidate")
                .header("Pragma", "no-cache")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.w(TAG, "API request failed with HTTP code: ${response.code}")
                    return@withContext null
                }
                val body = response.body?.string() ?: return@withContext null
                val root = JSONObject(body)
                val data = root.optJSONObject("data") ?: return@withContext null
                val timings = data.optJSONObject("timings") ?: return@withContext null
                val dateObj = data.optJSONObject("date")
                val hijriObj = dateObj?.optJSONObject("hijri")

                fun cleanTime(raw: String): String = raw.substringBefore(" ").trim()

                val fajrRaw = cleanTime(timings.optString("Fajr", "05:00"))
                val sunriseRaw = cleanTime(timings.optString("Sunrise", "06:20"))
                val dhuhrRaw = cleanTime(timings.optString("Dhuhr", "12:15"))
                val asrRaw = cleanTime(timings.optString("Asr", "15:30"))
                val maghribRaw = cleanTime(timings.optString("Maghrib", "18:00"))
                val ishaRaw = cleanTime(timings.optString("Isha", "19:30"))
                val midnightRaw = cleanTime(timings.optString("Midnight", "23:45"))

                val hijriDay = hijriObj?.optString("day", "$day") ?: "$day"
                val hijriMonthAr = hijriObj?.optJSONObject("month")?.optString("ar")
                    ?: hijriObj?.optJSONObject("month")?.optString("en") ?: ""
                val hijriYear = hijriObj?.optString("year", "1448") ?: "1448"
                val hijriFormatted = if (hijriMonthAr.isNotBlank()) {
                    "$hijriDay $hijriMonthAr $hijriYear هـ"
                } else {
                    PrayerCalculator.getHijriDate(year, month, day)
                }

                val rawCacheJson = buildRawCacheJson(
                    fajrRaw = fajrRaw,
                    sunriseRaw = sunriseRaw,
                    dhuhrRaw = dhuhrRaw,
                    asrRaw = asrRaw,
                    maghribRaw = maghribRaw,
                    ishaRaw = ishaRaw,
                    midnightRaw = midnightRaw,
                    hijriFormatted = hijriFormatted
                )

                val dayTimes = assembleDayTimesFromRaw(
                    year = year,
                    month = month,
                    day = day,
                    timeZone = timeZone,
                    fajrRaw = fajrRaw,
                    sunriseRaw = sunriseRaw,
                    dhuhrRaw = dhuhrRaw,
                    asrRaw = asrRaw,
                    maghribRaw = maghribRaw,
                    ishaRaw = ishaRaw,
                    midnightRaw = midnightRaw,
                    hijriFormatted = hijriFormatted,
                    isOnline = true,
                    fajrOffset = fajrOffset,
                    sunriseOffset = sunriseOffset,
                    dhuhrOffset = dhuhrOffset,
                    asrOffset = asrOffset,
                    maghribOffset = maghribOffset,
                    ishaOffset = ishaOffset,
                    nowMillis = nowMillis
                )

                return@withContext OnlinePrayerFetchResult(
                    dayTimes = dayTimes,
                    rawCacheJson = rawCacheJson
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching online prayer times", e)
            return@withContext null
        }
    }

    suspend fun fetchOnlineDayPrayerTimes(
        year: Int,
        month: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZone: Double,
        methodId: Int,
        juristicFactor: Double,
        fajrOffset: Int = 0,
        sunriseOffset: Int = 0,
        dhuhrOffset: Int = 0,
        asrOffset: Int = 0,
        maghribOffset: Int = 0,
        ishaOffset: Int = 0
    ): DayPrayerTimes? = fetchOnlineDayPrayerResult(
        year = year,
        month = month,
        day = day,
        latitude = latitude,
        longitude = longitude,
        timeZone = timeZone,
        methodId = methodId,
        juristicFactor = juristicFactor,
        fajrOffset = fajrOffset,
        sunriseOffset = sunriseOffset,
        dhuhrOffset = dhuhrOffset,
        asrOffset = asrOffset,
        maghribOffset = maghribOffset,
        ishaOffset = ishaOffset
    )?.dayTimes
}
