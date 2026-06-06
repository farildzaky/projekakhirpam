package com.example.projekakhir.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projekakhir.R
import com.example.projekakhir.data.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.projekakhir.core.utils.formatTransactionDate
import com.example.projekakhir.domain.model.TransactionData


sealed class HomeState {
    object Loading : HomeState()
    object Success : HomeState()
    data class Error(val message: String) : HomeState()
}

class HomeViewModel : ViewModel() {

    private val repository = HomeRepository()

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Loading)
    val homeState: StateFlow<HomeState> = _homeState

    private val _fullName = MutableStateFlow("Pengguna")
    val fullName: StateFlow<String> = _fullName

    private val _balance = MutableStateFlow("$ 0.00")
    val balance: StateFlow<String> = _balance

    private val _income = MutableStateFlow("$ 0.00")
    val income: StateFlow<String> = _income

    private val _expense = MutableStateFlow("$ 0.00")
    val expense: StateFlow<String> = _expense

    private val _transactions = MutableStateFlow<List<TransactionData>>(emptyList())
    val transactions: StateFlow<List<TransactionData>> = _transactions

    init {
        fetchHomeData()
    }


    fun fetchHomeData() {
        viewModelScope.launch {
            _homeState.value = HomeState.Loading

            try {
                val profileResult = repository.getUserProfile()
                val walletResult = repository.getUserWallet()

                if (profileResult.isSuccess && walletResult.isSuccess) {
                    _fullName.value = profileResult.getOrNull()?.fullName ?: "Pengguna"

                    val rawBalance = walletResult.getOrNull()?.balance ?: 0.0
                    _balance.value = "$ ${String.format("%.2f", rawBalance)}"

                    val trxResult = repository.getRecentTransactions()
                    if (trxResult.isSuccess) {
                        val trxList = trxResult.getOrNull() ?: emptyList()

                        val totalIncome = trxList
                            .filter { it.status == "income" }
                            .sumOf { it.amount }
                        val totalExpense = trxList
                            .filter { it.status == "expense" }
                            .sumOf { it.amount }

                        _income.value = "$ ${String.format("%.2f", totalIncome)}"
                        _expense.value = "$ ${String.format("%.2f", totalExpense)}"

                        _transactions.value = trxList.map { trx ->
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

                    _homeState.value = HomeState.Success

                } else {
                    val profileError = profileResult.exceptionOrNull()?.localizedMessage
                        ?: "Unknown Profile Error"
                    println("SupabaseError: Profile -> $profileError")
                    _homeState.value = HomeState.Error("Gagal memuat data: $profileError")
                }

            } catch (e: Exception) {
                _homeState.value = HomeState.Error(e.localizedMessage ?: "Terjadi kesalahan")
            }
        }
    }
}