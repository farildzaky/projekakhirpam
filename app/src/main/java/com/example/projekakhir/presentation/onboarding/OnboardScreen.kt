package com.example.projekakhir.presentation.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.projekakhir.R

@Composable
fun OnBoardingScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val InterBold = FontFamily(Font(R.font.inter_bold))
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))

    Box(modifier = modifier.fillMaxSize()) {

        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            drawRect(color = Color(0xFFEEF8F7))

            val path = Path().apply {
                moveTo(0f, height)
                lineTo(width, height)
                lineTo(width, height * 0.65f)
                lineTo(0f, height * 0.60f)
                close()
            }
            drawPath(path = path, color = Color.White)
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerOffset = Offset(size.width / 2, size.height / 2)

            val strokeColor = Color.White
            val strokeWidth = 4f

            drawCircle(
                color = strokeColor,
                radius = size.width * 0.35f,
                center = centerOffset,
                style = Stroke(width = strokeWidth)
            )

            drawCircle(
                color = strokeColor,
                radius = size.width * 0.48f,
                center = centerOffset,
                style = Stroke(width = strokeWidth)
            )

            drawCircle(
                color = strokeColor,
                radius = size.width * 0.61f,
                center = centerOffset,
                style = Stroke(width = strokeWidth)
            )

            drawCircle(
                color = strokeColor,
                radius = size.width * 0.74f,
                center = centerOffset,
                style = Stroke(width = strokeWidth)
            )

            drawCircle(
                color = strokeColor,
                radius = size.width * 0.87f,
                center = centerOffset,
                style = Stroke(width = strokeWidth)
            )
            drawCircle(
                color = strokeColor,
                radius = size.width * 1f,
                center = centerOffset,
                style = Stroke(width = strokeWidth)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.2f),
                contentAlignment = Alignment.Center
            ) {

                Image(
                    painter = painterResource(id = R.drawable.circus),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().offset(y = 50.dp),
                    contentScale = ContentScale.Fit
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.8f)
                    .padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Spend Smarter\nSave More",
                    color = Color(0xFF438883),
                    fontSize = 36.sp,
                    fontFamily = InterBold,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp,
                    letterSpacing = (-0.02).em
                )

                Spacer(modifier = Modifier.height(30.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .shadow(
                            elevation = 10.dp,
                            shape = RoundedCornerShape(30.dp))
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF63B5AF),
                                    Color(0xFF438883)
                                )
                            )
                        )
                        .clickable { onNavigateToRegister() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Get Started",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontFamily = InterSemiBold,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row {
                    Text(
                        text = "Already have an account? ",
                        color = Color(0xFF444444),
                        fontSize = 14.sp,
                        fontFamily = InterRegular,
                        fontWeight = FontWeight.Normal
                    )
                    Text(
                        text = "Log in",
                        color = Color(0xFF438883),
                        fontSize = 14.sp,
                        fontFamily = InterMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable { onNavigateToLogin() }
                    )
                }
            }
        }
    }
}