# SCRIPT VIDEO — PENJELASAN IMPLEMENTASI PROJECT AKHIR
### Aplikasi Money Tracker — Android Jetpack Compose + Supabase

---

## DAFTAR ISI

1. [State Management dengan ViewModel](#1-state-management-dengan-viewmodel)
2. [Authentication — Register dan Login](#2-authentication--register-dan-login)
3. [Integrasi Database — Supabase PostgREST](#3-integrasi-database--supabase-postgrest)
4. [Implementasi CRUD](#4-implementasi-crud)
5. [Upload Gambar ke Supabase Storage](#5-upload-gambar-ke-supabase-storage)
6. [Panduan Layar](#panduan-layar)

---

---

# 1. STATE MANAGEMENT DENGAN VIEWMODEL

---

## File yang ditampilkan: `HomeViewModel.kt`

---

**NARASI:**

> "Saya ingin setiap halaman bisa menyimpan dan mengelola datanya sendiri secara terpisah dari tampilan.
> Untuk itu saya menggunakan `ViewModel` dari library `androidx.lifecycle`.
> Cara pakainya: buat class baru yang extend `ViewModel()`."

```kotlin
class HomeViewModel : ViewModel() {
```

---

> "Saya ingin data yang ada di ViewModel bisa didengarkan perubahannya oleh UI secara real-time.
> Untuk itu saya menggunakan `StateFlow` dari Kotlin Coroutines.
> Cara implementasinya: saya deklarasikan `MutableStateFlow` yang bisa diubah dari dalam ViewModel,
> lalu expose versi read-only-nya ke luar."

```kotlin
private val _fullName = MutableStateFlow("Pengguna")
val fullName: StateFlow<String> = _fullName

private val _balance = MutableStateFlow("$ 0.00")
val balance: StateFlow<String> = _balance

private val _transactions = MutableStateFlow<List<TransactionData>>(emptyList())
val transactions: StateFlow<List<TransactionData>> = _transactions
```

> "Yang underscore `_fullName` itu yang bisa ditulis nilainya dari dalam ViewModel,
> sedangkan `fullName` tanpa underscore itu yang diekspos ke luar — hanya bisa dibaca, tidak bisa
> diubah langsung dari luar ViewModel. Ini prinsip encapsulation."

---

> "Saya juga ingin UI bisa mengetahui kondisi loading, berhasil, atau gagal saat mengambil data.
> Untuk itu saya buat `sealed class HomeState`."

```kotlin
sealed class HomeState {
    object Loading : HomeState()
    object Success : HomeState()
    data class Error(val message: String) : HomeState()
}
```

> "Dengan sealed class, saat UI mengecek kondisi state, compiler Kotlin memaksa kita menangani
> semua kemungkinan — Loading, Success, Error. Tidak bisa ada kondisi yang terlewat."

---

> "Saya ingin semua pemanggilan ke database berjalan di background thread dan tidak memblokir UI.
> Untuk itu saya gunakan `viewModelScope.launch`."

```kotlin
fun fetchHomeData() {
    viewModelScope.launch {
        _homeState.value = HomeState.Loading
        try {
            val profileResult = repository.getUserProfile()
            val walletResult = repository.getUserWallet()
            // ... proses data
            _homeState.value = HomeState.Success
        } catch (e: Exception) {
            _homeState.value = HomeState.Error(e.localizedMessage ?: "Terjadi kesalahan")
        }
    }
}
```

> "`viewModelScope` adalah coroutine scope yang otomatis berhenti saat ViewModel dihancurkan.
> Jadi tidak ada proses yang terus berjalan di background saat user sudah keluar dari halaman."

---

## File yang ditampilkan: `HomeScreen.kt`

---

> "Di sisi UI, saya ingin tampilan otomatis berubah setiap kali data di ViewModel berubah.
> Caranya dengan `collectAsState()` di dalam fungsi Composable."

```kotlin
val homeState by viewModel.homeState.collectAsState()
val fullName by viewModel.fullName.collectAsState()
val balance by viewModel.balance.collectAsState()
val transactionList by viewModel.transactions.collectAsState()
```

> "Setiap kali nilai StateFlow berubah di ViewModel, Compose otomatis menggambar ulang
> bagian UI yang menggunakan nilai tersebut."

---

> "Lalu di bagian tampilan, saya cek kondisi state dan tampilkan UI yang sesuai:"

```kotlin
if (homeState is HomeState.Loading) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Color(0xFF438883))
    }
} else if (transactionList.isEmpty()) {
    Box(contentAlignment = Alignment.Center) {
        Text("Belum ada transaksi.", color = Color.Gray)
    }
} else {
    LazyColumn {
        items(transactionList) { trx ->
            TransactionItem(...)
        }
    }
}
```

> "Saat data masih diambil dari Supabase, tampil loading spinner.
> Saat data kosong, tampil teks kosong.
> Saat data ada, tampil list transaksi di LazyColumn."

---

> "ViewModel di-inject ke Composable dengan cara paling sederhana:
> cukup tulis sebagai parameter fungsi dengan nilai default `viewModel()`."

```kotlin
@Composable
fun HomeScreen(
    onNavigateToWallet: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()   // <-- inject di sini
)
```

> "Library `lifecycle-viewmodel-compose` yang mengurus pembuatan dan penyimpanan instance-nya secara otomatis."

---

---

# 2. AUTHENTICATION — REGISTER DAN LOGIN

---

## File yang ditampilkan: `SupabaseClient.kt`

---

> "Saya ingin aplikasi terhubung ke Supabase sebagai backend.
> Untuk itu saya buat satu object `SupabaseClient` yang berisi konfigurasi koneksi.
> Saya pakai `object` bukan `class` supaya hanya ada satu instance koneksi selama
> aplikasi berjalan — ini disebut singleton pattern."

```kotlin
object SupabaseClient {
    private const val SUPABASE_URL = "https://wffgdtlrrttuzmfpxbrd.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGci..."

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)       // untuk login & register
        install(Postgrest)  // untuk operasi database
        install(Storage)    // untuk upload file
    }
}
```

> "Di dalam `createSupabaseClient`, saya install tiga modul.
> `Auth` untuk fitur login dan register,
> `Postgrest` untuk baca tulis database PostgreSQL,
> dan `Storage` untuk upload file gambar.
> Setiap modul diaktifkan dengan fungsi `install()`."

---

## File yang ditampilkan: `AuthRepository.kt`

---

> "Saya ingin semua operasi autentikasi dikumpulkan di satu tempat agar terstruktur.
> Untuk itu saya buat class `AuthRepository`.
>
> Untuk REGISTER, saya ingin tiga hal terjadi sekaligus saat user mendaftar:
> akun dibuat di sistem Auth, data profil disimpan ke tabel profiles,
> dan wallet dengan saldo awal 0 dibuat otomatis.
> Implementasinya dalam satu fungsi `register()`:"

```kotlin
suspend fun register(emailInput: String, passwordInput: String, fullName: String): Result<Unit> {
    return try {

        // LANGKAH 1: Daftarkan akun ke Supabase Auth
        SupabaseClient.client.auth.signUpWith(Email) {
            email = emailInput
            password = passwordInput
        }

        // LANGKAH 2: Ambil userId yang baru saja dibuat
        val userId = SupabaseClient.client.auth.currentUserOrNull()?.id
            ?: throw Exception("Gagal mendapatkan User ID setelah registrasi")

        // LANGKAH 3: Insert data profil ke tabel profiles
        val profile = ProfileRequest(id = userId, fullName = fullName)
        SupabaseClient.client.postgrest["profiles"].insert(profile)

        // LANGKAH 4: Buat wallet dengan saldo awal 0
        val initialWallet = InitialWallet(user_id = userId)
        SupabaseClient.client.postgrest["wallets"].insert(initialWallet)

        Result.success(Unit)

    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "Fungsi ini `suspend` karena melakukan operasi jaringan — harus dipanggil dari dalam coroutine.
> Seluruh proses dibungkus `try-catch`: kalau ada satu langkah yang gagal,
> misalnya email sudah terdaftar, exception ditangkap dan dikembalikan sebagai `Result.failure`.
> Kalau semua berhasil, return `Result.success`."

---

> "Untuk LOGIN, lebih sederhana. Hanya satu baris panggilan ke Supabase Auth:"

```kotlin
suspend fun login(emailInput: String, passwordInput: String): Result<Unit> {
    return try {
        SupabaseClient.client.auth.signInWith(Email) {
            email = emailInput
            password = passwordInput
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "Supabase yang mengurus verifikasi email dan password,
> serta menyimpan session token secara otomatis di device."

---

## File yang ditampilkan: `LoginViewModel.kt`

---

> "Saya ingin UI bisa tahu apakah sedang loading, berhasil login, atau gagal.
> Untuk itu di `LoginViewModel` saya punya `sealed class LoginState`
> dan fungsi `login()` yang mengubah state tersebut:"

```kotlin
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

fun login(email: String, password: String) {
    viewModelScope.launch {
        _loginState.value = LoginState.Loading          // tampilkan loading

        val result = repository.login(email, password)

        if (result.isSuccess) {
            _loginState.value = LoginState.Success      // navigasi ke home
        } else {
            val errorMsg = result.exceptionOrNull()?.localizedMessage ?: "Email atau password salah"
            _loginState.value = LoginState.Error(errorMsg)  // tampilkan error
        }
    }
}
```

---

## File yang ditampilkan: `LoginScreen.kt`

---

> "Di `LoginScreen`, saya ingin navigasi ke Home kalau login berhasil,
> atau tampilkan Toast kalau gagal.
> Untuk itu saya pakai `LaunchedEffect` yang mendengarkan perubahan `loginState`:"

```kotlin
LaunchedEffect(loginState) {
    when (loginState) {
        is LoginState.Success -> {
            Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()
            viewModel.resetState()
            onNavigateToHomePage()   // navigasi ke home
        }
        is LoginState.Error -> {
            val errorMessage = (loginState as LoginState.Error).message
            Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
            viewModel.resetState()
        }
        else -> {}
    }
}
```

> "`LaunchedEffect(loginState)` artinya blok ini dijalankan ulang setiap kali nilai
> `loginState` berubah.
>
> Di `MainActivity.kt`, setelah login berhasil navigasi ke home menggunakan `popUpTo`
> agar halaman login dihapus dari back stack:"

```kotlin
composable("login") {
    LoginScreen(
        onNavigateToHomePage = {
            navController.navigate("home") {
                popUpTo("login") { inclusive = true }  // hapus login dari stack
            }
        },
        ...
    )
}
```

> "Dengan `popUpTo("login") { inclusive = true }`,
> user tidak bisa tekan tombol Back dan kembali ke halaman login setelah berhasil masuk."

---

---

# 3. INTEGRASI DATABASE — SUPABASE POSTGREST

---

## File yang ditampilkan: `HomeModels.kt`

---

> "Saya ingin data dari database bisa otomatis dikonversi menjadi object Kotlin.
> Untuk itu setiap data class yang mewakili tabel database saya beri anotasi `@Serializable`
> dari library Kotlin Serialization."

```kotlin
@Serializable
data class ProfileResponse(
    val id: String,
    @SerialName("full_name") val fullName: String,     // kolom: full_name
    @SerialName("avatar_url") val avatarUrl: String? = null  // kolom: avatar_url
)
```

> "`@SerialName("full_name")` artinya property `fullName` di Kotlin
> dipetakan ke kolom bernama `full_name` di database.
> Database menggunakan snake_case, Kotlin menggunakan camelCase,
> jadi anotasi ini yang menjembatani keduanya."

---

> "Untuk data transaksi yang punya relasi ke tabel merchants, saya buat dua data class:"

```kotlin
@Serializable
data class TransactionModel(
    val id: String? = null,
    @SerialName("wallet_id") val walletId: String,
    @SerialName("merchant_id") val merchantId: String? = null,
    val name: String = "",
    val amount: Double,
    val status: String = "",
    @SerialName("transaction_date") val transactionDate: String = "",
    @SerialName("transaction_time") val transactionTime: String = "00:00:00",
    @SerialName("invoice_url") val invoiceUrl: String? = null,
    val merchants: MerchantEmbed? = null   // <-- data dari tabel merchants (hasil JOIN)
)

@Serializable
data class MerchantEmbed(
    val name: String? = null,
    @SerialName("logo_url") val logoUrl: String? = null
)
```

> "Field `merchants` bertipe `MerchantEmbed?` adalah yang menampung data JOIN dari tabel merchants.
> Nilainya bisa null kalau transaksi tidak punya merchant."

---

## File yang ditampilkan: `HomeRepository.kt`

---

> "Saya ingin membaca data profil user dari database berdasarkan user yang sedang login.
> Implementasinya menggunakan `postgrest` dari Supabase client:"

```kotlin
suspend fun getUserProfile(): Result<ProfileResponse> {
    return try {
        val userId = getCurrentUserId()  // ambil ID user yang sedang login

        val profile = SupabaseClient.client.postgrest["profiles"]
            .select(columns = Columns.ALL) {     // SELECT *
                filter { eq("id", userId) }      // WHERE id = userId
            }.decodeSingle<ProfileResponse>()    // decode JSON → ProfileResponse

        Result.success(profile)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "`postgrest["profiles"]` artinya akses tabel bernama `profiles`.
> `.select(Columns.ALL)` artinya ambil semua kolom.
> `.filter { eq("id", userId) }` artinya filter baris yang id-nya sama dengan userId.
> `.decodeSingle<ProfileResponse>()` mengonversi JSON response menjadi object Kotlin."

---

> "Saya ingin mengambil data transaksi sekaligus nama dan logo merchant-nya dalam satu query.
> Untuk itu saya pakai `Columns.raw()` dengan sintaks JOIN milik PostgREST:"

```kotlin
suspend fun getRecentTransactions(): Result<List<TransactionModel>> {
    return try {
        val userId = getCurrentUserId()

        // Cari wallet milik user ini
        val wallet = SupabaseClient.client.postgrest["wallets"]
            .select { filter { eq("user_id", userId) } }
            .decodeSingle<Wallet>()

        val walletId = wallet.id ?: throw Exception("Wallet ID tidak ditemukan")

        // Ambil 10 transaksi terbaru + data merchant-nya
        val transactions = SupabaseClient.client.postgrest["transactions"]
            .select(columns = Columns.raw("*, merchants(name, logo_url)")) {
                filter { eq("wallet_id", walletId) }
                order("transaction_date", order = Order.DESCENDING)
                limit(10)
            }.decodeList<TransactionModel>()

        Result.success(transactions)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "`merchants(name, logo_url)` adalah sintaks PostgREST untuk mengambil kolom dari tabel relasi.
> Hasilnya masuk ke field `merchants` di `TransactionModel` yang bertipe `MerchantEmbed?`.
> Dengan satu query ini, saya dapat data transaksi sekaligus data merchant tanpa dua request terpisah."

---

---

# 4. IMPLEMENTASI CRUD

---

## CREATE — File: `HomeRepository.kt` fungsi `addTransaction()`

---

> "Saya ingin menyimpan transaksi baru ke database sekaligus
> mengupdate saldo wallet secara otomatis.
> Implementasi operasi INSERT:"

```kotlin
suspend fun addTransaction(
    nameInput: String,
    amountInput: Double,
    statusInput: String,
    transactionDateInput: String,
    timeInput: String = "00:00:00",
    invoiceUrlInput: String? = null,
    merchantIdInput: String? = null
): Result<Unit> {
    return try {
        val userId = getCurrentUserId()

        // Ambil wallet milik user
        val wallet = SupabaseClient.client.postgrest["wallets"]
            .select { filter { eq("user_id", userId) } }
            .decodeSingle<Wallet>()
        val walletId = wallet.id ?: throw Exception("Wallet ID tidak ditemukan")

        // INSERT transaksi baru ke tabel transactions
        val transaction = TransactionRequest(
            walletId = walletId,
            name = nameInput,
            amount = amountInput,
            status = statusInput,
            transactionDate = transactionDateInput,
            transactionTime = timeInput,
            invoiceUrl = invoiceUrlInput,
            merchantId = merchantIdInput
        )
        SupabaseClient.client.postgrest["transactions"].insert(transaction)

        // UPDATE saldo wallet secara otomatis
        val currentWallet = SupabaseClient.client.postgrest["wallets"]
            .select { filter { eq("id", walletId) } }
            .decodeSingle<Wallet>()

        val newBalance = if (statusInput == "income") {
            currentWallet.balance + amountInput   // income: saldo bertambah
        } else {
            currentWallet.balance - amountInput   // expense: saldo berkurang
        }

        SupabaseClient.client.postgrest["wallets"]
            .update({ set("balance", newBalance) }) {
                filter { eq("id", walletId) }
            }

        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "`.insert(transaction)` menyimpan satu baris baru ke tabel `transactions`.
> `TransactionRequest` adalah data class `@Serializable` yang otomatis dikonversi ke JSON oleh SDK.
>
> Setelah insert, saldo wallet langsung diupdate:
> kalau income saldo ditambah, kalau expense saldo dikurang.
> Ini memastikan saldo di tabel `wallets` selalu sinkron dengan history transaksi."

---

## READ — File: `HomeRepository.kt`

---

> "Saya punya tiga operasi READ. Pertama membaca semua transaksi untuk halaman Wallet:"

```kotlin
suspend fun getAllTransactions(): Result<List<TransactionModel>> {
    return try {
        val userId = getCurrentUserId()
        val wallet = SupabaseClient.client.postgrest["wallets"]
            .select { filter { eq("user_id", userId) } }
            .decodeSingle<Wallet>()
        val walletId = wallet.id ?: throw Exception("Wallet ID tidak ditemukan")

        val transactions = SupabaseClient.client.postgrest["transactions"]
            .select(columns = Columns.raw("*, merchants(name, logo_url)")) {
                filter { eq("wallet_id", walletId) }
                order("transaction_date", order = Order.DESCENDING)
            }.decodeList<TransactionModel>()   // decode JSON → List<TransactionModel>

        Result.success(transactions)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "Kedua membaca satu transaksi berdasarkan ID untuk halaman detail:"

```kotlin
suspend fun getDetailTransactions(transactionId: String): Result<TransactionModel> {
    return try {
        val transaction = SupabaseClient.client.postgrest["transactions"]
            .select { filter { eq("id", transactionId) } }
            .decodeSingle<TransactionModel>()   // decode JSON → TransactionModel
        Result.success(transaction)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "`.decodeSingle<>()` untuk mengambil satu baris, `.decodeList<>()` untuk mengambil banyak baris.
> TransactionID dikirim dari halaman Wallet saat user klik salah satu item transaksi:"

```kotlin
// di WalletScreen.kt
onNavigateToDetailTransaction(trx.id)

// di MainActivity.kt
composable("detail_transaction/{transactionId}") { backStackEntry ->
    val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
    TransactionDetailScreen(transactionId = transactionId, ...)
}
```

---

## UPDATE — File: `HomeRepository.kt` fungsi `updateUserProfile()`

---

> "Saya ingin user bisa mengubah nama dan foto profilnya.
> Implementasi operasi UPDATE:"

```kotlin
suspend fun updateUserProfile(newName: String, avatarUrl: String? = null): Result<Unit> {
    return try {
        val userId = getCurrentUserId()
        SupabaseClient.client.postgrest["profiles"]
            .update({
                set("full_name", newName)                           // update nama
                if (avatarUrl != null) set("avatar_url", avatarUrl) // update avatar kalau ada
            }) {
                filter { eq("id", userId) }   // WHERE id = userId
            }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "`.update({ set("full_name", newName) })` mengubah nilai kolom `full_name`.
> Kalau ada `avatarUrl` baru, kolom `avatar_url` juga ikut diupdate.
> Filter `eq("id", userId)` memastikan hanya profil user yang sedang login yang diubah."

---

## FILTER — File: `WalletViewModel.kt` fungsi `applyFilter()`

---

> "Di halaman Wallet, saya ingin user bisa memfilter transaksi berdasarkan periode waktu
> (Day, Week, Month, Year) dan berdasarkan status (Income atau Expense).
> Filter ini dilakukan di sisi client setelah semua data diambil dari database:"

```kotlin
private fun applyFilter() {
    val now = Calendar.getInstance()
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    val filtered = _allTransactions.value.filter { trx ->
        // Cek apakah status cocok (income/expense)
        val statusMatch = trx.status == _selectedStatus.value.lowercase()

        // Cek apakah tanggal transaksi masuk dalam periode yang dipilih
        val periodMatch = try {
            val trxDate = Calendar.getInstance().apply {
                time = sdf.parse(trx.transactionDate) ?: Date()
            }
            when (_selectPeriod.value) {
                "Day"   -> trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                           trxDate.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
                "Week"  -> trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                           trxDate.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR)
                "Month" -> trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                           trxDate.get(Calendar.MONTH) == now.get(Calendar.MONTH)
                "Year"  -> trxDate.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                else -> true
            }
        } catch (e: Exception) { false }

        statusMatch && periodMatch
    }

    // Map hasil filter ke TransactionData untuk ditampilkan di UI
    _transactions.value = filtered.map { trx ->
        TransactionData(
            id = trx.id ?: "",
            iconUrl = trx.merchants?.logoUrl,
            categoryName = trx.name,
            date = formatTransactionDate(trx.transactionDate),
            amount = "${if (trx.status == "income") "+" else "-"} $ ${
                String.format("%.2f", trx.amount)
            }",
            isIncome = trx.status == "income"
        )
    }
}
```

> "Setiap kali user ganti tab Day/Week/Month/Year atau ganti dropdown Income/Expense,
> `applyFilter()` dipanggil dan `_transactions` diupdate dengan data yang sudah difilter.
> UI otomatis refresh karena `transactions` adalah StateFlow."

---

---

# 5. UPLOAD GAMBAR KE SUPABASE STORAGE

---

## File yang ditampilkan: `ProfileScreen.kt`

---

> "Saya ingin user bisa memilih foto dari galeri HP untuk dijadikan foto profil.
> Untuk itu saya pakai Photo Picker API bawaan Android menggunakan `ActivityResultContracts.PickVisualMedia()`.
>
> Cara implementasinya, daftarkan launcher dengan `rememberLauncherForActivityResult`:"

```kotlin
val photoPickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
    onResult = { uri -> if (uri != null) imageUri = uri }
)
```

> "Saat tombol plus di foto profil diklik, launcher dijalankan:"

```kotlin
photoPickerLauncher.launch(
    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
)
```

> "`ImageOnly` artinya hanya gambar yang bisa dipilih, bukan video.
> Setelah user memilih foto, URI-nya disimpan ke state `imageUri`."

---

> "Saya ingin menampilkan preview foto yang dipilih sebelum user menekan Save.
> Untuk itu saya gunakan logika prioritas tampilan gambar:"

```kotlin
val painter = when {
    imageUri != null      -> rememberAsyncImagePainter(model = imageUri)        // 1. foto baru dipilih
    avatarUrlFromDb != null -> rememberAsyncImagePainter(model = avatarUrlFromDb) // 2. foto dari database
    else                  -> painterResource(id = R.drawable.regis)             // 3. gambar default
}
Image(
    painter = painter,
    contentDescription = "Profile Picture",
    modifier = Modifier.fillMaxSize().clip(CircleShape),
    contentScale = ContentScale.Crop
)
```

> "Urutan prioritasnya:
> pertama kalau ada `imageUri` yaitu foto yang baru dipilih dari galeri, tampilkan itu.
> Kedua kalau tidak ada tapi ada URL dari database, tampilkan foto dari URL.
> Ketiga kalau keduanya tidak ada, tampilkan gambar default dari drawable resource."

---

## File yang ditampilkan: `ImageUtils.kt`

---

> "Saya ingin mengonversi URI gambar yang dipilih menjadi ByteArray
> agar bisa dikirim ke Supabase Storage.
> Untuk itu saya buat fungsi `uriToByteArray()` di `ImageUtils.kt`:"

```kotlin
fun uriToByteArray(context: Context, uri: Uri): ByteArray? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
    } catch (e: Exception) {
        null
    }
}
```

> "`contentResolver.openInputStream(uri)` membuka stream dari URI gambar yang dipilih.
> `.readBytes()` membaca seluruh isi file menjadi array byte.
> `.use { }` memastikan stream ditutup otomatis setelah selesai — mencegah memory leak."

---

## File yang ditampilkan: `ProfileViewModel.kt` fungsi `updateProfile()`

---

> "Saat user tekan Save di halaman profil, fungsi `updateProfile()` di ViewModel dijalankan.
> Urutannya: upload foto dulu ke Storage, ambil URL-nya, baru update data profil di database:"

```kotlin
fun updateProfile(newName: String, avatarByte: ByteArray? = null) {
    viewModelScope.launch {
        _profileState.value = ProfileState.Loading

        var newAvatarUrl: String? = null

        // Kalau ada foto baru, upload ke Supabase Storage dulu
        if (avatarByte != null) {
            val userId = repository.getCurrentUserIdPublic()
            val uploadResult = repository.uploadAvatar(avatarByte, userId)
            if (uploadResult.isSuccess) {
                newAvatarUrl = uploadResult.getOrNull()  // URL publik dari Storage
            }
        }

        // Update profil di database dengan nama baru + URL avatar baru
        val result = repository.updateUserProfile(newName, newAvatarUrl)
        if (result.isSuccess) {
            _fullName.value = newName
            if (newAvatarUrl != null) _avatarUrl.value = newAvatarUrl
            _profileState.value = ProfileState.UpdateSuccess
        } else {
            val error = result.exceptionOrNull()?.localizedMessage ?: "Gagal update profile"
            _profileState.value = ProfileState.Error(error)
        }
    }
}
```

> "Kalau ada `avatarByte`, upload dulu ke Storage dan ambil URL-nya.
> Baru setelah itu update profil di database dengan nama baru dan URL avatar baru.
> Dengan cara ini, URL yang disimpan di database sudah pasti valid dan bisa diakses."

---

## File yang ditampilkan: `HomeRepository.kt` fungsi `uploadAvatar()`

---

> "Ini implementasi upload ke Supabase Storage:"

```kotlin
suspend fun uploadAvatar(imageBytes: ByteArray, userId: String): Result<String> {
    return try {
        val fileName = "avatar_$userId.jpg"  // nama file unik per user

        // Upload ByteArray ke bucket "Mobile" di Supabase Storage
        SupabaseClient.client.storage["Mobile"]
            .upload(fileName, imageBytes, upsert = true)

        // Ambil URL publik dari file yang baru diupload
        val publicUrl = SupabaseClient.client.storage["Mobile"].publicUrl(fileName)

        Result.success(publicUrl)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
```

> "`storage["Mobile"]` artinya akses bucket Storage bernama `Mobile` di Supabase.
>
> Nama filenya dibuat `avatar_userId.jpg` — unik per user,
> jadi setiap user hanya punya satu file avatar di Storage.
>
> `upsert = true` artinya kalau file dengan nama yang sama sudah ada, timpa saja.
> Tidak bertumpuk setiap kali user ganti foto.
>
> Setelah upload berhasil, `publicUrl(fileName)` mengembalikan URL HTTPS publik dari file tersebut.
> URL inilah yang disimpan ke kolom `avatar_url` di tabel `profiles` melalui `updateUserProfile()`.
>
> Jadi database tidak menyimpan file gambarnya secara langsung,
> melainkan hanya menyimpan alamat URL-nya."

---

> "Di UI, gambar ditampilkan menggunakan library Coil dengan `rememberAsyncImagePainter`.
> Coil otomatis mendownload gambar dari URL, melakukan caching, dan menampilkannya.
>
> Alur lengkapnya:"

```
User pilih foto di galeri
    → URI gambar
    → uriToByteArray() → ByteArray
    → uploadAvatar() → upload ke Supabase Storage
    → dapat public URL
    → updateUserProfile() → simpan URL ke tabel profiles
    → rememberAsyncImagePainter(url) → tampilkan gambar di UI
```

---

---

# PANDUAN LAYAR

| Poin | Buka File | Bagian yang Di-zoom |
|------|-----------|----------------------|
| ViewModel & StateFlow | `HomeViewModel.kt` | deklarasi `_fullName`, `_balance`, `_transactions` |
| sealed class State | `HomeViewModel.kt` | `sealed class HomeState` |
| viewModelScope | `HomeViewModel.kt` | fungsi `fetchHomeData()` |
| collectAsState di UI | `HomeScreen.kt` | baris `val homeState by viewModel...` |
| Kondisi UI | `HomeScreen.kt` | blok `if (homeState is Loading)` |
| Inject ViewModel | `HomeScreen.kt` | parameter `viewModel: HomeViewModel = viewModel()` |
| Supabase singleton | `SupabaseClient.kt` | seluruh file |
| Register 4 langkah | `AuthRepository.kt` | fungsi `register()` |
| Login | `AuthRepository.kt` | fungsi `login()` |
| LoginState | `LoginViewModel.kt` | sealed class + fungsi `login()` |
| LaunchedEffect navigasi | `LoginScreen.kt` | blok `LaunchedEffect(loginState)` |
| popUpTo back stack | `MainActivity.kt` | composable `"login"` |
| @Serializable + @SerialName | `HomeModels.kt` | data class `ProfileResponse` |
| SELECT dengan filter | `HomeRepository.kt` | fungsi `getUserProfile()` |
| SELECT JOIN merchants | `HomeRepository.kt` | fungsi `getRecentTransactions()` |
| INSERT transaksi | `HomeRepository.kt` | fungsi `addTransaction()` |
| UPDATE saldo | `HomeRepository.kt` | bagian update wallet di `addTransaction()` |
| READ semua transaksi | `HomeRepository.kt` | fungsi `getAllTransactions()` |
| READ satu transaksi | `HomeRepository.kt` | fungsi `getDetailTransactions()` |
| UPDATE profil | `HomeRepository.kt` | fungsi `updateUserProfile()` |
| Filter client-side | `WalletViewModel.kt` | fungsi `applyFilter()` |
| Photo Picker launcher | `ProfileScreen.kt` | `rememberLauncherForActivityResult` |
| Preview foto | `ProfileScreen.kt` | blok `val painter = when { ... }` |
| URI ke ByteArray | `ImageUtils.kt` | seluruh fungsi `uriToByteArray()` |
| Upload flow di ViewModel | `ProfileViewModel.kt` | fungsi `updateProfile()` |
| Upload ke Storage | `HomeRepository.kt` | fungsi `uploadAvatar()` |

---

*File ini dibuat untuk keperluan penjelasan video Final Project.*
*Aplikasi: Money Tracker — Android Jetpack Compose + Supabase*
