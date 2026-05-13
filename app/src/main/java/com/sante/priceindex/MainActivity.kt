package com.sante.priceindex

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.sante.priceindex.navigation.SanteNavHost
import com.sante.priceindex.ui.theme.SanteTheme
import com.sante.priceindex.viewmodel.SanteViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as SantePriceApplication
        val factory = SanteViewModelFactory(
            authRepository = app.container.authRepository,
            marketRepository = app.container.marketRepository,
            calculatorRepository = app.container.calculatorRepository
        )
        setContent {
            SanteTheme {
                SanteNavHost(factory)
            }
        }
    }
}