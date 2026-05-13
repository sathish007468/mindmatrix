package com.sante.priceindex.data.repository

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.sante.priceindex.data.local.MarketPriceDao
import com.sante.priceindex.data.local.toEntity
import com.sante.priceindex.data.model.DemandLevel
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCategory
import com.sante.priceindex.data.model.TrendPoint
import com.sante.priceindex.data.remote.MarketApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MarketRepository(
    private val api: MarketApiService,
    private val dao: MarketPriceDao,
    private val firestore: FirebaseFirestore
) {
    fun observePrices(): Flow<List<MarketPrice>> =
        dao.observePrices().map { cached -> cached.map { it.toDomain() } }

    fun searchPrices(query: String): Flow<List<MarketPrice>> =
        dao.searchPrices(query).map { cached -> cached.map { it.toDomain() } }

    suspend fun refreshPrices(): Result<Unit> = runCatching {
        val firebasePrices = runCatching { fetchFirebasePrices() }.getOrDefault(emptyList())
        val remotePrices = when {
            firebasePrices.isNotEmpty() -> firebasePrices
            else -> runCatching { api.todayPrices().map { it.toDomain() } }.getOrElse { dummyPrices() }
        }
        dao.clearAll()
        dao.upsertAll(remotePrices.map { it.toEntity() })
    }

    private suspend fun fetchFirebasePrices(): List<MarketPrice> =
        firestore.collection("market_prices")
            .get()
            .await()
            .documents
            .mapNotNull { it.toMarketPriceOrNull() }

    fun trendFor(productName: String): List<TrendPoint> {
        val base = productName.length.coerceAtLeast(4)
        return listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").mapIndexed { index, label ->
            TrendPoint(label, 24.0 + base + index * 2.4 + if (index % 2 == 0) 3.0 else -1.0)
        }
    }
}

private fun DocumentSnapshot.toMarketPriceOrNull(): MarketPrice? {
    val name = getString("name") ?: id.replaceFirstChar { it.uppercase() }
    val price = getDouble("wholesalePrice") ?: getDouble("price") ?: return null
    val category = enumValueOrDefault<ProductCategory>(getString("category"), ProductCategory.Vegetable)
    val demand = enumValueOrDefault<DemandLevel>(getString("demand"), DemandLevel.Medium)
    return MarketPrice(
        id = id,
        name = name,
        category = category,
        wholesalePrice = price,
        unit = getString("unit") ?: "kg",
        changePercent = getDouble("changePercent") ?: 0.0,
        demand = demand,
        updatedAt = getLong("updatedAt") ?: System.currentTimeMillis()
    )
}

private inline fun <reified T : Enum<T>> enumValueOrDefault(value: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name.equals(value, ignoreCase = true) } ?: default

fun dummyPrices() = listOf(
    MarketPrice("tomato", "Tomato", ProductCategory.Vegetable, 24.0, "kg", 8.5, DemandLevel.High),
    MarketPrice("onion", "Onion", ProductCategory.Vegetable, 18.0, "kg", -3.2, DemandLevel.Medium),
    MarketPrice("potato", "Potato", ProductCategory.Vegetable, 16.0, "kg", 2.1, DemandLevel.High),
    MarketPrice("cabbage", "Cabbage", ProductCategory.Vegetable, 20.0, "kg", -1.4, DemandLevel.Medium),
    MarketPrice("green_chilli", "Green Chilli", ProductCategory.Spice, 40.0, "kg", 5.3, DemandLevel.High)
)
