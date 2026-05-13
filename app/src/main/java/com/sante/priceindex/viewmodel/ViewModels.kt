package com.sante.priceindex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.sante.priceindex.data.model.MarketPrice
import com.sante.priceindex.data.model.ProductCalculation
import com.sante.priceindex.data.model.UserProfile
import com.sante.priceindex.data.repository.AuthRepository
import com.sante.priceindex.data.repository.CalculatorRepository
import com.sante.priceindex.data.repository.MarketRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val name: String = "",
    val businessName: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isAuthenticated: Boolean = false,
    val profile: UserProfile? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUiState(isAuthenticated = repository.currentUserId != null))
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.observeAuthState().collect { user ->
                if (user == null) {
                    _uiState.update { it.copy(isAuthenticated = false, profile = null, password = "") }
                } else {
                    _uiState.update { it.copy(isAuthenticated = true, email = user.email ?: it.email) }
                    refreshProfile()
                }
            }
        }
    }

    fun updateEmail(value: String) = _uiState.update { it.copy(email = value.trim(), error = null, successMessage = null) }
    fun updatePassword(value: String) = _uiState.update { it.copy(password = value, error = null, successMessage = null) }
    fun updateName(value: String) = _uiState.update { it.copy(name = value, error = null, successMessage = null) }
    fun updateBusinessName(value: String) = _uiState.update { it.copy(businessName = value, error = null, successMessage = null) }

    fun login() {
        val validation = validateEmailPassword()
        if (validation != null) {
            _uiState.update { it.copy(error = validation) }
            return
        }
        runAuth("Logged in successfully") {
            repository.login(_uiState.value.email, _uiState.value.password)
        }
    }

    fun register() {
        val validation = validateRegister()
        if (validation != null) {
            _uiState.update { it.copy(error = validation) }
            return
        }
        runAuth("Account created successfully") {
            repository.signup(
                name = _uiState.value.name,
                email = _uiState.value.email,
                password = _uiState.value.password,
                businessName = _uiState.value.businessName
            )
        }
    }

    fun forgotPassword() {
        if (_uiState.value.email.isBlank()) {
            _uiState.update { it.copy(error = "Enter your email first") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, successMessage = null) }
            repository.forgotPassword(_uiState.value.email)
                .onSuccess { _uiState.update { it.copy(isLoading = false, successMessage = "Password reset email sent") } }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.message ?: "Could not send reset email") } }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            repository.currentProfile()
                .onSuccess { profile -> _uiState.update { it.copy(profile = profile) } }
        }
    }

    fun logout() {
        repository.logout()
        _uiState.update { AuthUiState() }
    }

    private fun runAuth(successMessage: String, block: suspend () -> Result<UserProfile>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, successMessage = null) }
            block()
                .onSuccess { profile ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isAuthenticated = true,
                            profile = profile,
                            password = "",
                            successMessage = successMessage
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message ?: "Authentication failed") }
                }
        }
    }

    private fun validateEmailPassword(): String? = when {
        _uiState.value.email.isBlank() -> "Email is required"
        "@" !in _uiState.value.email -> "Enter a valid email address"
        _uiState.value.password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }

    private fun validateRegister(): String? = when {
        _uiState.value.name.isBlank() -> "Vendor name is required"
        _uiState.value.businessName.isBlank() -> "Business or stall name is required"
        else -> validateEmailPassword()
    }
}

data class DashboardUiState(
    val prices: List<MarketPrice> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val sourceLabel: String = "Mock mandi prices"
)

class DashboardViewModel(
    private val marketRepository: MarketRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            marketRepository.observePrices().collect { prices ->
                _uiState.update { it.copy(prices = prices, isLoading = false) }
            }
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            marketRepository.refreshPrices()
                .onSuccess { _uiState.update { it.copy(sourceLabel = "Firebase/mock daily prices") } }
                .onFailure { error -> _uiState.update { it.copy(error = error.message ?: "Could not refresh prices") } }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}

data class CalculatorUiState(
    val calculation: ProductCalculation = ProductCalculation(productName = "Tomato", quantity = 50.0, wholesalePrice = 1600.0),
    val isSaving: Boolean = false,
    val message: String? = null
)

class CalculatorViewModel(
    private val calculatorRepository: CalculatorRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState = _uiState.asStateFlow()

    val recentCalculations: StateFlow<List<ProductCalculation>> =
        calculatorRepository.observeRecent().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun update(transform: ProductCalculation.() -> ProductCalculation) {
        _uiState.update { it.copy(calculation = it.calculation.transform(), message = null) }
    }

    fun useMarketPrice(price: MarketPrice) {
        _uiState.update {
            it.copy(
                calculation = it.calculation.copy(
                    productName = price.name,
                    wholesalePrice = price.wholesalePrice,
                    quantity = 1.0
                ),
                message = "Loaded ${price.name} mandi price"
            )
        }
    }

    fun save() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, message = null) }
            calculatorRepository.save(authRepository.currentUserId, _uiState.value.calculation)
                .onSuccess { _uiState.update { it.copy(isSaving = false, message = "Calculation saved for this vendor") } }
                .onFailure { error -> _uiState.update { it.copy(isSaving = false, message = error.message ?: "Could not save calculation") } }
        }
    }
}

data class TrendUiState(
    val prices: List<MarketPrice> = emptyList(),
    val selectedProduct: String = "Tomato"
)

class TrendViewModel(private val marketRepository: MarketRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(TrendUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            marketRepository.observePrices().collect { prices ->
                _uiState.update {
                    it.copy(
                        prices = prices,
                        selectedProduct = prices.firstOrNull()?.name ?: it.selectedProduct
                    )
                }
            }
        }
    }

    fun selectProduct(name: String) = _uiState.update { it.copy(selectedProduct = name) }
    fun trendPoints() = marketRepository.trendFor(_uiState.value.selectedProduct)
}

class SanteViewModelFactory(
    private val authRepository: AuthRepository,
    private val marketRepository: MarketRepository,
    private val calculatorRepository: CalculatorRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(authRepository)
            modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(marketRepository)
            modelClass.isAssignableFrom(CalculatorViewModel::class.java) -> CalculatorViewModel(calculatorRepository, authRepository)
            modelClass.isAssignableFrom(TrendViewModel::class.java) -> TrendViewModel(marketRepository)
            else -> error("Unknown ViewModel ${modelClass.name}")
        } as T
    }
}