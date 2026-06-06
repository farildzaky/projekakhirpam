package com.example.projekakhir.core.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter

@Composable
fun TransactionItem(
    iconId: Int,
    iconUrl: String? = null,
    categoryName: String,
    date: String,
    amount: String,
    isIncome: Boolean,
    InterMedium: FontFamily,
    InterSemiBold : FontFamily,
    InterRegular: FontFamily,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable { /* Nanti diarahkan ke detail */ }
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF4F6F6)),
                contentAlignment = Alignment.Center
            ) {
                val painter = if (iconUrl != null) {
                    rememberAsyncImagePainter(model = iconUrl)
                } else {
                    painterResource(id = iconId)
                }

                Image(
                    painter = painter,
                    contentDescription = categoryName,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = categoryName,
                    fontSize = 16.sp,
                    color = Color(0xFF222222),
                    fontFamily = InterMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = date,
                    fontSize = 13.sp,
                    color = Color.Gray,
                    fontFamily = InterRegular,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        Text(
            text = amount,
            fontSize = 16.sp,
            color = if (isIncome) Color(0xFF25A969) else Color(0xFFF95B51),
            fontFamily = InterSemiBold,
            fontWeight = FontWeight.SemiBold
        )
    }
}