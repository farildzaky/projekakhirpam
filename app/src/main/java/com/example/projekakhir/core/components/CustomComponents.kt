package com.example.projekakhir.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp



@Composable
fun CurvedHeaderBackground(
    modifier: Modifier = Modifier,
    height: Dp = 280.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val CurvedBottomShape = GenericShape { size, _ ->
        val curveDepth = 120f
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, size.height - curveDepth)
        quadraticTo(
            x1 = size.width / 2f, y1 = size.height + (curveDepth / 2f),
            x2 = 0f, y2 = size.height - curveDepth
        )
        close()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CurvedBottomShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF429690),
                        Color(0xFF2A7C76)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.1f),
                radius = 120.dp.toPx(),
                center = Offset(x = size.width, y = 0f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = 80.dp.toPx(),
                center = Offset(x = size.width * 0.8f, y = size.height * 0.6f)
            )
        }

        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: @Composable (() -> Unit)? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color.LightGray, fontFamily = fontFamily) },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        visualTransformation = visualTransformation,
        trailingIcon = trailingIcon,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF438883),
            unfocusedBorderColor = Color(0xFFE0E0E0),
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        ),
        singleLine = true
    )
}