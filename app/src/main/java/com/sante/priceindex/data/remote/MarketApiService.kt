package com.sante.priceindex.data.remote

import com.sante.priceindex.data.model.DemandLevel
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCategory
import retrofit2.http.GET

interface MarketApiService {
    @GET("market-prices/today")
    suspend fun todayPrices(): List<MarketPriceDto>
}

data class MarketPriceDto(
    val id: String,
    val name: String,
    val category: String,
    val wholesalePrice: Double,
    val unit: String,
    val changePercent: Double,
    val demand: String
) {
    fun toDomain() = MarketPrice(
        id = id,
        name = name,
        category = runCatching { ProductCategory.valueOf(category) }.getOrDefault(ProductCategory.Other),
        wholesalePrice = wholesalePrice,
        unit = unit,
        changePercent = changePercent,
        demand = runCatching { DemandLevel.valueOf(demand) }.getOrDefault(DemandLevel.Medium)
    )
}
