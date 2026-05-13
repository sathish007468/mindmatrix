package com.sante.priceindex.ui.dashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.asCurrency
import com.sante.priceindex.ui.common.EmptyState
import com.sante.priceindex.ui.common.ErrorBanner
import com.sante.priceindex.ui.common.GradientScaffold
import com.sante.priceindex.ui.common.LoadingState
import com.sante.priceindex.ui.common.PremiumCard
import com.sante.priceindex.ui.common.produceImageRes
import com.sante.priceindex.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    padding: PaddingValues,
    onProfileClick: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    GradientScaffold {
        if (state.isLoading && state.prices.isEmpty()) {
            LoadingState()
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding() + 16.dp,
                    bottom = padding.calculateBottomPadding() + 18.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    HeaderCard(
                        itemCount = state.prices.size,
                        sourceLabel = state.sourceLabel,
                        onRefresh = viewModel::refresh,
                        onProfileClick = onProfileClick
                    )
                    ErrorBanner(state.error)
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        PremiumCard(
                            modifier = Modifier.weight(1f),
                            title = "Rising",
                            value = state.prices.count { it.changePercent > 0 }.toString(),
                            subtitle = "raise board early",
                            icon = Icons.Default.TrendingUp
                        )
                        PremiumCard(
                            modifier = Modifier.weight(1f),
                            title = "Falling",
                            value = state.prices.count { it.changePercent < 0 }.toString(),
                            subtitle = "sell before loss",
                            icon = Icons.Default.TrendingDown
                        )
                    }
                }
                item {
                    Text("Today's Mandi Prices", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                }
                if (state.prices.isEmpty()) {
                    item { EmptyState("No prices yet", "Tap refresh to fetch Firebase prices or load mock prices.") }
                } else {
                    items(state.prices, key = { it.id }) { price ->
                        PriceWatchRow(price)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderCard(
    itemCount: Int,
    sourceLabel: String,
    onRefresh: () -> Unit,
    onProfileClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F6B4A))
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sante-Price Index", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Black)
                    Text("Fair selling price helper for weekly market vendors", color = Color.White.copy(alpha = 0.82f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = null)
                        Text("Refresh")
                    }
                    IconButton(onClick = onProfileClick) {
                        Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text("$itemCount items") })
                AssistChip(onClick = {}, label = { Text(sourceLabel) })
            }
        }
    }
}

@Composable
private fun PriceWatchRow(price: MarketPrice) {
    val movementColor = when {
        price.changePercent > 0 -> Color(0xFF146C43)
        price.changePercent < 0 -> Color(0xFFB3261E)
        else -> Color(0xFF5F675F)
    }
    val movementIcon = when {
        price.changePercent > 0 -> Icons.Default.TrendingUp
        price.changePercent < 0 -> Icons.Default.TrendingDown
        else -> Icons.Default.TrendingFlat
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE7EFE5), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Image(
                        painter = painterResource(produceImageRes(price)),
                        contentDescription = price.name,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Column {
                    Text(price.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${price.category.name} | ${price.demand.name} demand", color = Color(0xFF5F675F))
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${price.wholesalePrice.asCurrency()}/${price.unit}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(movementIcon, contentDescription = null, tint = movementColor)
                    Text("${if (price.changePercent > 0) "+" else ""}${price.changePercent}%", color = movementColor, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}