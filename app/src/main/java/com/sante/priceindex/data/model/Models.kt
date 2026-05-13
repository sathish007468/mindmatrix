package com.sante.priceindex.data.model

import java.text.NumberFormat
import java.util.Locale

data class UserProfile(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val businessName: String = "",
    val isGuest: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class MarketPrice(
    val id: String,
    val name: String,
    val category: ProductCategory,
    val wholesalePrice: Double,
    val unit: String,
    val changePercent: Double,
    val demand: DemandLevel,
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ProductCategory { Vegetable, Fruit, Grain, Spice, Other }
enum class DemandLevel { Low, Medium, High }

data class ProductCalculation(
    val productName: String = "",
    val quantity: Double = 1.0,
    val wholesalePrice: Double = 0.0,
    val transportCost: Double = 0.0,
    val laborCost: Double = 0.0,
    val miscCharges: Double = 0.0,
    val desiredProfitPercent: Double = 20.0
) {
    val totalCost: Double
        get() = wholesalePrice + transportCost + laborCost + miscCharges

    val profitAmount: Double
        get() = totalCost * desiredProfitPercent / 100.0

    val suggestedSellingPrice: Double
        get() = totalCost + profitAmount

    val pricePerUnit: Double
        get() = if (quantity <= 0.0) 0.0 else suggestedSellingPrice / quantity

    val profitMargin: Double
        get() = if (suggestedSellingPrice <= 0.0) 0.0 else profitAmount / suggestedSellingPrice * 100.0
}

data class AiRecommendation(
    val title: String,
    val body: String,
    val confidence: Int = 82
)

data class AiPricingRecommendation(
    val productName: String = "",
    val suggestedSellingPrice: Double = 0.0,
    val suggestedPricePerUnit: Double = 0.0,
    val optimizedProfitPercent: Double = 0.0,
    val expectedProfit: Double = 0.0,
    val demandPrediction: String = "Medium",
    val marketInsight: String = "",
    val profitOptimizationTip: String = "",
    val vendorActionPlan: List<String> = emptyList(),
    val confidence: Int = 80,
    val generatedByAi: Boolean = false
)

data class TrendPoint(
    val label: String,
    val value: Double
)

fun Double.asCurrency(currencyCode: String = "INR"): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    formatter.currency = java.util.Currency.getInstance(currencyCode)
    return formatter.format(this)
}
