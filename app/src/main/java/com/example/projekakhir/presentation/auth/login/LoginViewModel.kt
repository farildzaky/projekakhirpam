package com.example.projekakhir.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading

            val result = repository.login(email, password)

            if (result.isSuccess) {
                _loginState.value = LoginState.Success
            } else {
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Email atau password salah"
                _loginState.value = LoginState.Error(errorMsg)
            }
        }
    }

    fun resetState() {
        _loginState.value = LoginState.Idle
    }
}