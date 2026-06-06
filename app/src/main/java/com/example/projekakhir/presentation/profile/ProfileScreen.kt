package com.example.projekakhir.presentation.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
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
import com.example.projekakhir.core.components.CustomBottomNavBar
import com.example.projekakhir.core.utils.uriToByteArray

@Composable
fun ProfileScreen(
    onNavigateToHome: () -> Unit,
    onNavigateToWallet: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val InterSemiBold = FontFamily(Font(R.font.inter_semibold))
    val InterMedium = FontFamily(Font(R.font.inter_medium))
    val InterRegular = FontFamily(Font(R.font.inter_regular))

    val profileState by viewModel.profileState.collectAsState()
    val fullNameFromDb by viewModel.fullName.collectAsState()
    val avatarUrlFromDb by viewModel.avatarUrl.collectAsState()

    var nameInput by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }
    var tempName by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    LaunchedEffect(fullNameFromDb) {
        if (fullNameFromDb.isNotEmpty()) {
            nameInput = fullNameFromDb
            tempName = fullNameFromDb
        }
    }

    LaunchedEffect(profileState) {
        if (profileState is ProfileState.UpdateSuccess) {
            isEditing = false
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) imageUri = uri }
    )

    val scrollState = rememberScrollState()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            CustomBottomNavBar(
                currentRoute = "profile",
                onNavigate = { route ->
                    when (route) {
                        "home" -> onNavigateToHome()
                        "wallet" -> onNavigateToWallet()
                        "add_transaction" -> onNavigateToAddTransaction()
                    }
                }
            )
        },
        containerColor = Color.White
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            CurvedHeaderBackground(height = 240.dp) {}

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(scrollState)
                    .padding(bottom = innerPadding.calculateBottomPadding() + 40.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(180.dp))

                // Avatar
                Box(contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .shadow(elevation = 8.dp, shape = CircleShape)
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        val painter = when {
                            imageUri != null -> rememberAsyncImagePainter(model = imageUri)
                            avatarUrlFromDb != null -> rememberAsyncImagePainter(model = avatarUrlFromDb)
                            else -> painterResource(id = R.drawable.regis)
                        }
                        Image(
                            painter = painter,
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize().clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }

                    if (isEditing) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF438883))
                                .clickable {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = Color.White, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Nama di atas berubah sesuai input
                Text(
                    text = nameInput.ifEmpty { "Nama Belum Diisi" },
                    fontSize = 20.sp,
                    color = Color(0xFF222222),
                    fontFamily = InterSemiBold,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(40.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                ) {
                    // NAME field
                    Text("NAME", fontSize = 13.sp, color = Color.Gray, fontFamily = InterSemiBold, modifier = Modifier.padding(bottom = 8.dp))
                    OutlinedTextField(
                        value = tempName,
                        onValueChange = { tempName = it },
                        readOnly = !isEditing,
                        textStyle = androidx.compose.ui.text.TextStyle(
                            fontFamily = InterMedium,
                            fontSize = 15.sp,
                            color = Color(0xFF222222)
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF438883),
                            unfocusedBorderColor = Color(0xFF438883),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        singleLine = true
                    )


                    Spacer(modifier = Modifier.height(40.dp))

                    if (profileState is ProfileState.Error) {
                        Text(
                            text = (profileState as ProfileState.Error).message,
                            color = Color.Red,
                            fontSize = 13.sp,
                            fontFamily = InterRegular,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Tombol Update/Save
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .border(1.5.dp, Color(0xFF438883), RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .background(Color.White)
                            .clickable {
                                if (isEditing) {
                                    nameInput = tempName
                                    val avatarBytes = imageUri?.let { uriToByteArray(context, it) }
                                    viewModel.updateProfile(tempName, avatarBytes)
                                } else {
                                    tempName = nameInput
                                    isEditing = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (profileState) {
                            is ProfileState.Loading -> CircularProgressIndicator(color = Color(0xFF438883), modifier = Modifier.size(24.dp))
                            else -> Text(
                                text = if (isEditing) "Save" else "Update",
                                color = Color(0xFF438883),
                                fontSize = 18.sp,
                                fontFamily = InterSemiBold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Header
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
                    text = "Profile",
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
    }
}