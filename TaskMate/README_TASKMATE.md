# TaskMate

TaskMate adalah aplikasi Android manajemen tugas mahasiswa. Setiap user login terlebih
dahulu, lalu hanya bisa melihat dan mengelola tugas miliknya sendiri (judul, mata kuliah,
deadline, prioritas, status, deskripsi).

Dibangun dengan **Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, Firebase
Authentication, dan Firebase Firestore**.

## Tech stack

| Komponen | Versi |
|---|---|
| Android Gradle Plugin | 8.5.2 |
| Gradle | 8.7 |
| Kotlin | 2.0.20 |
| Compose Compiler | plugin `org.jetbrains.kotlin.plugin.compose` 2.0.20 |
| Compose BOM | 2024.09.02 (Material 3 1.3.0) |
| Navigation Compose | 2.8.0 |
| Firebase BOM | 33.3.0 (Auth + Firestore) |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| JDK | 17 |

## Struktur package (`com.example.taskmate`)

```
MainActivity.kt
TaskMateApp.kt
navigation/      NavGraph.kt, Screen.kt
model/           User.kt, Task.kt
repository/      AuthRepository.kt, TaskRepository.kt
viewmodel/       AuthViewModel.kt, TaskViewModel.kt
util/            ErrorMessages.kt
ui/screen/       SplashScreen, LoginScreen, RegisterScreen, HomeScreen,
                 AddTaskScreen, DetailTaskScreen, EditTaskScreen
ui/components/   TaskCard, LoadingDialog, CustomTextField, TaskFormComponents
ui/theme/        Color.kt, Theme.kt, Type.kt
```

## Konfigurasi Firebase (langkah di Android Studio)

1. Buka [Firebase Console](https://console.firebase.google.com/) dan buat project baru.
2. **Add app -> Android.** Masukkan package name persis: `com.example.taskmate`.
3. Unduh **`google-services.json`** dan letakkan di folder **`app/`**
   (`TaskMate/app/google-services.json`). Lihat `app/google-services.json.example`
   untuk format-nya. File ini sengaja tidak di-commit (lihat `.gitignore`).
4. Di Firebase Console:
   - **Build -> Authentication -> Sign-in method -> Email/Password -> Enable.**
   - **Build -> Firestore Database -> Create database** (mulai di production mode).
5. Deploy security rules dari `firestore.rules` (lihat bagian Security di bawah), atau
   tempel isinya ke tab **Firestore -> Rules** lalu Publish.
6. Build & run dari Android Studio (atau `./gradlew assembleDebug`).

> Setelah `google-services.json` ditambahkan, aplikasi langsung bisa dijalankan.

## Menjalankan dari command line

```bash
cd TaskMate
./gradlew assembleDebug      # build APK debug
./gradlew installDebug       # install ke device/emulator yang terhubung
```

## Struktur data Firestore

`users/{uid}`: `uid`, `name`, `email`, `createdAt` (serverTimestamp).

`tasks/{taskId}`: `taskId` (= document id), `userId`, `title`, `subject`,
`description`, `deadline`, `priority`, `status`, `createdAt`, `updatedAt`
(`createdAt`/`updatedAt` memakai serverTimestamp).

- `priority` ∈ {`Rendah`, `Sedang`, `Tinggi`}
- `status` ∈ {`Belum Dikerjakan`, `Sedang Dikerjakan`, `Selesai`}

## Keamanan

- Password **tidak pernah** disimpan ke Firestore; hanya dikelola Firebase Authentication.
- Semua layar tugas dilindungi: user yang belum login diarahkan ke Login.
- `userId` setiap task selalu di-set dari `FirebaseAuth.currentUser`.
- Security rules (`firestore.rules`) memastikan user hanya bisa membaca/menulis data
  miliknya sendiri, plus validasi field & enum di sisi server.
- Pesan error Firebase mentah tidak ditampilkan ke user (lihat `util/ErrorMessages.kt`).
- Permission Android: hanya `INTERNET` (+ `ACCESS_NETWORK_STATE`). Tidak ada storage,
  camera, atau location. Untuk fitur reminder deadline nanti, tambahkan
  `POST_NOTIFICATIONS` (Android 13+) — sudah ada catatan di `AndroidManifest.xml`.
