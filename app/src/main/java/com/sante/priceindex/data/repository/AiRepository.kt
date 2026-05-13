package com.sante.priceindex.data.repository

import com.sante.priceindex.ai.GenerativeMarketAdvisor
import com.sante.priceindex.data.model.AiRecommendation
import com.sante.priceindex.data.model.AiPricingRecommendation
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCalculation

class AiRepository(private val advisor: GenerativeMarketAdvisor) {
    suspend fun recommendation(calculation: ProductCalculation, prices: List<MarketPrice>): AiPricingRecommendation =
        advisor.recommend(calculation, prices)

    suspend fun dashboardInsight(prices: List<MarketPrice>): AiRecommendation =
        advisor.dashboardInsight(prices)
}
