package com.example.projekakhir.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekakhir.R
import com.example.projekakhir.core.components.CurvedHeaderBackground
import com.example.projekakhir.core.components.CustomBottomNavBar
import com.example.projekakhir.core.components.TransactionItem
import com.example.projekakhir.presentation.home.components.BalanceCard
import com.example.projekakhir.presentation.home.components.HomeHeaderContent



@Composable
fun HomeScreen(
    onNavigateToWallet: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val InterBold = FontFamily(Font(R.font.inter_bold))
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))

    val homeState by viewModel.homeState.collectAsState()
    val fullName by viewModel.fullName.collectAsState()
    val balance by viewModel.balance.collectAsState()
    val income by viewModel.income.collectAsState()
    val expense by viewModel.expense.collectAsState()
    val transactionList by viewModel.transactions.collectAsState()

    @Suppress("UnusedMaterial3ScaffoldPaddingParameter")
    Scaffold(
        modifier = modifier,
        containerColor = Color(0xFFF4F6F6),
        bottomBar = {
            CustomBottomNavBar(
                currentRoute = "home",
                onNavigate = { route ->
                    when (route) {
                        "wallet" -> onNavigateToWallet()
                        "profile" -> onNavigateToProfile()
                        "add_transaction" -> onNavigateToAddTransaction()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                CurvedHeaderBackground(height = 240.dp) {
                    HomeHeaderContent(
                        fullName = fullName,
                        InterSemiBold = InterSemiBold,
                        InterMedium = InterMedium,
                        modifier = Modifier.statusBarsPadding()
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Spacer(modifier = Modifier.height(130.dp))

                    BalanceCard(
                        totalBalance = balance,
                        income = income,
                        expense = expense,
                        InterBold = InterBold,
                        InterSemiBold = InterSemiBold,
                        InterRegular = InterRegular
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transactions History",
                    fontSize = 18.sp,
                    color = Color(0xFF222222),
                    fontFamily = InterSemiBold,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "See all",
                    fontSize = 14.sp,
                    color = Color(0xFF666666),
                    fontFamily = InterRegular,
                    modifier = Modifier.clickable { onNavigateToWallet() }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (homeState is HomeState.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF438883))
                }
            } else if (transactionList.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = 20.dp), contentAlignment = Alignment.Center) {
                    Text("Belum ada transaksi.", color = Color.Gray, fontFamily = InterMedium)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(
                        start = 24.dp,
                        end = 24.dp,
                        bottom = innerPadding.calculateBottomPadding() - 10.dp
                    ),
                ) {
                    items(transactionList) { trx ->
                        TransactionItem(
                            iconId = trx.iconId,
                            iconUrl = trx.iconUrl,
                            categoryName = trx.categoryName,
                            date = trx.date,
                            amount = trx.amount,
                            isIncome = trx.isIncome,
                            InterSemiBold = InterSemiBold,
                            InterRegular = InterRegular,
                            InterMedium = InterMedium
                        )
                    }
                }
            }
        }
    }
}