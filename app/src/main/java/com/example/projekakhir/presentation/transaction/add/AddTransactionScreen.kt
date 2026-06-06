package com.example.projekakhir.presentation.transaction.add

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.projekakhir.R
import com.example.projekakhir.core.components.CurvedHeaderBackground
import com.example.projekakhir.core.components.CustomOutlinedTextField
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onNavigateBack: () -> Unit,
    onNavigateToWallet: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AddTransactionViewModel = viewModel()
) {
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))

    val displayDateFormat = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
    val dbDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(displayDateFormat.format(Date())) }
    var time by remember { mutableStateOf("00:00") }

    var expanded by remember { mutableStateOf(false) }
    var selectedStatus by remember { mutableStateOf("Income") }
    val statusOptions = listOf("Income", "Expense")

    // Merchant dropdown
    val merchants by viewModel.merchants.collectAsState()
    var expandedMerchant by remember { mutableStateOf(false) }
    var selectedMerchantId by remember { mutableStateOf<String?>(null) }
    var selectedMerchantName by remember { mutableStateOf("Select Merchant (Optional)") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )
    val timePickerState = rememberTimePickerState(
        initialHour = 0,
        initialMinute = 0,
        is24Hour = true
    )

    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> imageUri = uri }
    )

    val scrollState = rememberScrollState()
    val iconRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "DropdownIconRotation"
    )

    val state by viewModel.state.collectAsState()

    LaunchedEffect(state) {
        if (state is AddTransactionState.Success) {
            viewModel.resetState()
            onNavigateToWallet()
        }
    }

    // Date Picker Dialog
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showDatePicker = false
                    datePickerState.selectedDateMillis?.let { millis ->
                        date = displayDateFormat.format(Date(millis))
                    }
                }) { Text("OK", color = Color(0xFF438883)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = Color.White)
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = Color(0xFF438883),
                    todayDateBorderColor = Color(0xFF438883),
                    todayContentColor = Color(0xFF438883)
                )
            )
        }
    }

    // Time Picker Dialog
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    showTimePicker = false
                    val hour = timePickerState.hour.toString().padStart(2, '0')
                    val minute = timePickerState.minute.toString().padStart(2, '0')
                    time = "$hour:$minute"
                }) { Text("OK", color = Color(0xFF438883)) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            },
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = Color(0xFFF4F6F6),
                        selectorColor = Color(0xFF438883),
                        timeSelectorSelectedContainerColor = Color(0xFF438883),
                        timeSelectorSelectedContentColor = Color.White
                    )
                )
            },
            containerColor = Color.White
        )
    }

    @Suppress("UnusedMaterial3ScaffoldPaddingParameter")
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.White
    ) { _ ->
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
                        text = "Add Transaction",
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
                    .padding(top = 120.dp, start = 20.dp, end = 20.dp)
                    .fillMaxSize()
                    .shadow(elevation = 16.dp, shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .clip(RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))
                    .background(Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(scrollState)
                        .padding(horizontal = 24.dp)
                        .padding(top = 32.dp, bottom = 40.dp)
                ) {
                    // NAME
                    Text("NAME", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    CustomOutlinedTextField(value = name, onValueChange = { name = it }, placeholder = "Enter name", fontFamily = InterRegular)

                    Spacer(modifier = Modifier.height(20.dp))

                    // AMOUNT
                    Text("AMOUNT", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    CustomOutlinedTextField(
                        value = amount,
                        onValueChange = { amount = it },
                        placeholder = "$ 0.00",
                        fontFamily = InterSemiBold,
                        trailingIcon = {
                            Text(
                                text = "Clear",
                                color = Color(0xFF438883),
                                fontFamily = InterMedium,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(end = 16.dp).clickable { amount = "" }
                            )
                        }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // STATUS
                    Text("STATUS", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                        CustomOutlinedTextField(
                            value = selectedStatus,
                            onValueChange = {},
                            placeholder = "",
                            fontFamily = InterRegular,
                            modifier = Modifier.menuAnchor(),
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.chevron_down),
                                    contentDescription = "Dropdown",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp).rotate(iconRotation)
                                )
                            }
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier.background(Color.White).clip(RoundedCornerShape(8.dp))
                        ) {
                            statusOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option, fontFamily = InterMedium, color = Color(0xFF222222), fontSize = 15.sp) },
                                    onClick = { selectedStatus = option; expanded = false },
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // MERCHANT (opsional)
                    Text("MERCHANT", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    ExposedDropdownMenuBox(
                        expanded = expandedMerchant,
                        onExpandedChange = { expandedMerchant = !expandedMerchant }
                    ) {
                        CustomOutlinedTextField(
                            value = selectedMerchantName,
                            onValueChange = {},
                            placeholder = "Select Merchant (Optional)",
                            fontFamily = InterRegular,
                            modifier = Modifier.menuAnchor(),
                            trailingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.chevron_down),
                                    contentDescription = "Dropdown",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        )
                        ExposedDropdownMenu(
                            expanded = expandedMerchant,
                            onDismissRequest = { expandedMerchant = false },
                            modifier = Modifier.background(Color.White)
                        ) {
                            // Pilihan kosong (tidak pilih merchant)
                            DropdownMenuItem(
                                text = { Text("None", fontFamily = InterMedium, color = Color.Gray, fontSize = 15.sp) },
                                onClick = {
                                    selectedMerchantId = null
                                    selectedMerchantName = "Select Merchant (Optional)"
                                    expandedMerchant = false
                                }
                            )
                            merchants.forEach { merchant ->
                                DropdownMenuItem(
                                    text = { Text(merchant.name, fontFamily = InterMedium, color = Color(0xFF222222), fontSize = 15.sp) },
                                    onClick = {
                                        selectedMerchantId = merchant.id
                                        selectedMerchantName = merchant.name
                                        expandedMerchant = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // DATE
                    Text("DATE", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CustomOutlinedTextField(
                            value = date,
                            onValueChange = {},
                            placeholder = "Select Date",
                            fontFamily = InterRegular,
                            trailingIcon = {
                                Icon(painter = painterResource(id = R.drawable.icon_date), contentDescription = "Select Date", tint = Color.Gray, modifier = Modifier.size(20.dp))
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // TIME
                    Text("TIME", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    Box(modifier = Modifier.fillMaxWidth()) {
                        CustomOutlinedTextField(
                            value = time,
                            onValueChange = {},
                            placeholder = "Select Time",
                            fontFamily = InterRegular,
                            trailingIcon = {
                                Icon(painter = painterResource(id = R.drawable.icon_date), contentDescription = "Select Time", tint = Color.Gray, modifier = Modifier.size(20.dp))
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showTimePicker = true })
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // INVOICE
                    Text("INVOICE", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .drawBehind {
                                val strokeColor = if (imageUri != null) Color(0xFF438883) else Color(0xFFE0E0E0)
                                val strokeStyle = if (imageUri != null) Stroke(width = 4f) else Stroke(width = 4f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 20f), 0f))
                                drawRoundRect(color = strokeColor, style = strokeStyle, cornerRadius = CornerRadius(16.dp.toPx()))
                            }
                            .clickable { photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (imageUri != null) {
                                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF438883)), contentAlignment = Alignment.Center) {
                                    Text("✓", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Invoice Added!", color = Color(0xFF438883), fontSize = 14.sp, fontFamily = InterMedium)
                            } else {
                                Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color.Gray), contentAlignment = Alignment.Center) {
                                    Text("+", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text("Add Invoice", color = Color.Gray, fontSize = 14.sp, fontFamily = InterMedium)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (state is AddTransactionState.Error) {
                        Text(
                            text = (state as AddTransactionState.Error).message,
                            color = Color.Red,
                            fontSize = 13.sp,
                            fontFamily = InterRegular,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // TOMBOL SAVE
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .shadow(elevation = 8.dp, shape = RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .background(brush = Brush.verticalGradient(colors = listOf(Color(0xFF63B5AF), Color(0xFF438883))))
                            .clickable(enabled = state !is AddTransactionState.Loading) {
                                val parsedDate = try {
                                    val displayDate = displayDateFormat.parse(date)
                                    dbDateFormat.format(displayDate ?: Date())
                                } catch (e: Exception) {
                                    dbDateFormat.format(Date())
                                }
                                viewModel.addTransaction(
                                    name = name,
                                    amount = amount.toDoubleOrNull() ?: 0.0,
                                    status = selectedStatus.lowercase(),
                                    date = parsedDate,
                                    time = "$time:00", // ✅ tambah detik untuk DB
                                    invoiceUrl = null,
                                    merchantId = selectedMerchantId
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (state) {
                            is AddTransactionState.Loading -> {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                            }
                            else -> {
                                Text("Save", color = Color.White, fontSize = 18.sp, fontFamily = InterSemiBold, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}