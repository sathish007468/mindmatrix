package com.sante.priceindex.ui.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sante.priceindex.ui.common.GradientScaffold
import com.sante.priceindex.ui.common.PremiumCard

@Composable
fun OnboardingScreen(onGetStarted: () -> Unit, onGuest: () -> Unit) {
    GradientScaffold {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("Sante-Price Index", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
            Text("AI-powered smart pricing assistant for local market vendors.", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(24.dp))
            PremiumCard(Modifier.fillMaxWidth(), "Smart pricing", "Profit-first", "Calculate fair prices using cost, demand, and margins.", Icons.Default.Savings)
            Spacer(Modifier.height(12.dp))
            PremiumCard(Modifier.fillMaxWidth(), "Market intelligence", "Live trends", "Track rising and falling products before competitors react.", Icons.Default.AutoGraph)
            Spacer(Modifier.height(12.dp))
            PremiumCard(Modifier.fillMaxWidth(), "Voice board", "Speak prices", "Announce products in multiple languages.", Icons.Default.RecordVoiceOver)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onGetStarted, modifier = Modifier.fillMaxWidth()) { Text("Login or create account") }
            OutlinedButton(onClick = onGuest, modifier = Modifier.fillMaxWidth()) { Text("Continue as guest") }
        }
    }
}
