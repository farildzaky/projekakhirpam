package com.example.projekakhir.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class RegisterState {
    object Idle : RegisterState()
    object Loading : RegisterState()
    object Success : RegisterState()
    data class Error(val message: String) : RegisterState()
}

class RegisterViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _registerState = MutableStateFlow<RegisterState>(RegisterState.Idle)
    val registerState: StateFlow<RegisterState> = _registerState

    fun register(email: String, password: String, fullName: String) {
        viewModelScope.launch {
            _registerState.value = RegisterState.Loading

            val result = repository.register(email, password, fullName)

            if (result.isSuccess) {
                _registerState.value = RegisterState.Success
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Terjadi kesalahan saat mendaftar"
                _registerState.value = RegisterState.Error(errorMsg)
            }
        }
    }

    fun resetState() {
        _registerState.value = RegisterState.Idle
    }
}