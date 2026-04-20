package com.pvcc.cuttrack2024.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pvcc.cuttrack2024.data.model.Corte
import com.pvcc.cuttrack2024.data.network.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DashboardViewModel(private val userId: Int) : ViewModel() {

    private val _lastCorte = MutableStateFlow<Corte?>(null)
    val lastCorte: StateFlow<Corte?> = _lastCorte.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        refreshData()
    }

    fun refreshData() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val response = RetrofitClient.apiService.getHistorial(userId)
                if (response.isSuccessful) {
                    val historial = response.body() ?: emptyList()
                    _lastCorte.value = historial.firstOrNull()
                } else {
                    _error.value = "Error al cargar datos del servidor"
                }
            } catch (e: Exception) {
                _error.value = "Error de conexión: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}