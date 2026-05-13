package com.sante.priceindex.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketPriceDao {
    @Query("SELECT * FROM market_prices ORDER BY ABS(changePercent) DESC")
    fun observePrices(): Flow<List<MarketPriceEntity>>

    @Query("SELECT * FROM market_prices WHERE name LIKE '%' || :query || '%' ORDER BY name")
    fun searchPrices(query: String): Flow<List<MarketPriceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(prices: List<MarketPriceEntity>)

    @Query("DELETE FROM market_prices")
    suspend fun clearAll()
}

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculations ORDER BY createdAt DESC")
    fun observeRecent(): Flow<List<CalculationEntity>>

    @Insert
    suspend fun insert(calculation: CalculationEntity)
}

@Database(
    entities = [MarketPriceEntity::class, CalculationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class SanteDatabase : RoomDatabase() {
    abstract fun marketPriceDao(): MarketPriceDao
    abstract fun calculationDao(): CalculationDao

    companion object {
        @Volatile private var instance: SanteDatabase? = null

        fun get(context: Context): SanteDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SanteDatabase::class.java,
                    "sante-price-index.db"
                ).build().also { instance = it }
            }
    }
}
