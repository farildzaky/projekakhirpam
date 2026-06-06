package com.example.projekakhir.presentation.transaction.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.data.repository.HomeRepository
import com.example.projekakhir.domain.model.TransactionModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch


sealed class DetailTransactionState {
    object Loading : DetailTransactionState()
    object Success : DetailTransactionState()
    data class Error(val message: String) : DetailTransactionState()
}

class TransactionViewModel : ViewModel() {
    private val repository = HomeRepository()

    private val _state = MutableStateFlow<DetailTransactionState>(DetailTransactionState.Loading)
    val state: StateFlow<DetailTransactionState> = _state

    private val _detailTransaction = MutableStateFlow<TransactionModel?>(null)
    val detailTransaction: StateFlow<TransactionModel?> = _detailTransaction

    fun fetchTransactionById(transactionId: String) {
        viewModelScope.launch {
            _state.value = DetailTransactionState.Loading
            val result = repository.getDetailTransactions(transactionId)

            if (result.isSuccess){
                _detailTransaction.value = result.getOrNull()
                _state.value = DetailTransactionState.Success
            }else{
                val error = result.exceptionOrNull()?.localizedMessage ?: "Gagal memuat detail"
                _state.value = DetailTransactionState.Error(error)
            }
        }
    }
}