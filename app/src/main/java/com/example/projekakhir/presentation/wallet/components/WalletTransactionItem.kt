package com.example.projekakhir.presentation.wallet.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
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
import coil.compose.rememberAsyncImagePainter
import com.example.projekakhir.domain.model.TransactionData


@Composable
fun WalletTransactionItem(
    data: TransactionData,
    isSelected: Boolean = false,
    InterSemiBold: FontFamily,
    InterMedium: FontFamily,
    InterRegular: FontFamily,
    modifier: Modifier = Modifier,
    onClick: () -> Unit

) {
    val backgroundColor = if (isSelected) Color(0xFF438883) else Color.White
    val titleColor = if (isSelected) Color.White else Color(0xFF222222)
    val dateColor = if (isSelected) Color(0xFFD0EBE7) else Color(0xFF666666)

    val defaultAmountColor = if (data.isIncome) Color(0xFF438883) else Color(0xFFE57373)
    val amountColor = if (isSelected) Color.White else defaultAmountColor

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color.LightGray,
                ambientColor = Color.LightGray
            )
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF4F6F6)),
                contentAlignment = Alignment.Center
            ) {
                val painter = if (data.iconUrl != null) {
                    rememberAsyncImagePainter(model = data.iconUrl)
                } else {
                    painterResource(id = data.iconId)
                }

                Image(
                    painter = painter,
                    contentDescription = data.categoryName,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = data.categoryName,
                    fontSize = 16.sp,
                    color = titleColor,
                    fontFamily = InterMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = data.date,
                    fontSize = 13.sp,
                    color = dateColor,
                    fontFamily = InterRegular,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Text(
            text = data.amount,
            fontSize = 16.sp,
            color = amountColor,
            fontFamily = InterSemiBold,
            fontWeight = FontWeight.SemiBold
        )
    }
}