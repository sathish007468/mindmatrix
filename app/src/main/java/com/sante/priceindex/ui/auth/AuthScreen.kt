package com.sante.priceindex.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.sante.priceindex.R
import com.sante.priceindex.ui.common.ErrorBanner
import com.sante.priceindex.ui.common.GradientScaffold
import com.sante.priceindex.viewmodel.AuthViewModel

@Composable
fun AuthScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var registerMode by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    LaunchedEffect(state.isAuthenticated) {
        if (state.isAuthenticated) onAuthenticated()
    }

    GradientScaffold {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Image(
                    painter = painterResource(R.drawable.sante_logo),
                    contentDescription = "Sante-Price Index logo",
                    modifier = Modifier.size(112.dp)
                )
                Text(
                    "Sante-Price Index",
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF071E16)
                )
                Text(
                    "Fair selling price helper\nfor weekly market vendors",
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 24.dp),
                    textAlign = TextAlign.Center,
                    color = Color(0xFF263A2F),
                    style = MaterialTheme.typography.bodyMedium
                )

                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    if (registerMode) {
                        SanteTextField(
                            value = state.name,
                            onValueChange = viewModel::updateName,
                            label = "Vendor name",
                            icon = Icons.Default.PersonAdd
                        )
                        SanteTextField(
                            value = state.businessName,
                            onValueChange = viewModel::updateBusinessName,
                            label = "Stall / business name",
                            icon = Icons.Default.Storefront
                        )
                    }
                    SanteTextField(
                        value = state.email,
                        onValueChange = viewModel::updateEmail,
                        label = "Email",
                        icon = Icons.Default.Email
                    )
                    SanteTextField(
                        value = state.password,
                        onValueChange = viewModel::updatePassword,
                        label = "Password",
                        icon = Icons.Default.Lock,
                        password = true
                    )
                }

                if (!registerMode) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { rememberMe = !rememberMe }) {
                            Checkbox(
                                checked = rememberMe,
                                onCheckedChange = { rememberMe = it },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF005C3F))
                            )
                            Text("Remember me", style = MaterialTheme.typography.bodySmall)
                        }
                        TextButton(onClick = viewModel::forgotPassword, enabled = !state.isLoading) {
                            Text("Forgot password?", color = Color(0xFF072E20))
                        }
                    }
                }

                ErrorBanner(state.error)
                state.successMessage?.let {
                    Text(
                        it,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        color = Color(0xFF005C3F),
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                }

                Button(
                    onClick = { if (registerMode) viewModel.register() else viewModel.login() },
                    modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                    shape = RoundedCornerShape(8.dp),
                    enabled = !state.isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF005C3F))
                ) {
                    if (state.isLoading) {
                        CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp).size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    }
                    Text(if (registerMode) "Create account" else "Login", modifier = Modifier.padding(vertical = 6.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 22.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (registerMode) "Already have an account?" else "Don't have an account?")
                    TextButton(onClick = { registerMode = !registerMode }) {
                        Text(if (registerMode) "Login" else "Sign up", color = Color(0xFF005C3F), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun SanteTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    password: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White.copy(alpha = 0.96f), RoundedCornerShape(8.dp)),
        label = { Text(label) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        visualTransformation = if (password) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        singleLine = true,
        shape = RoundedCornerShape(8.dp)
    )
}