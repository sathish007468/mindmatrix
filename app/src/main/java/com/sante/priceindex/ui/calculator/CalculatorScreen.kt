package com.sante.priceindex.ui.calculator

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCalculation
import com.sante.priceindex.data.model.asCurrency
import com.sante.priceindex.ui.common.GradientScaffold
import com.sante.priceindex.ui.common.PremiumCard
import com.sante.priceindex.ui.common.produceImageRes
import com.sante.priceindex.viewmodel.CalculatorViewModel
import com.sante.priceindex.viewmodel.DashboardViewModel

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    dashboardViewModel: DashboardViewModel,
    padding: PaddingValues
) {
    val state by viewModel.uiState.collectAsState()
    val marketState by dashboardViewModel.uiState.collectAsState()
    val recent by viewModel.recentCalculations.collectAsState()
    val calculation = state.calculation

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
                Text("Profit Calculator", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                Text("Cost plus pricing: mandi cost + transport + waste + profit.", color = Color(0xFF5F675F))
            }
            if (marketState.prices.isNotEmpty()) {
                item {
                    MarketPricePicker(marketState.prices, viewModel::useMarketPrice)
                }
            }
            item {
                CalculatorForm(calculation) { viewModel.update(it) }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PremiumCard(Modifier.weight(1f), "Break-even", calculation.breakEvenPerUnit().asCurrency(), "per ${calculation.unitLabel()}", Icons.Default.Calculate)
                    PremiumCard(Modifier.weight(1f), "RRP", calculation.pricePerUnit.asCurrency(), "recommended price", Icons.Default.Storefront)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PremiumCard(Modifier.weight(1f), "Net profit", calculation.profitAmount.asCurrency(), "after all costs", Icons.Default.LocalShipping)
                    PremiumCard(Modifier.weight(1f), "Gross sale", calculation.suggestedSellingPrice.asCurrency(), "full lot value", Icons.Default.Storefront)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = viewModel::save, modifier = Modifier.weight(1f), enabled = !state.isSaving) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Text(if (state.isSaving) "Saving" else "Save calc")
                    }
                    OutlinedButton(
                        onClick = {
                            viewModel.update {
                                copy(
                                    productName = "Tomato",
                                    quantity = 50.0,
                                    wholesalePrice = 1600.0,
                                    transportCost = 150.0,
                                    laborCost = 80.0,
                                    miscCharges = 120.0,
                                    desiredProfitPercent = 20.0
                                )
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Sample")
                    }
                }
                state.message?.let { Text(it, color = Color(0xFF1F6B4A), fontWeight = FontWeight.SemiBold) }
            }
            if (recent.isNotEmpty()) {
                item { Text("Recent calculations", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }
                items(recent.take(3)) { saved ->
                    RecentCalculationRow(saved)
                }
            }
        }
    }
}

@Composable
private fun MarketPricePicker(prices: List<MarketPrice>, onPick: (MarketPrice) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Use mandi price", fontWeight = FontWeight.Bold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(prices, key = { it.id }) { price ->
                AssistChip(
                    onClick = { onPick(price) },
                    leadingIcon = {
                        Image(
                            painter = painterResource(produceImageRes(price)),
                            contentDescription = price.name,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = { Text("${price.name} ${price.wholesalePrice.asCurrency()}/${price.unit}") }
                )
            }
        }
    }
}

@Composable
private fun CalculatorForm(
    calculation: ProductCalculation,
    onUpdate: (ProductCalculation.() -> ProductCalculation) -> Unit
) {
    Card(
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = calculation.productName,
                onValueChange = { value -> onUpdate { copy(productName = value) } },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Product name") },
                singleLine = true
            )
            NumberField("Quantity bought", calculation.quantity) { onUpdate { copy(quantity = it) } }
            NumberField("Mandi lot cost", calculation.wholesalePrice) { onUpdate { copy(wholesalePrice = it) } }
            NumberField("Transport cost", calculation.transportCost) { onUpdate { copy(transportCost = it) } }
            NumberField("Loading / helper cost", calculation.laborCost) { onUpdate { copy(laborCost = it) } }
            NumberField("Waste / spoilage cost", calculation.miscCharges) { onUpdate { copy(miscCharges = it) } }
            Text("Profit target ${calculation.desiredProfitPercent.toInt()}%", fontWeight = FontWeight.SemiBold)
            Slider(
                value = calculation.desiredProfitPercent.toFloat(),
                onValueChange = { value -> onUpdate { copy(desiredProfitPercent = value.toDouble()) } },
                valueRange = 5f..50f
            )
        }
    }
}

@Composable
private fun RecentCalculationRow(calculation: ProductCalculation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(calculation.productName.ifBlank { "Product" }, fontWeight = FontWeight.Bold)
                Text("Cost ${calculation.totalCost.asCurrency()} | profit ${calculation.profitAmount.asCurrency()}", color = Color(0xFF5F675F))
            }
            Text(calculation.pricePerUnit.asCurrency(), fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun NumberField(label: String, value: Double, onChange: (Double) -> Unit) {
    OutlinedTextField(
        value = if (value == 0.0) "" else value.cleanNumber(),
        onValueChange = { text -> onChange(text.toDoubleOrNull() ?: 0.0) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true
    )
}

private fun ProductCalculation.breakEvenPerUnit(): Double = if (quantity <= 0.0) 0.0 else totalCost / quantity
private fun ProductCalculation.unitLabel(): String = if (quantity == 1.0) "unit" else "unit"
private fun Double.cleanNumber(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()