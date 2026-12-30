package com.rostovcoolov.miuweather

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class Place(val name: String, val country: String, val latitude: Double, val longitude: Double)
data class CurrentWeather(
    val temperature: Double, val feelsLike: Double, val humidity: Int,
    val wind: Double, val code: Int, val isDay: Boolean
)
data class HourForecast(val time: String, val temperature: Double, val rainChance: Int, val code: Int)
data class DayForecast(val date: String, val high: Double, val low: Double, val code: Int, val uv: Double)
data class AirQuality(val aqi: Int?, val pm25: Double?)

data class WeatherBundle(
    val place: Place, val current: CurrentWeather,
    val hours: List<HourForecast>, val days: List<DayForecast>,
    val air: AirQuality?
)

object WeatherApi {
    private suspend fun getJson(address: String): JSONObject = withContext(Dispatchers.IO) {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 12000
            connection.readTimeout = 12000
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")
            val text = connection.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text)
        } finally {
            connection.disconnect()
        }
    }

    suspend fun searchPlace(query: String): List<Place> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val json = getJson("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=8&language=ru&format=json")
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).mapNotNull { i ->
            val item = results.optJSONObject(i) ?: return@mapNotNull null
            Place(
                item.optString("name"),
                item.optString("country"),
                item.optDouble("latitude"),
                item.optDouble("longitude")
            )
        }
    }

    suspend fun load(place: Place): WeatherBundle {
        val lat = place.latitude
        val lon = place.longitude
        val forecastUrl = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,precipitation_probability,weather_code" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,uv_index_max,sunrise,sunset" +
            "&forecast_days=7&timezone=auto"
        val json = getJson(forecastUrl)
        val currentJson = json.getJSONObject("current")
        val current = CurrentWeather(
            currentJson.optDouble("temperature_2m"),
            currentJson.optDouble("apparent_temperature"),
            currentJson.optInt("relative_humidity_2m"),
            currentJson.optDouble("wind_speed_10m"),
            currentJson.optInt("weather_code"),
            currentJson.optInt("is_day") == 1
        )
        val hourly = json.getJSONObject("hourly")
        val hourTimes = hourly.getJSONArray("time")
        val hourTemps = hourly.getJSONArray("temperature_2m")
        val rain = hourly.getJSONArray("precipitation_probability")
        val hourCodes = hourly.getJSONArray("weather_code")
        val now = currentJson.optString("time")
        var start = (0 until hourTimes.length()).firstOrNull { hourTimes.optString(it) >= now } ?: 0
        val hours = (start until minOf(start + 8, hourTimes.length())).map { i ->
            HourForecast(hourTimes.optString(i).takeLast(5), hourTemps.optDouble(i), rain.optInt(i), hourCodes.optInt(i))
        }
        val daily = json.getJSONObject("daily")
        val dates = daily.getJSONArray("time")
        val highs = daily.getJSONArray("temperature_2m_max")
        val lows = daily.getJSONArray("temperature_2m_min")
        val codes = daily.getJSONArray("weather_code")
        val uv = daily.getJSONArray("uv_index_max")
        val days = (0 until dates.length()).map { i ->
            DayForecast(dates.optString(i), highs.optDouble(i), lows.optDouble(i), codes.optInt(i), uv.optDouble(i))
        }
        val air = runCatching {
            val airJson = getJson("https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon&current=us_aqi,pm2_5&timezone=auto")
            val c = airJson.getJSONObject("current")
            AirQuality(c.optInt("us_aqi"), c.optDouble("pm2_5"))
        }.getOrNull()
        return WeatherBundle(place, current, hours, days, air)
    }

    fun description(code: Int): String = when (code) {
        0 -> "Ясно"
        1 -> "Преимущественно ясно"
        2 -> "Переменная облачность"
        3 -> "Пасмурно"
        45, 48 -> "Туман"
        51, 53, 55 -> "Морось"
        56, 57 -> "Ледяная морось"
        61, 63, 65 -> "Дождь"
        66, 67 -> "Ледяной дождь"
        71, 73, 75, 77 -> "Снег"
        80, 81, 82 -> "Ливень"
        85, 86 -> "Снегопад"
        95, 96, 99 -> "Гроза"
        else -> "Погодные условия"
    }
}
