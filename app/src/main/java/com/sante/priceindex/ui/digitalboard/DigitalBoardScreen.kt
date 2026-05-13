package com.sante.priceindex.ui.digitalboard

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.ui.common.GradientScaffold
import com.sante.priceindex.ui.common.produceImageRes
import com.sante.priceindex.tts.PriceSpeaker
import com.sante.priceindex.viewmodel.DashboardViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DigitalBoardScreen(viewModel: DashboardViewModel, padding: PaddingValues) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val speaker = remember(context) { PriceSpeaker(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var isSpeaking by remember { mutableStateOf(false) }

    LaunchedEffect(speaker) {
        speaker.setLanguage("en-IN")
    }

    DisposableEffect(speaker) {
        onDispose { speaker.shutdown() }
    }

    GradientScaffold {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                BoardHeader(
                    padding = padding,
                    isSpeaking = isSpeaking,
                    onRefresh = viewModel::refresh,
                    onSpeak = {
                        val prices = state.prices
                        scope.launch {
                            when {
                                prices.isEmpty() -> snackbarHostState.showSnackbar("No prices to speak. Refresh prices first.")
                                else -> {
                                    val languageReady = speaker.isReady() || speaker.setLanguage("en-IN")
                                    when {
                                        speaker.hasFailed() -> snackbarHostState.showSnackbar("Text-to-Speech engine is not available on this device.")
                                        !languageReady -> snackbarHostState.showSnackbar("Text-to-Speech is still getting ready. Try again in a moment.")
                                        else -> {
                                            val speech = prices.toSpokenPriceText()
                                            isSpeaking = true
                                            val started = speaker.speak(speech)
                                            if (!started) {
                                                snackbarHostState.showSnackbar("Could not start speaking prices.")
                                            } else {
                                                snackbarHostState.showSnackbar("Speaking displayed prices")
                                                delay((speech.length * 55L).coerceIn(1_600L, 9_000L))
                                            }
                                            isSpeaking = false
                                        }
                                    }
                                }
                            }
                        }
                    }
                )

                LazyColumn(
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 14.dp, bottom = padding.calculateBottomPadding() + 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        DateCard()
                    }
                    if (state.prices.isEmpty()) {
                        item {
                            Text(
                                "NO PRICES LOADED",
                                modifier = Modifier.fillMaxWidth().padding(top = 80.dp),
                                color = Color(0xFF005C3F),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        items(state.prices, key = { it.id }) { price ->
                            SlatePriceRow(price)
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = padding.calculateBottomPadding() + 12.dp)
            )
        }
    }
}

@Composable
private fun BoardHeader(
    padding: PaddingValues,
    isSpeaking: Boolean,
    onRefresh: () -> Unit,
    onSpeak: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color(0xFF007A52), Color(0xFF003B2B))))
            .padding(start = 16.dp, end = 16.dp, top = padding.calculateTopPadding() + 18.dp, bottom = 22.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Digital Board", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text("Customer price display", color = Color.White.copy(alpha = 0.78f))
                }
                Button(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF005C3F))
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Text("Refresh")
                }
            }
            SpeakPricesButton(isSpeaking = isSpeaking, onClick = onSpeak)
        }
    }
}

@Composable
private fun SpeakPricesButton(isSpeaking: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        targetValue = if (isSpeaking) 1.03f else 1f,
        animationSpec = tween(durationMillis = 260),
        label = "speak-button-scale"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSpeaking) Color(0xFFFFD600) else Color(0xFFE8F4DD),
        animationSpec = tween(durationMillis = 260),
        label = "speak-button-color"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSpeaking) Color(0xFF003B2B) else Color(0xFF005C3F),
        animationSpec = tween(durationMillis = 260),
        label = "speak-button-content-color"
    )

    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().scale(scale),
        enabled = !isSpeaking,
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor,
            disabledContentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 6.dp)
    ) {
        if (isSpeaking) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = contentColor)
        } else {
            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
        }
        Text(
            text = if (isSpeaking) "Speaking..." else "Speak Prices",
            modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 4.dp),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DateCard() {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 54.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(todayLabel(), color = Color(0xFF005C3F), fontWeight = FontWeight.Bold)
            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF005C3F), modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun SlatePriceRow(price: MarketPrice) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF006B49), Color(0xFF003F2D))), RoundedCornerShape(8.dp))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Image(
                    painter = painterResource(produceImageRes(price)),
                    contentDescription = price.name,
                    modifier = Modifier.size(62.dp)
                )
                Text(price.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("?", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 4.dp, bottom = 4.dp))
                Text(price.wholesalePrice.toInt().toString(), color = Color.White, fontSize = 44.sp, fontWeight = FontWeight.Black)
                Text("/${price.unit}", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 3.dp, bottom = 8.dp))
            }
        }
    }
}

private fun List<MarketPrice>.toSpokenPriceText(): String = joinToString(separator = " ") { price ->
    "${price.name} price is ${price.wholesalePrice.toInt()} rupees per ${price.unit.toSpokenUnit()}."
}

private fun String.toSpokenUnit(): String = when (lowercase(Locale.ENGLISH)) {
    "kg", "kgs", "kilogram", "kilograms" -> "kilogram"
    "dozen" -> "dozen"
    "bundle", "bundles" -> "bundle"
    else -> this
}

private fun todayLabel(): String = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())