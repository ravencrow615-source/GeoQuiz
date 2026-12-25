package com.example.quiz.ui

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quiz.R
import kotlinx.coroutines.delay

private val SeaBg = Color(0xFFE8F4F8)
private val AccentGold = Color(0xFFF29F05)

@Composable
fun CountryMapScreen(
    countryName: String = "Польша",
    countryMapRes: Int = R.drawable.poland_map,
    onFinished: () -> Unit
) {
    var showCountryMap by remember { mutableStateOf(false) }
    var showLabel by remember { mutableStateOf(false) }

    val europeZoom = remember { Animatable(1f) }
    val countryZoom = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Фаза 1: карта Европы увеличивается в 4 раза
        delay(200)
        europeZoom.animateTo(4f, tween(1200))

        // Фаза 2: плавный переход на карту страны
        showCountryMap = true

        // Фаза 3: карта страны увеличивается в 4 раза
        delay(200)
        countryZoom.animateTo(4f, tween(1200))

        // Фаза 4: подпись
        showLabel = true
        delay(1500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SeaBg),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(
            targetState = showCountryMap,
            animationSpec = tween(durationMillis = 900),
            label = "mapCrossfade"
        ) { isCountry ->
            if (!isCountry) {
                Image(
                    painter = painterResource(id = R.drawable.europe_map),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = europeZoom.value
                            scaleY = europeZoom.value
                        }
                )
            } else {
                Image(
                    painter = painterResource(id = countryMapRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .graphicsLayer {
                            scaleX = countryZoom.value
                            scaleY = countryZoom.value
                        }
                )
            }
        }

        if (showLabel) {
            Text(
                countryName,
                color = AccentGold,
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 64.dp)
            )
        }
    }
}
