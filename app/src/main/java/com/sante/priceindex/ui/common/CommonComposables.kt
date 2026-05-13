package com.sante.priceindex.ui.common

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sante.priceindex.data.model.TrendPoint

@Composable
fun GradientScaffold(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFCF8E8), Color(0xFFE9F4DF), Color(0xFFCFE7D3))
                )
            )
    ) {
        content()
    }
}

@Composable
fun PremiumCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector = Icons.Default.Info
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = 2.dp,
        shadowElevation = 1.dp,
        color = Color.White
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = Color(0xFF1F6B4A))
                Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
            }
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFF5F675F))
        }
    }
}

@Composable
fun LoadingState(message: String = "Loading today's mandi prices...") {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CircularProgressIndicator(color = Color(0xFF1F6B4A))
            Text(message)
        }
    }
}

@Composable
fun EmptyState(title: String, body: String) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF5F675F))
    }
}

@Composable
fun ErrorBanner(message: String?) {
    AnimatedVisibility(visible = !message.isNullOrBlank()) {
        Text(
            text = message.orEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFFFE1DF), RoundedCornerShape(8.dp))
                .padding(12.dp),
            color = Color(0xFF8A1C12)
        )
    }
}

@Composable
fun TrendChart(points: List<TrendPoint>, modifier: Modifier = Modifier) {
    val lineColor = Color(0xFF1F6B4A)
    val guideColor = Color(0xFFBDB7A8)
    Column(modifier) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(170.dp)
                .padding(vertical = 8.dp)
        ) {
            if (points.size < 2) return@Canvas
            val max = points.maxOf { it.value }
            val min = points.minOf { it.value }
            val range = (max - min).coerceAtLeast(1.0)
            val step = size.width / (points.size - 1)
            repeat(3) { index ->
                val y = size.height * index / 2f
                drawLine(guideColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.2f)
            }
            val offsets = points.mapIndexed { index, point ->
                Offset(
                    x = index * step,
                    y = size.height - ((point.value - min) / range * size.height).toFloat()
                )
            }
            for (index in 0 until offsets.lastIndex) {
                drawLine(lineColor, offsets[index], offsets[index + 1], strokeWidth = 6f)
            }
            offsets.forEach { point ->
                drawCircle(Color.White, radius = 10f, center = point)
                drawCircle(lineColor, radius = 6f, center = point)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            points.forEach { Text(it.label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF5F675F)) }
        }
    }
}