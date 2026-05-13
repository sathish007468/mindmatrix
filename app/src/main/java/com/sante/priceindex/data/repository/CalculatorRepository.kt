package com.sante.priceindex.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.sante.priceindex.data.local.CalculationDao
import com.sante.priceindex.data.local.toEntity
import com.sante.priceindex.data.model.ProductCalculation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CalculatorRepository(
    private val dao: CalculationDao,
    private val firestore: FirebaseFirestore
) {
    fun observeRecent(): Flow<List<ProductCalculation>> =
        dao.observeRecent().map { rows -> rows.map { it.toDomain() } }

    suspend fun save(userId: String?, calculation: ProductCalculation): Result<Unit> = runCatching {
        dao.insert(calculation.toEntity())
        if (!userId.isNullOrBlank()) {
            firestore.collection("users")
                .document(userId)
                .collection("calculations")
                .add(calculation)
                .await()
        }
    }
}
