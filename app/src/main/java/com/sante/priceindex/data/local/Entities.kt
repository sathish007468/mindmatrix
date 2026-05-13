package com.sante.priceindex.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.sante.priceindex.data.model.DemandLevel
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCalculation
import com.sante.priceindex.data.model.ProductCategory

@Entity(tableName = "market_prices")
data class MarketPriceEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val wholesalePrice: Double,
    val unit: String,
    val changePercent: Double,
    val demand: String,
    val updatedAt: Long
) {
    fun toDomain() = MarketPrice(
        id = id,
        name = name,
        category = ProductCategory.valueOf(category),
        wholesalePrice = wholesalePrice,
        unit = unit,
        changePercent = changePercent,
        demand = DemandLevel.valueOf(demand),
        updatedAt = updatedAt
    )
}

fun MarketPrice.toEntity() = MarketPriceEntity(
    id = id,
    name = name,
    category = category.name,
    wholesalePrice = wholesalePrice,
    unit = unit,
    changePercent = changePercent,
    demand = demand.name,
    updatedAt = updatedAt
)

@Entity(tableName = "calculations")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val productName: String,
    val quantity: Double,
    val wholesalePrice: Double,
    val transportCost: Double,
    val laborCost: Double,
    val miscCharges: Double,
    val desiredProfitPercent: Double,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun toDomain() = ProductCalculation(
        productName = productName,
        quantity = quantity,
        wholesalePrice = wholesalePrice,
        transportCost = transportCost,
        laborCost = laborCost,
        miscCharges = miscCharges,
        desiredProfitPercent = desiredProfitPercent
    )
}

fun ProductCalculation.toEntity() = CalculationEntity(
    productName = productName,
    quantity = quantity,
    wholesalePrice = wholesalePrice,
    transportCost = transportCost,
    laborCost = laborCost,
    miscCharges = miscCharges,
    desiredProfitPercent = desiredProfitPercent
)
