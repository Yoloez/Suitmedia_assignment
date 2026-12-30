# Suitmedia Android Assignment (KM-Test)

Aplikasi Android 3-layar yang dibangun menggunakan **Kotlin**, **Jetpack Compose**, dan arsitektur **Clean MVVM** dengan integrasi REST API [ReqRes](https://reqres.in/).

---

## Screenshots

| First Screen | Palindrome Dialog | Second Screen (Initial) |
| :---: | :---: | :---: |
| <img src="ss/screen-1.png" width="220" alt="First Screen" /> | <img src="ss/check-palindrome.png" width="220" alt="Palindrome Check Dialog" /> | <img src="ss/screen-2.png" width="220" alt="Second Screen Initial" /> |
| Input `Name`, `Palindrome`, tombol `CHECK` & `NEXT` dengan background kustom | Dialog hasil validasi palindrom (`isPalindrome` / `not palindrome`) | Menampilkan `Welcome`, nama dari First Screen, dan `Selected User Name` |

| Third Screen (User List) | Second Screen (User Selected) |
| :---: | :---: |
| <img src="ss/screen-3.png" width="220" alt="Third Screen User List" /> | <img src="ss/prove-screen-2.png" width="220" alt="Second Screen Updated User" /> |
| Daftar user dari API `reqres.in` dengan pull-to-refresh & pagination | Label `Selected User Name` otomatis terbarui tanpa membuat screen baru |

---

## Fitur Utama

### 1. First Screen
- Background layar penuh multi-density (`mdpi`, `xhdpi`, `xxhdpi`).
- Dua kolom input (`Name` dan `Palindrome`) serta dua tombol aksi (`CHECK` dan `NEXT`).
- Validasi palindrom ([`PalindromeChecker`](app/src/main/java/com/example/suitmedia_assignment/domain/PalindromeChecker.kt)) yang mengabaikan spasi, huruf kapital, dan tanda baca:
  - `"kasur rusak"` -> `isPalindrome`
  - `"step on no pets"` -> `isPalindrome`
  - `"put it up"` -> `isPalindrome`
  - `"suitmedia"` -> `not palindrome`
- Menampilkan `AlertDialog` dengan pesan **`isPalindrome`** atau **`not palindrome`** saat tombol **CHECK** ditekan.
- Navigasi ke **Second Screen** saat tombol **NEXT** ditekan.

### 2. Second Screen
- Top app bar dengan tombol kembali dan judul **Second Screen**.
- Label statis **Welcome** dan label dinamis nama yang diinput dari **First Screen**.
- Label dinamis **Selected User Name** di tengah layar.
- Tombol **Choose a User** untuk berpindah ke **Third Screen**.

### 3. Third Screen
- Mengambil daftar pengguna dari `GET https://reqres.in/api/users?page=1&per_page=10` dengan header `x-api-key` melalui OkHttp Interceptor.
- Parsing JSON respons API (`page`, `per_page`, `total`, `total_pages`, `data`: `id`, `email`, `first_name`, `last_name`, `avatar`) menggunakan **Gson** (`@SerializedName`).
- Menampilkan avatar melingkar (**Coil**), nama lengkap (`first_name + last_name`), dan email berformat huruf kapital sesuai desain Figma.
- Mendukung **Pull-to-Refresh** (`PullToRefreshBox`), **Infinite Scroll Pagination** (memuat halaman berikutnya otomatis saat mendekati bagian bawah daftar), **Empty State**, serta **Error Retry**.
- Memilih salah satu user memperbarui state `selectedUserName` di shared `MainViewModel` lalu kembali ke **Second Screen** yang sedang aktif (`popBackStack()`) tanpa membuat instance screen baru.

---

## Arsitektur & Struktur Proyek (Clean MVVM)

Proyek dipisahkan berdasarkan tanggung jawab setiap layer (**Data**, **Domain**, dan **UI / MVVM**) dengan aliran data searah (*Unidirectional Data Flow*) menggunakan `StateFlow`:

```text
app/src/main/java/com/example/suitmedia_assignment/
├── MainActivity.kt                  # Entry point & edge-to-edge configuration
├── data/
│   ├── model/
│   │   └── UserResponse.kt          # Model JSON API (UsersResponse & User) dengan Gson
│   ├── remote/
│   │   ├── ReqResApiService.kt      # Definisi endpoint Retrofit (GET api/users)
│   │   └── NetworkModule.kt         # Konfigurasi Retrofit, OkHttp, & x-api-key Interceptor
│   └── repository/
│       └── UserRepository.kt        # Interface & implementasi repository data user
├── domain/
│   └── PalindromeChecker.kt         # Pure business logic pengecekan kalimat palindrom
└── ui/
    ├── components/
    │   └── SuitmediaComponents.kt   # Reusable Button, TextField, dan TopBar
    ├── navigation/
    │   └── SuitmediaApp.kt          # NavHost 3-screen dengan shared MainViewModel
    ├── screens/
    │   ├── FirstScreen.kt           # Layar 1 (Input Name, Palindrome, Dialog)
    │   ├── SecondScreen.kt          # Layar 2 (Welcome & Selected User Name)
    │   └── ThirdScreen.kt           # Layar 3 (Paginated List, Pull-to-Refresh, Empty State)
    ├── theme/
    │   ├── Color.kt                 # Palet warna sesuai Figma (#2B637B, #04021D, #554AF0)
    │   ├── Type.kt                  # Tipografi lokal Poppins (Regular–Bold)
    │   └── Theme.kt                 # Konfigurasi Material 3 Light Theme
    └── viewmodel/
        ├── MainViewModel.kt         # Shared state (nameInput, submittedName, selectedUserName)
        └── UsersViewModel.kt        # State pagination, refresh, loading, empty, & error
```

---

## Tech Stack

| Kategori | Teknologi / Library |
| --- | --- |
| Bahasa | Kotlin 2.0.21 |
| UI Framework | Jetpack Compose & Material 3 (`PullToRefreshBox`) |
| Navigasi | Navigation Compose 2.8.5 |
| Arsitektur | MVVM + Repository Pattern + `StateFlow` |
| Networking & JSON | Retrofit 2.11.0, OkHttp 4.12.0, Gson Converter |
| Image Loading | Coil Compose 2.7.0 |
| Tipografi | Poppins (bundled local `.ttf` di `res/font/`) |
| Testing | JUnit 4 & Kotlinx Coroutines Test |

---

## Konfigurasi & Cara Menjalankan

### Prasyarat
- Android Studio terbaru (kompatibel dengan AGP `8.12.3`)
- JDK 11+
- Android SDK `compileSdk 36` (`minSdk 21`)

### 1. Konfigurasi API Key `reqres.in`
Tambahkan API key ReqRes pada file `local.properties` di root proyek:

```properties
REQRES_API_KEY=your_reqres_api_key_here
```

Nilai tersebut dibaca saat build ke `BuildConfig.REQRES_API_KEY` dan disisipkan otomatis ke header `x-api-key` pada setiap request API.

### 2. Build & Jalankan Aplikasi
Buka proyek di Android Studio lalu klik **Run**, atau jalankan lewat terminal:

```bash
./gradlew assembleDebug
```

---

## Pengujian (Unit Tests)

Unit test tersedia di `app/src/test/java/com/example/suitmedia_assignment/`:
- **`PalindromeCheckerTest.kt`** — menguji seluruh contoh soal (`kasur rusak`, `step on no pets`, `put it up`, `suitmedia`) beserta edge case huruf kapital, tanda baca, dan input kosong.
- **`UsersViewModelTest.kt`** — menguji initial load, pagination halaman berikutnya tanpa duplikasi, reset state saat pull-to-refresh, empty state, dan pemulihan saat retry error.

Jalankan seluruh unit test dengan perintah:

```bash
./gradlew testDebugUnitTest
```
