package com.example.projekakhir.presentation.wallet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.R
import com.example.projekakhir.core.utils.formatTransactionDate
import com.example.projekakhir.data.repository.HomeRepository
import com.example.projekakhir.domain.model.TransactionData
import com.example.projekakhir.domain.model.TransactionModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed class WalletState {
    object Loading : WalletState()
    object Success : WalletState()
    data class Error(val message: String) : WalletState()
}

class WalletViewModel : ViewModel() {
    private val repository = HomeRepository()

    private val _state = MutableStateFlow<WalletState>(WalletState.Loading)
    val state: StateFlow<WalletState> = _state

    private val _allTransactions = MutableStateFlow<List<TransactionModel>>(emptyList())

    private val _transactions = MutableStateFlow<List<TransactionData>>(emptyList())
    val transactions: StateFlow<List<TransactionData>> = _transactions

    private val _selectPeriod = MutableStateFlow("Month")
    val selectPeriod: StateFlow<String> = _selectPeriod

    private val _selectedStatus = MutableStateFlow("Expense")
    val selectedStatus: StateFlow<String> = _selectedStatus

    init {
        fetchTransactions()
    }

    fun fetchTransactions() {
        viewModelScope.launch {
            _state.value = WalletState.Loading
            val result = repository.getAllTransactions()
            if (result.isSuccess) {
                _allTransactions.value = result.getOrNull() ?: emptyList()
                applyFilter()
                _state.value = WalletState.Success
            } else {
                val error = result.exceptionOrNull()?.localizedMessage ?: "Gagal memuat transaksi"
                _state.value = WalletState.Error(error)
            }
        }
    }

    fun onPeriodSelected(period: String) {
        _selectPeriod.value = period
        applyFilter()
    }

    fun onStatusSelected(status: String) {
        _selectedStatus.value = status
        applyFilter()
    }

    private fun applyFilter() {
        val now = Calendar.getInstance()
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val filtered = _allTransactions.value.filter { trx ->
            val statusMatch = trx.status == _selectedStatus.value.lowercase()

            val periodMatch = try {
                val trxDate = Calendar.getInstance().apply {
                    time = sdf.parse(trx.transactionDate) ?: Date()
                }
                when (_selectPeriod.value) {
                    "Day" -> {
                        trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                trxDate.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
                    }
                    "Week" -> {
                        trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                trxDate.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR)
                    }
                    "Month" -> {
                        trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                trxDate.get(Calendar.MONTH) == now.get(Calendar.MONTH)
                    }
                    "Year" -> {
                        trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    }
                    else -> true
                }
            } catch (e: Exception) { false }

            statusMatch && periodMatch
        }

        _transactions.value = filtered.map { trx ->
            TransactionData(
                id = trx.id ?: "",
                iconId = R.drawable.regis,
                iconUrl = trx.merchants?.logoUrl,
                categoryName = trx.name,
                date = formatTransactionDate(trx.transactionDate),
                amount = "${if (trx.status == "income") "+" else "-"} $ ${
                    String.format("%.2f", trx.amount)
                }",
                isIncome = trx.status == "income"
            )
        }
    }
}