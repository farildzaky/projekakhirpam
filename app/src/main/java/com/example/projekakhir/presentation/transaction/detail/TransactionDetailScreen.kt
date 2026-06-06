package com.example.projekakhir.presentation.transaction.detail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.projekakhir.R
import com.example.projekakhir.core.components.CurvedHeaderBackground

@Composable
fun TransactionDetailScreen(
    transactionId: String,           // ✅ terima ID dari navigasi
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TransactionViewModel = viewModel()
) {
    val InterBold = FontFamily(Font(R.font.inter_bold))
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))

    // ✅ Fetch data saat screen dibuka
    LaunchedEffect(transactionId) {
        viewModel.fetchTransactionById(transactionId)
    }

    val state by viewModel.state.collectAsState()
    val transaction by viewModel.detailTransaction.collectAsState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            CurvedHeaderBackground(height = 240.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.chevron_left),
                        contentDescription = "Back",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp).clickable { onNavigateBack() }
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = "Transaction Details",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = InterSemiBold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.width(44.dp))
                }
            }

            Box(
                modifier = Modifier
                    .padding(top = 120.dp)
                    .fillMaxSize()
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(Color.White)
            ) {
                when (state) {
                    is DetailTransactionState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF438883))
                        }
                    }
                    is DetailTransactionState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = (state as DetailTransactionState.Error).message,
                                color = Color.Red,
                                fontFamily = InterRegular
                            )
                        }
                    }
                    is DetailTransactionState.Success -> {
                        transaction?.let { trx ->
                            val isIncome = trx.status == "income"
                            val statusColor = if (isIncome) Color(0xFF438883) else Color(0xFFE57373)
                            val statusBgColor = if (isIncome) Color(0xFFE8F5F3) else Color(0xFFFFEBEE)
                            val displayTime = trx.transactionTime.take(5) // ✅ HH:mm tanpa detik

                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp)
                                    .padding(
                                        top = 32.dp,
                                        bottom = innerPadding.calculateBottomPadding() + 32.dp
                                    ),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Icon
                                Box(
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF4F6F6)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val iconPainter = if (trx.merchants?.logoUrl != null) {
                                        rememberAsyncImagePainter(model = trx.merchants.logoUrl)
                                    } else {
                                        painterResource(id = R.drawable.regis)
                                    }
                                    Image(
                                        painter = iconPainter,
                                        contentDescription = trx.name,
                                        modifier = Modifier.size(48.dp),
                                        contentScale = ContentScale.Crop
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Status badge
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(statusBgColor)
                                        .padding(horizontal = 16.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = trx.status.replaceFirstChar { it.uppercase() },
                                        color = statusColor,
                                        fontSize = 14.sp,
                                        fontFamily = InterMedium
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Amount
                                Text(
                                    text = "$ ${String.format("%.2f", trx.amount)}",
                                    color = Color(0xFF222222),
                                    fontSize = 32.sp,
                                    fontFamily = InterBold,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(40.dp))

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    Text(
                                        text = "Transaction details",
                                        color = Color(0xFF222222),
                                        fontSize = 18.sp,
                                        fontFamily = InterSemiBold,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    DetailRow(
                                        label = "Status",
                                        value = trx.status.replaceFirstChar { it.uppercase() },
                                        isValueGreen = isIncome,
                                        InterRegular = InterRegular,
                                        InterMedium = InterMedium
                                    )
                                    DetailRow(
                                        label = "Name",
                                        value = trx.name,
                                        InterRegular = InterRegular,
                                        InterMedium = InterMedium
                                    )
                                    DetailRow(
                                        label = "Time",
                                        value = displayTime, // ✅ HH:mm
                                        InterRegular = InterRegular,
                                        InterMedium = InterMedium
                                    )
                                    DetailRow(
                                        label = "Date",
                                        value = trx.transactionDate,
                                        InterRegular = InterRegular,
                                        InterMedium = InterMedium
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)

                                    Spacer(modifier = Modifier.height(24.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Total",
                                            fontSize = 16.sp,
                                            color = Color(0xFF666666),
                                            fontFamily = InterMedium
                                        )
                                        Text(
                                            text = "$ ${String.format("%.2f", trx.amount)}",
                                            fontSize = 16.sp,
                                            color = Color(0xFF222222),
                                            fontFamily = InterSemiBold,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailRow(
    label: String,
    value: String,
    isValueGreen: Boolean = false,
    InterRegular: FontFamily,
    InterMedium: FontFamily
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 15.sp, color = Color(0xFF666666), fontFamily = InterRegular)
        Text(
            text = value,
            fontSize = 15.sp,
            color = if (isValueGreen) Color(0xFF438883) else Color(0xFF222222),
            fontFamily = InterMedium,
            fontWeight = FontWeight.Medium
        )
    }
}