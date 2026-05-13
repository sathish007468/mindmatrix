package com.sante.priceindex.data.repository

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.sante.priceindex.BuildConfig
import com.sante.priceindex.ai.GenerativeMarketAdvisor
import com.sante.priceindex.data.local.SanteDatabase
import com.sante.priceindex.data.remote.MarketApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class AppContainer(context: Context) {
    private val database = SanteDatabase.get(context)
    private val firestore = FirebaseFirestore.getInstance().apply {
        firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
    }
    private val auth = FirebaseAuth.getInstance()

    private val marketApi = Retrofit.Builder()
        .baseUrl("https://example.com/")
        .client(
            OkHttpClient.Builder()
                .addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                })
                .build()
        )
        .addConverterFactory(MoshiConverterFactory.create())
        .build()
        .create(MarketApiService::class.java)

    val authRepository = AuthRepository(auth, firestore)
    val marketRepository = MarketRepository(marketApi, database.marketPriceDao(), firestore)
    val calculatorRepository = CalculatorRepository(database.calculationDao(), firestore)
    val aiRepository = AiRepository(GenerativeMarketAdvisor(BuildConfig.GEMINI_API_KEY))
}
