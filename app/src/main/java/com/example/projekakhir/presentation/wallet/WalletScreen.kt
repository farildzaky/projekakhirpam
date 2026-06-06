package com.example.projekakhir.presentation.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekakhir.R
import com.example.projekakhir.core.components.CustomBottomNavBar
import com.example.projekakhir.presentation.wallet.components.WalletTransactionItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun WalletScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToDetailTransaction: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WalletViewModel = viewModel()
) {
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))

    var selectedTab by remember { mutableStateOf("Month") }
    val tabs = listOf("Day", "Week", "Month", "Year")

    var expandedDropdown by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("Expense") }
    val typeOptions = listOf("Income", "Expense")

    var expandedFilterDropdown by remember { mutableStateOf(false) }
    val filterOptions = if (selectedType == "Expense") listOf("Top Spending", "Recent") else listOf("Top Income", "Recent")
    var selectedFilter by remember { mutableStateOf(filterOptions.first()) }

    val walletState by viewModel.state.collectAsState()
    val transactions by viewModel.transactions.collectAsState()
    val selectPeriod by viewModel.selectPeriod.collectAsState()
    val selectedStatus by viewModel.selectedStatus.collectAsState()

    LaunchedEffect(selectedTab) {
        viewModel.onPeriodSelected(selectedTab)
    }

    LaunchedEffect(selectedType) {
        selectedFilter = filterOptions.first()
    }

    LaunchedEffect(Unit) {
        viewModel.fetchTransactions()
    }

    val coroutineScope = rememberCoroutineScope()
    var selectedItemIndex by remember { mutableStateOf<Int?>(null) }




    val displayedTransactions = remember(transactions, selectedFilter) {
        when (selectedFilter) {
            "Recent" -> transactions.sortedByDescending { it.date }
            "Top Spending", "Top Income" -> transactions.sortedByDescending { it.amount }
            else -> transactions
        }
    }

    @Suppress("UnusedMaterial3ScaffoldPaddingParameter")
    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            CustomBottomNavBar(
                currentRoute = "wallet",
                onNavigate = { route ->
                    when (route) {
                        "home" -> onNavigateToHome()
                        "profile" -> onNavigateToProfile()
                        "add_transaction" -> onNavigateToAddTransaction()
                    }
                }
            )
        },
        containerColor = Color(0xFFF8F9FA)
    ) { _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.chevron_left),
                    contentDescription = "Back",
                    tint = Color(0xFF222222),
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onNavigateBack() }
                )

                Spacer(modifier = Modifier.width(16.dp))

                Text(
                    text = "Wallet Transactions",
                    color = Color(0xFF222222),
                    fontSize = 18.sp,
                    fontFamily = InterSemiBold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.width(44.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFF438883) else Color.Transparent)
                            .clickable {
                                selectedTab = tab
                                viewModel.onPeriodSelected(tab)
                            }
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab,
                            color = if (isSelected) Color.White else Color(0xFF666666),
                            fontFamily = InterMedium,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                Box(
                    modifier = Modifier
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .clickable { expandedDropdown = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = selectedType,
                            color = Color(0xFF666666),
                            fontFamily = InterMedium,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.chevron_down),
                            contentDescription = "Dropdown",
                            tint = Color(0xFF666666),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        typeOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        fontFamily = InterMedium,
                                        color = Color(0xFF222222)
                                    )
                                },
                                onClick = {
                                    selectedType = option
                                    viewModel.onStatusSelected(option)
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedFilter,
                    fontSize = 18.sp,
                    color = Color(0xFF222222),
                    fontFamily = InterSemiBold,
                    fontWeight = FontWeight.SemiBold
                )

                Box {
                    Icon(
                        painter = painterResource(id = R.drawable.filter),
                        contentDescription = "Filter",
                        tint = Color(0xFF666666),
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { expandedFilterDropdown = true }
                    )

                    DropdownMenu(
                        expanded = expandedFilterDropdown,
                        onDismissRequest = { expandedFilterDropdown = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        filterOptions.forEach { option ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = option,
                                        fontFamily = InterMedium,
                                        color = Color(0xFF222222)
                                    )
                                },
                                onClick = {
                                    selectedFilter = option
                                    expandedFilterDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                if (displayedTransactions.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No transactions found.",
                                color = Color.Gray,
                                fontFamily = InterRegular,
                                fontSize = 14.sp
                            )
                        }
                    }
                } else {
                    itemsIndexed(displayedTransactions) { index, trx ->
                        val isCurrentlySelected = index == selectedItemIndex

                        WalletTransactionItem(
                            data = trx,
                            isSelected = isCurrentlySelected,
                            InterSemiBold = InterSemiBold,
                            InterMedium = InterMedium,
                            InterRegular = InterRegular,
                            onClick = {
                                if (selectedItemIndex == null) {
                                    selectedItemIndex = index
                                    coroutineScope.launch {
                                        delay(150)
                                        onNavigateToDetailTransaction(trx.id)
                                        delay(300)
                                        selectedItemIndex = null
                                    }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(90.dp))
                }
            }
        }
    }
}