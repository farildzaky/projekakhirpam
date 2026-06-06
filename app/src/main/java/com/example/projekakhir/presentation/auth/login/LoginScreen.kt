package com.example.projekakhir.presentation.auth.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekakhir.R
import com.example.projekakhir.core.components.CurvedHeaderBackground

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onNavigateToHomePage: () -> Unit,
    onNavigateToRegister: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel = viewModel()
) {
    val InterBold = FontFamily(Font(R.font.inter_bold))
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp

    val loginState by viewModel.loginState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(loginState) {
        when (loginState) {
            is LoginState.Success -> {
                Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                viewModel.resetState()
                onNavigateToHomePage()
            }
            is LoginState.Error -> {
                val errorMessage = (loginState as LoginState.Error).message
                Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                CurvedHeaderBackground(height = 280.dp) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.2f))
                                .clickable { onNavigateBack() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.arrow_left),
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Welcome Back!",
                            color = Color.White,
                            fontSize = 28.sp,
                            fontFamily = InterBold,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.02).em
                        )

                        Text(
                            text = "Masuk untuk melanjutkan ke akunmu",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontFamily = InterRegular,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .padding(top = 200.dp)
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .heightIn(min = screenHeight - 200.dp)
                        .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                        .background(Color.White)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFFE8F5F3),
                                            Color(0xFFD0EBE7)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.lock),
                                contentDescription = "Lock Icon",
                                modifier = Modifier.size(60.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "EMAIL",
                                fontSize = 13.sp,
                                color = Color.Gray,
                                fontFamily = InterSemiBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                placeholder = { Text("nama@email.com", fontSize = 15.sp, color = Color.LightGray, fontFamily = InterRegular) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF438883),
                                    unfocusedBorderColor = Color(0xFFE0E0E0),
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "PASSWORD",
                                fontSize = 13.sp,
                                color = Color.Gray,
                                fontFamily = InterSemiBold,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                placeholder = { Text("masukkan password", fontSize = 15.sp, color = Color.LightGray, fontFamily = InterRegular) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            painter = painterResource(
                                                id = if (passwordVisible) R.drawable.eye_alt else R.drawable.eye_close
                                            ),
                                            contentDescription = "Toggle Password",
                                            modifier = Modifier.size(20.dp),
                                            tint = if (passwordVisible) Color(0xFF438883) else Color.Gray
                                        )
                                    }
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF438883),
                                    unfocusedBorderColor = Color(0xFFE0E0E0),
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent
                                ),
                                singleLine = true
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Lupa Password?",
                            color = Color(0xFF438883),
                            fontSize = 14.sp,
                            fontFamily = InterSemiBold,
                            modifier = Modifier
                                .align(Alignment.End)
                                .clickable {  }
                        )

                        Spacer(modifier = Modifier.height(40.dp))

                        // Tombol Login Diubah
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .shadow(elevation = 8.dp, shape = RoundedCornerShape(30.dp))
                                .clip(RoundedCornerShape(30.dp))
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(Color(0xFF63B5AF), Color(0xFF438883))
                                    )
                                )
                                .clickable(enabled = loginState !is LoginState.Loading) {
                                    if (email.isNotEmpty() && password.isNotEmpty()) {
                                        viewModel.login(email, password)
                                    } else {
                                        Toast.makeText(context, "Email dan Password tidak boleh kosong", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (loginState is LoginState.Loading) "Loading..." else "Log In",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontFamily = InterSemiBold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row {
                            Text(
                                text = "Belum punya akun? ",
                                color = Color(0xFF444444),
                                fontSize = 14.sp,
                                fontFamily = InterRegular
                            )
                            Text(
                                text = "Sign Up",
                                color = Color(0xFF438883),
                                fontSize = 14.sp,
                                fontFamily = InterMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.clickable { onNavigateToRegister() }
                            )
                        }

                        Spacer(modifier = Modifier.height(40.dp + innerPadding.calculateBottomPadding()))
                    }
                }
            }
        }
    }
}