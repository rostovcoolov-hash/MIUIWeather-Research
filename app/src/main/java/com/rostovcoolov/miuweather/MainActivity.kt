package com.rostovcoolov.miuweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Night = Color(0xFF071426)
private val Panel = Color(0xFF10243A)
private val Gold = Color(0xFFD9B56D)
private val GoldLight = Color(0xFFF4DDA5)
private val Muted = Color(0xFFAAB8C8)
private val White = Color(0xFFF7F5EF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WeatherGoldScreen() }
    }
}

@Composable
fun WeatherGoldScreen() {
    var cityQuery by remember { mutableStateOf("Петах-Тиква") }
    var weather by remember { mutableStateOf<WeatherBundle?>(null) }
    var searchResults by remember { mutableStateOf<List<Place>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var showSearch by remember { mutableStateOf(false) }
    var showOriginalRenderer by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun loadPlace(place: Place) {
        scope.launch {
            loading = true
            error = null
            showSearch = false
            cityQuery = place.name
            try { weather = WeatherApi.load(place) }
            catch (e: Exception) { error = "Не удалось загрузить погоду. Проверьте интернет и повторите попытку." }
            finally { loading = false }
        }
    }

    fun searchCity() {
        scope.launch {
            loading = true
            error = null
            try {
                searchResults = WeatherApi.searchPlace(cityQuery)
                if (searchResults.isEmpty()) error = "Город не найден"
                else if (searchResults.size == 1) loadPlace(searchResults.first())
                else showSearch = true
            } catch (e: Exception) { error = "Ошибка поиска города. Проверьте подключение." }
            finally { loading = false }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val place = WeatherApi.searchPlace(cityQuery).firstOrNull()
            if (place != null) loadPlace(place) else error = "Не удалось определить город"
        } catch (e: Exception) { error = "Нет подключения к погодному сервису" }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Gold, background = Night, surface = Panel, onSurface = White)) {
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF102B48), Night, Color(0xFF030A13))))) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("ПОГОДА GOLD", color = Gold, fontSize = 11.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                        Text("Настоящий прогноз · 7 дней", color = Muted, fontSize = 13.sp)
                    }
                    Surface(shape = CircleShape, color = Panel, modifier = Modifier.size(42.dp).border(1.dp, Gold.copy(alpha = .65f), CircleShape)) {
                        Icon(Icons.Default.Cloud, null, tint = Gold, modifier = Modifier.padding(10.dp))
                    }
                }

                GoldFrameCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(
                                value = cityQuery, onValueChange = { cityQuery = it },
                                modifier = Modifier.weight(1f),
                                label = { Text("Город") }, singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Gold, unfocusedBorderColor = Gold.copy(alpha = .45f),
                                    focusedTextColor = White, unfocusedTextColor = White,
                                    focusedLabelColor = GoldLight, unfocusedLabelColor = Muted
                                )
                            )
                            Spacer(Modifier.width(8.dp))
                            IconButton(onClick = { searchCity() }, enabled = !loading) {
                                Icon(Icons.Default.Search, "Найти город", tint = GoldLight)
                            }
                        }
                        if (showSearch) {
                            searchResults.forEach { place ->
                                TextButton(onClick = { loadPlace(place) }, modifier = Modifier.fillMaxWidth()) {
                                    Text("${place.name}, ${place.country}", color = GoldLight)
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        if (loading && weather == null) CircularProgressIndicator(color = Gold)
                        val w = weather
                        if (w != null) {
                            Text("${w.place.name} · ${w.place.country}", color = GoldLight, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                            Text(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))).replaceFirstChar { it.uppercase() }, color = Muted, fontSize = 13.sp)
                            Spacer(Modifier.height(12.dp))
                            TextButton(onClick = { showOriginalRenderer = !showOriginalRenderer }) {
                                Text(
                                    if (showOriginalRenderer) "Вернуться к текущему экрану" else "Проверить оригинальный движок MIUI",
                                    color = GoldLight
                                )
                            }
                            if (showOriginalRenderer) {
                                // The recovered renderer expects MIUI weather codes, not Open-Meteo WMO codes.
                                OriginalWeatherScene(
                                    cityId = "101010100",
                                    weatherTypeCode = "0",
                                    temperature = w.current.temperature.toInt().toString(),
                                    humidity = w.current.humidity.toString(),
                                    modifier = Modifier.fillMaxWidth().height(190.dp)
                                )
                            } else {
                                WeatherScene(
                                    weatherCode = w.current.code,
                                    isDay = w.current.isDay,
                                    modifier = Modifier.fillMaxWidth().height(190.dp)
                                )
                            }
                            Text("${w.current.temperature.toInt()}°", color = White, fontSize = 70.sp, fontWeight = FontWeight.Light)
                            Text(WeatherApi.description(w.current.code), color = GoldLight, fontSize = 19.sp)
                            Text("Ощущается как ${w.current.feelsLike.toInt()}°", color = Muted, fontSize = 13.sp)
                            Spacer(Modifier.height(18.dp))
                            HorizontalDivider(color = Gold.copy(alpha = .35f))
                            Spacer(Modifier.height(14.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                Metric(Icons.Default.WaterDrop, "Влажность", "${w.current.humidity}%")
                                Metric(Icons.Default.Air, "Ветер", "${w.current.wind.toInt()} км/ч")
                                Metric(Icons.Default.Speed, "AQI", w.air?.aqi?.toString() ?: "—")
                            }
                            w.air?.let {
                                Spacer(Modifier.height(8.dp))
                                Text("PM2.5: ${it.pm25?.let { v -> String.format(Locale.US, "%.1f", v) } ?: "—"} мкг/м³", color = Muted, fontSize = 12.sp)
                            }
                        }
                        if (error != null) Text(error!!, color = Color(0xFFFFB4A9), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 10.dp))
                        TextButton(onClick = { weather?.place?.let { loadPlace(it) } ?: searchCity() }, enabled = !loading) {
                            Icon(Icons.Default.Refresh, null, tint = Gold)
                            Spacer(Modifier.width(6.dp))
                            Text("Обновить прогноз", color = GoldLight)
                        }
                    }
                }

                val w = weather
                if (w != null) {
                    SectionTitle("ПОЧАСОВОЙ ПРОГНОЗ", "Ближайшие часы")
                    GoldFrameCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.SpaceEvenly) {
                            w.hours.forEach { hour ->
                                Hour(hour.time, hour.temperature, hour.rainChance, hour.code)
                            }
                        }
                    }
                    SectionTitle("ПРОГНОЗ НА 7 ДНЕЙ", "На неделю")
                    GoldFrameCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(horizontal = 16.dp)) {
                            w.days.forEachIndexed { index, day ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(runCatching { LocalDate.parse(day.date).format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale("ru"))) }.getOrDefault(day.date),
                                        color = White, modifier = Modifier.weight(1.1f), fontSize = 13.sp)
                                    Text(WeatherApi.description(day.code), color = Muted, modifier = Modifier.weight(1.35f), fontSize = 11.sp, textAlign = TextAlign.Center)
                                    Text("${day.high.toInt()}° / ${day.low.toInt()}°", color = GoldLight, modifier = Modifier.weight(.9f), fontSize = 13.sp, textAlign = TextAlign.End)
                                }
                                if (index != w.days.lastIndex) HorizontalDivider(color = Gold.copy(alpha = .15f))
                            }
                        }
                    }
                    GoldFrameCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Metric(Icons.Default.WbSunny, "УФ индекс", w.days.firstOrNull()?.uv?.let { String.format(Locale.US, "%.1f", it) } ?: "—")
                            Metric(Icons.Default.Cloud, "Осадки", "${w.hours.firstOrNull()?.rainChance ?: 0}%")
                            Metric(Icons.Default.Thermostat, "Ощущается", "${w.current.feelsLike.toInt()}°")
                        }
                    }
                }
                Text("Погодные данные: Open-Meteo · open-meteo.com", color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
        }
    }
}

@Composable
private fun GoldFrameCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.shadow(12.dp, RoundedCornerShape(26.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFF17334F), Panel)), RoundedCornerShape(26.dp))
        .border(1.4.dp, Brush.linearGradient(listOf(GoldLight, Gold, Color(0xFF8E6B35))), RoundedCornerShape(26.dp))) { content() }
}

@Composable
private fun SectionTitle(kicker: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(kicker, color = Gold, fontSize = 10.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
        Text(title, color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun Metric(icon: androidx.compose.ui.graphics.vector.ImageVector, name: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, tint = Gold, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(6.dp))
        Text(value, color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Text(name, color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun Hour(time: String, temp: Double, rain: Int, code: Int) {
    Column(Modifier.padding(horizontal = 10.dp, vertical = 17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(time, color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        Icon(if (code == 0 || code == 1) Icons.Default.WbSunny else Icons.Default.Cloud, null, tint = GoldLight, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(10.dp))
        Text("${temp.toInt()}°", color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text("$rain%", color = Muted, fontSize = 10.sp)
    }
}
