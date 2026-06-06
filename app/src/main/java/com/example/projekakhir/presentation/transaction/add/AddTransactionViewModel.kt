package com.example.projekakhir.presentation.transaction.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.data.repository.HomeRepository
import com.example.projekakhir.domain.model.Merchant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AddTransactionState {
    object Idle : AddTransactionState()
    object Loading : AddTransactionState()
    object Success : AddTransactionState()
    data class Error(val message: String) : AddTransactionState()
}

class AddTransactionViewModel : ViewModel() {
    private val homeRepository = HomeRepository()

    private val _state = MutableStateFlow<AddTransactionState>(AddTransactionState.Idle)
    val state: StateFlow<AddTransactionState> = _state
    private val _merchants = MutableStateFlow<List<Merchant>>(emptyList())
    val merchants: StateFlow<List<Merchant>> = _merchants


    init {
        fetchMerchants()
    }

    private fun fetchMerchants() {
        viewModelScope.launch {
            val result = homeRepository.getMerchants()
            if (result.isSuccess) {
                val list = result.getOrNull() ?: emptyList()
                println("DEBUG merchants: ${list.size} items")
                _merchants.value = list
            } else {
                println("DEBUG merchants error: ${result.exceptionOrNull()?.message}")
            }
        }
    }

    fun addTransaction(
        name: String,
        amount: Double,
        status: String,
        date: String,
        time: String = "00:00:00",
        invoiceUrl: String? = null,
        merchantId: String? = null
    ){
        viewModelScope.launch {
            _state.value = AddTransactionState.Loading

            val result = homeRepository.addTransaction(name, amount, status, date, time, invoiceUrl, merchantId)

            if (result.isSuccess) {
                _state.value = AddTransactionState.Success
            }else{
                val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Gagal menambah transaksi"
                _state.value = AddTransactionState.Error(errorMsg)
            }

        }
    }
    fun resetState() {
        _state.value = AddTransactionState.Idle
    }
}