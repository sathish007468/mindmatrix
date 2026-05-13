package com.sante.priceindex.ui.trend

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.sante.priceindex.ui.common.GradientScaffold
import com.sante.priceindex.ui.common.TrendChart
import com.sante.priceindex.ui.common.produceImageRes
import com.sante.priceindex.viewmodel.TrendViewModel

@Composable
fun TrendScreen(viewModel: TrendViewModel, padding: PaddingValues) {
    val state by viewModel.uiState.collectAsState()
    val selectedTrend = viewModel.trendPoints()
    val selected = state.prices.firstOrNull { it.name == state.selectedProduct }

    GradientScaffold {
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
                Text("Simple Trends", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("Simulated rise/fall view for explaining price movement.", color = Color(0xFF5F675F))
            }
            if (state.prices.isEmpty()) {
                item { EmptyState("No trend data", "Open Price Watch and refresh prices once.") }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(state.prices, key = { it.id }) { price ->
                            AssistChip(
                                onClick = { viewModel.selectProduct(price.name) },
                                label = { Text(price.name) },
                                leadingIcon = {
                                    Image(
                                        painter = painterResource(produceImageRes(price)),
                                        contentDescription = price.name,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            )
                        }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                selected?.let {
                                    Image(
                                        painter = painterResource(produceImageRes(it)),
                                        contentDescription = it.name,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                                Text("${state.selectedProduct} weekly movement", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            }
                            TrendChart(points = selectedTrend, modifier = Modifier.fillMaxWidth())
                            Text(
                                selected?.let { simpleAdvice(it) } ?: "Use this chart to decide whether to buy more stock or sell quickly.",
                                color = Color(0xFF5F675F)
                            )
                        }
                    }
                }
                items(state.prices, key = { it.id }) { price ->
                    TrendRow(price = price, selected = price.name == state.selectedProduct) {
                        viewModel.selectProduct(price.name)
                    }
                }
            }
        }
    }
}

@Composable
private fun TrendRow(price: MarketPrice, selected: Boolean, onSelect: () -> Unit) {
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) Color(0xFFFFF4BF) else Color.White)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFE7EFE5), RoundedCornerShape(8.dp))
                        .padding(6.dp)
                ) {
                    Image(
                        painter = painterResource(produceImageRes(price)),
                        contentDescription = price.name,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Column {
                    Text(price.name, fontWeight = FontWeight.Bold)
                    Text("${price.wholesalePrice.asCurrency()}/${price.unit}", color = Color(0xFF5F675F))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                MovementIcon(price.changePercent)
                Text("${if (price.changePercent > 0) "+" else ""}${price.changePercent}%", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun MovementIcon(changePercent: Double) {
    val icon = when {
        changePercent > 0 -> Icons.Default.TrendingUp
        changePercent < 0 -> Icons.Default.TrendingDown
        else -> Icons.Default.TrendingFlat
    }
    val color = when {
        changePercent > 0 -> Color(0xFF146C43)
        changePercent < 0 -> Color(0xFFB3261E)
        else -> Color(0xFF5F675F)
    }
    Icon(icon, contentDescription = null, tint = color)
}

private fun simpleAdvice(price: MarketPrice): String = when {
    price.changePercent > 5 -> "Likely rising: keep stock limited and update the price board early."
    price.changePercent < -3 -> "Likely falling: sell current stock quickly and avoid over-buying."
    else -> "Stable price: use the calculator to keep a steady profit margin."
}