package com.rostovcoolov.miuweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Gold, background = Night, surface = Panel, onSurface = White
    )) {
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(Color(0xFF102B48), Night, Color(0xFF030A13)))
            )
        ) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("ПОГОДА", color = Gold, fontSize = 11.sp, letterSpacing = 3.sp,
                            fontWeight = FontWeight.Bold)
                        Text("Ваш день под контролем", color = Muted, fontSize = 13.sp)
                    }
                    Surface(shape = CircleShape, color = Panel, modifier = Modifier.size(42.dp)
                        .border(1.dp, Gold.copy(alpha = .65f), CircleShape)) {
                        Icon(Icons.Default.LocationOn, null, tint = Gold,
                            modifier = Modifier.padding(10.dp))
                    }
                }

                GoldFrameCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Тель-Авив · Израиль", color = GoldLight, fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold)
                        Text("Среда, 30 декабря", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(14.dp))
                        Icon(Icons.Default.WbSunny, null, tint = GoldLight,
                            modifier = Modifier.size(76.dp))
                        Text("24°", color = White, fontSize = 72.sp, fontWeight = FontWeight.Light)
                        Text("Ясно", color = GoldLight, fontSize = 19.sp)
                        Text("Ощущается как 25°", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(18.dp))
                        HorizontalDivider(color = Gold.copy(alpha = .35f))
                        Spacer(Modifier.height(14.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Metric(Icons.Default.WaterDrop, "Влажность", "58%")
                            Metric(Icons.Default.Air, "Ветер", "12 км/ч")
                            Metric(Icons.Default.Visibility, "Видимость", "10 км")
                        }
                    }
                }

                SectionTitle("ПОЧАСОВОЙ ПРОГНОЗ", "Следующие часы")
                GoldFrameCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().padding(vertical = 17.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly) {
                        Hour("Сейчас", Icons.Default.WbSunny, "24°")
                        Hour("12:00", Icons.Default.WbSunny, "25°")
                        Hour("15:00", Icons.Default.Cloud, "23°")
                        Hour("18:00", Icons.Default.WbTwilight, "20°")
                    }
                }

                SectionTitle("ПРОГНОЗ НА НЕДЕЛЮ", "7 дней")
                GoldFrameCard(Modifier.fillMaxWidth()) {
                    val days = listOf(
                        Triple("Чт, 31 дек.", "Солнечно", "25° / 17°"),
                        Triple("Пт, 1 янв.", "Переменная облачность", "23° / 16°"),
                        Triple("Сб, 2 янв.", "Небольшой дождь", "21° / 15°"),
                        Triple("Вс, 3 янв.", "Облачно", "20° / 14°"),
                        Triple("Пн, 4 янв.", "Солнечно", "22° / 15°")
                    )
                    Column(Modifier.padding(horizontal = 16.dp)) {
                        days.forEachIndexed { index, day ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(day.first, color = White, modifier = Modifier.weight(1.2f),
                                    fontSize = 13.sp)
                                Text(day.second, color = Muted, modifier = Modifier.weight(1.5f),
                                    fontSize = 12.sp, textAlign = TextAlign.Center)
                                Text(day.third, color = GoldLight, modifier = Modifier.weight(1f),
                                    fontSize = 13.sp, textAlign = TextAlign.End)
                            }
                            if (index != days.lastIndex) HorizontalDivider(color = Gold.copy(alpha = .15f))
                        }
                    }
                }

                Text("Данные для демонстрации дизайна · Погода Gold",
                    color = Muted, fontSize = 11.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp))
            }
        }
    }
}

@Composable
private fun GoldFrameCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.shadow(12.dp, RoundedCornerShape(26.dp))
        .background(Brush.verticalGradient(listOf(Color(0xFF17334F), Panel)),
            RoundedCornerShape(26.dp))
        .border(1.4.dp, Brush.linearGradient(listOf(GoldLight, Gold, Color(0xFF8E6B35))),
            RoundedCornerShape(26.dp))) { content() }
}

@Composable
private fun SectionTitle(kicker: String, title: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(kicker, color = Gold, fontSize = 10.sp, letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold)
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
private fun Hour(time: String, icon: androidx.compose.ui.graphics.vector.ImageVector, temp: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(time, color = Muted, fontSize = 11.sp)
        Spacer(Modifier.height(12.dp))
        Icon(icon, null, tint = GoldLight, modifier = Modifier.size(25.dp))
        Spacer(Modifier.height(10.dp))
        Text(temp, color = White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
