package com.example.projekakhir.presentation.home.components

import android.R.attr.right
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projekakhir.R

@Composable
fun BalanceCard(
    totalBalance: String,
    income: String,
    expense: String,
    InterBold: FontFamily,
    InterSemiBold: FontFamily,
    InterRegular: FontFamily,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .shadow(elevation = 40.dp, ambientColor = Color(0xFF000000), spotColor = Color(0xFF000000))
            .clip(RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2F7E79)) // Hijau Tua
    ) {
        Column(
            modifier = Modifier.padding(24.dp)
        ) {
            Text(
                text = "Total Balance",
                color = Color.White,
                fontSize = 16.sp,
                fontFamily = InterSemiBold,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = totalBalance,
                color = Color.White,
                fontSize = 30.sp,
                fontFamily = InterBold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BalanceInfoItem(
                    iconId = R.drawable.arrow_down,
                    title = "Income",
                    amount = income,
                    InterRegular = InterRegular,
                    InterMedium = InterSemiBold
                )
                BalanceInfoItem(
                    iconId = R.drawable.arrow_up,
                    title = "Expenses",
                    amount = expense,
                    InterRegular = InterRegular,
                    InterMedium = InterSemiBold
                )
            }
        }
    }
}

@Composable
fun BalanceInfoItem(
    iconId: Int,
    title: String,
    amount: String,
    InterRegular: FontFamily,
    InterMedium: FontFamily,
) {
    Column(
        modifier = Modifier.width(110.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconId),
                    contentDescription = title,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = title,
                color = Color(0xFFD0EBE7),
                fontSize = 14.sp,
                fontFamily = InterRegular
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = amount,
                color = Color.White,
                fontSize = 20.sp,
                fontFamily = InterMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}