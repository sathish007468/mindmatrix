package com.sante.priceindex.ai

import com.google.ai.client.generativeai.GenerativeModel
import com.sante.priceindex.data.model.AiRecommendation
import com.sante.priceindex.data.model.AiPricingRecommendation
import com.sante.priceindex.data.model.DemandLevel
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCalculation
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlin.math.ceil
import kotlin.math.max

class GenerativeMarketAdvisor(apiKey: String) {
    private val model = apiKey.takeIf { it.isNotBlank() }?.let {
        GenerativeModel(modelName = "gemini-1.5-flash", apiKey = it)
    }
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val pricingAdapter = moshi.adapter(AiPricingRecommendation::class.java)

    suspend fun recommend(calculation: ProductCalculation, nearbyPrices: List<MarketPrice>): AiPricingRecommendation {
        val prompt = buildString {
            appendLine("You are Sante-Price Index, an AI pricing advisor for small Indian vegetable and fruit vendors.")
            appendLine("Return only valid JSON. Do not wrap in markdown.")
            appendLine("Use rupees. Keep tips simple for a local seller.")
            appendLine("JSON schema:")
            appendLine("{")
            appendLine("\"productName\":\"string\",")
            appendLine("\"suggestedSellingPrice\":number,")
            appendLine("\"suggestedPricePerUnit\":number,")
            appendLine("\"optimizedProfitPercent\":number,")
            appendLine("\"expectedProfit\":number,")
            appendLine("\"demandPrediction\":\"Low|Medium|High\",")
            appendLine("\"marketInsight\":\"string\",")
            appendLine("\"profitOptimizationTip\":\"string\",")
            appendLine("\"vendorActionPlan\":[\"string\",\"string\",\"string\"],")
            appendLine("\"confidence\":number,")
            appendLine("\"generatedByAi\":true")
            appendLine("}")
            appendLine("Product: ${calculation.productName}")
            appendLine("Quantity: ${calculation.quantity}")
            appendLine("Wholesale price: ${calculation.wholesalePrice}")
            appendLine("Transport cost: ${calculation.transportCost}")
            appendLine("Labor cost: ${calculation.laborCost}")
            appendLine("Misc charges: ${calculation.miscCharges}")
            appendLine("Total cost: ${calculation.totalCost}")
            appendLine("Vendor desired profit percent: ${calculation.desiredProfitPercent}")
            appendLine("Current formula selling price: ${calculation.suggestedSellingPrice}")
            appendLine("Market prices and trends: ${nearbyPrices.joinToString { "${it.name} ${it.wholesalePrice}/${it.unit}, change ${it.changePercent}%, demand ${it.demand}" }}")
            appendLine("Optimize for profit without overpricing customers.")
        }

        val generated = runCatching { model?.generateContent(prompt)?.text.orEmpty() }
            .getOrDefault("")
            .trim()

        return parsePricingRecommendation(generated)
            ?.copy(generatedByAi = true)
            ?: fallbackPricingRecommendation(calculation, nearbyPrices)
    }

    suspend fun dashboardInsight(prices: List<MarketPrice>): AiRecommendation {
        val highDemand = prices.filter { it.demand.name == "High" }.take(3).joinToString { it.name }
        val prompt = "Give one short market insight for a vendor. High demand products: $highDemand"
        val generated = runCatching { model?.generateContent(prompt)?.text.orEmpty() }
            .getOrDefault("")
            .trim()

        return AiRecommendation(
            title = "AI market insight",
            body = generated.ifBlank {
                "High-demand products are moving faster today. Keep visible price boards ready and use small combo offers to raise average order value."
            },
            confidence = if (generated.isBlank()) 80 else 90
        )
    }

    private fun parsePricingRecommendation(raw: String): AiPricingRecommendation? {
        if (raw.isBlank()) return null
        val json = raw.substringAfter("{", missingDelimiterValue = "")
            .substringBeforeLast("}", missingDelimiterValue = "")
            .takeIf { it.isNotBlank() }
            ?.let { "{$it}" }
            ?: return null
        return runCatching { pricingAdapter.fromJson(json) }.getOrNull()
    }

    private fun fallbackPricingRecommendation(
        calculation: ProductCalculation,
        nearbyPrices: List<MarketPrice>
    ): AiPricingRecommendation {
        val product = calculation.productName.ifBlank { "Selected product" }
        val related = nearbyPrices.firstOrNull {
            product.contains(it.name, ignoreCase = true) || it.name.contains(product, ignoreCase = true)
        }
        val demandBoost = when (related?.demand) {
            DemandLevel.High -> 8.0
            DemandLevel.Medium -> 3.0
            DemandLevel.Low -> -2.0
            null -> 2.0
        }
        val trendBoost = (related?.changePercent ?: 0.0).coerceIn(-5.0, 8.0) / 2.0
        val optimizedPercent = (calculation.desiredProfitPercent + demandBoost + trendBoost).coerceIn(12.0, 45.0)
        val optimizedPrice = roundForVendor(calculation.totalCost * (1 + optimizedPercent / 100.0))
        val perUnit = if (calculation.quantity <= 0.0) 0.0 else roundForVendor(optimizedPrice / calculation.quantity)
        val expectedProfit = max(0.0, optimizedPrice - calculation.totalCost)
        val demand = related?.demand?.name ?: "Medium"

        return AiPricingRecommendation(
            productName = product,
            suggestedSellingPrice = optimizedPrice,
            suggestedPricePerUnit = perUnit,
            optimizedProfitPercent = optimizedPercent,
            expectedProfit = expectedProfit,
            demandPrediction = demand,
            marketInsight = if (related != null) {
                "${related.name} is at ${related.wholesalePrice}/${related.unit} with ${related.changePercent}% movement, so adjust the board price carefully."
            } else {
                "No exact market match was found, so this recommendation uses your cost, quantity, and target profit."
            },
            profitOptimizationTip = "Round the display price to an easy customer number and keep a small bundle option for bargaining.",
            vendorActionPlan = listOf(
                "Start at ${perUnit.toInt()} per unit during busy hours.",
                "Offer a small discount near closing time to reduce waste.",
                "Track whether customers accept the new price before buying extra stock."
            ),
            confidence = if (related == null) 72 else 84,
            generatedByAi = false
        )
    }

    private fun roundForVendor(value: Double): Double = ceil(value / 2.0) * 2.0
}
