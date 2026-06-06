package com.example.projekakhir.core.components

import androidx.compose.foundation.Image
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
import androidx.compose.ui.unit.dp
import com.example.projekakhir.R

@Composable
fun CustomBottomNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp),
                ambientColor = Color.Gray,
                spotColor = Color.Gray
            )
            .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
            .background(Color.White)
    ) {
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 0.dp,
            modifier = Modifier
                .height(90.dp)
                .padding(horizontal = 8.dp)
        ) {

            val isHomeSelected = currentRoute == "home"
            NavigationBarItem(
                selected = isHomeSelected,
                onClick = { onNavigate("home") },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isHomeSelected) Color(0xFFE8F5F3) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.home),
                            contentDescription = "Home",
                            modifier = Modifier.size(30.dp),
                            tint = if (isHomeSelected) Color(0xFF438883) else Color(0xFF90A4AE)
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )

            val isWalletSelected = currentRoute == "wallet"
            NavigationBarItem(
                selected = isWalletSelected,
                onClick = { onNavigate("wallet") },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isWalletSelected) Color(0xFFE8F5F3) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.wallet),
                            contentDescription = "Wallet",
                            modifier = Modifier.size(30.dp),
                            tint = if (isWalletSelected) Color(0xFF438883) else Color(0xFF90A4AE)
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )

            val isProfileSelected = currentRoute == "profile"
            NavigationBarItem(
                selected = isProfileSelected,
                onClick = { onNavigate("profile") },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (isProfileSelected) Color(0xFFE8F5F3) else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.user),
                            contentDescription = "Profile",
                            modifier = Modifier.size(30.dp),
                            tint = if (isProfileSelected) Color(0xFF438883) else Color(0xFF90A4AE)
                        )
                    }
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )

            NavigationBarItem(
                selected = false,
                onClick = { onNavigate("add_transaction") },
                icon = {
                    Image(
                        painter = painterResource(id = R.drawable.add),
                        contentDescription = "Add Transaction",
                        modifier = Modifier.size(48.dp)
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}