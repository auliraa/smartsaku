# Smartsaku

**Asisten Keuangan AI untuk Pengelolaan Keuangan Pribadi**

Smartsaku adalah aplikasi mobile Android yang membantu pengguna mengelola keuangan pribadi dengan bantuan teknologi AI. Aplikasi ini menyediakan fitur scan struk otomatis, chat dengan AI assistant, dan analisis budget berdasarkan aturan 50/30/20.

## Fitur Utama

### **Scan Struk Otomatis**

- Scan struk belanja menggunakan kamera atau galeri
- OCR (Optical Character Recognition) dengan Google ML Kit
- Ekstraksi data pengeluaran secara otomatis
- Review dan edit data sebelum disimpan

### **AI Chat Assistant**

- Chat dengan asisten keuangan AI yang menggunakan OpenAI GPT-3.5
- Pencatatan pengeluaran melalui percakapan natural
- Parsing teks pengeluaran dalam bahasa Indonesia informal
- Respons yang informatif dan motivasi finansial

### **Laporan & Analisis Keuangan**

- Visualisasi data dengan pie chart dan line chart
- Analisis tren pengeluaran harian
- Kategorisasi pengeluaran otomatis
- Budget tracking berdasarkan aturan 50/30/20
- Insights dan rekomendasi AI untuk pengelolaan keuangan

### **Autentikasi & Sinkronisasi**

- Google Sign-In authentication
- Sinkronisasi data real-time dengan Firebase
- Data aman dan tersimpan di cloud

## Arsitektur Aplikasi

Aplikasi ini dibangun menggunakan **MVVM (Model-View-ViewModel) Architecture Pattern** dengan komponen berikut:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│      View       │◄───│   ViewModel     │◄───│   Repository    │
│  (Composable)   │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
                                                        │
                                                        ▼
                                               ┌─────────────────┐
                                               │   Data Source   │
                                               │ (Firebase/API)  │
                                               └─────────────────┘
```

### Komponen Utama:

- **View**: UI layer menggunakan Jetpack Compose
- **ViewModel**: Business logic dan state management
- **Repository**: Abstraction layer untuk data access
- **Data Sources**: Firebase Firestore, OpenAI API, Google ML Kit

## Tech Stack

### **Frontend**

- **Kotlin** - Bahasa pemrograman utama
- **Jetpack Compose** - Modern UI toolkit untuk Android
- **Material Design 3** - Design system dan theming
- **Navigation Compose** - Navigation framework
- **CameraX** - Camera API untuk capture gambar

### **Backend & Services**

- **Firebase Firestore** - Database NoSQL untuk penyimpanan data pengeluaran
- **Firebase Authentication** - User authentication dengan Google Sign-In
- **OpenAI API** - GPT-3.5 untuk AI assistant dan expense parsing
- **Google ML Kit** - OCR untuk text recognition dari struk

### **Architecture & Libraries**

- **MVVM Pattern** - Architecture pattern
- **Coroutines** - Asynchronous programming
- **StateFlow** - Reactive state management
- **Kotlin Serialization** - JSON serialization
- **Coil** - Image loading untuk Android

## Penyimpanan Data

Aplikasi menggunakan **Firebase Firestore** sebagai database utama dengan struktur data:

```
users/{userId}
├── expenses/{expenseId}
│   ├── amount: Double
│   ├── category: String
│   ├── note: String
│   ├── userId: String
│   └── createdAt: String
└── profile/
    ├── email: String
    ├── displayName: String
    └── monthlyIncome: Double?
```

### Keamanan Data:

- **Authentication required** - Semua data memerlukan autentikasi pengguna
- **User isolation** - Setiap user hanya dapat mengakses data mereka sendiri
- **Real-time sync** - Data tersinkronisasi real-time across devices

## Instalasi & Setup

### Prerequisites

- Android Studio Arctic Fox atau lebih baru
- Android SDK level 24 (Android 7.0) atau lebih tinggi
- Google Services JSON file
- OpenAI API Key

### Setup Instructions

1. **Clone Repository**

   ```bash
   git clone https://github.com/your-repo/smartsaku.git
   cd smartsaku
   ```

2. **Firebase Setup**

   - Buat project Firebase di [Firebase Console](https://console.firebase.google.com)
   - Aktifkan Authentication (Google Sign-In) dan Firestore
   - Download `google-services.json` dan letakkan di `app/` folder

3. **OpenAI API Key**

   - Dapatkan API key dari [OpenAI Platform](https://platform.openai.com)
   - Buat file `local.properties` di root folder:
     ```
     OPENAI_API_KEY=your_openai_api_key_here
     ```

4. **Build & Run**
   ```bash
   ./gradlew assembleDebug
   ```

## Cara Penggunaan

### 1. **Autentikasi**

- Buka aplikasi dan login dengan akun Google
- Data akan otomatis tersinkronisasi dengan Firebase

### 2. **Mencatat Pengeluaran via Chat**

- Ketik pengeluaran dalam bahasa natural: "beli mie ayam 15000"
- AI akan memparse dan mengkategorikan otomatis
- Konfirmasi dan simpan data

### 3. **Scan Struk Belanja**

- Tap tombol scan di chat atau menu dedicated
- Ambil foto struk atau pilih dari galeri
- Review hasil OCR dan edit jika perlu
- Simpan pengeluaran ke database

### 4. **Melihat Laporan**

- Akses menu "Laporan" untuk melihat analisis keuangan
- Tab "Kategori": Pie chart breakdown pengeluaran
- Tab "Tren": Line chart tren pengeluaran harian
- Tab "Budget": Analisis budget 50/30/20 dengan input pendapatan

## Struktur Proyek

```
app/src/main/java/com/example/smartsaku/
├── data/
│   ├── ai/                 # OpenAI service integration
│   ├── auth/              # Authentication services
│   ├── budget/            # Budget analysis logic
│   ├── ocr/               # OCR service (ML Kit)
│   └── repository/        # Data repositories
├── domain/
│   └── model/             # Data models & entities
├── ui/
│   ├── components/        # Reusable UI components
│   ├── screens/           # Screen composables
│   ├── navigation/        # Navigation setup
│   └── theme/             # Material Design theming
├── utils/                 # Utility classes
└── MainActivity.kt        # Main application entry point
```

## Tim Pengembang

**Kelompok Pesona Merapi**

Proyek ini dikembangkan sebagai bagian dari mata kuliah **Pengembangan Aplikasi Bergerak** dengan fokus pada implementasi teknologi modern Android development dan integrasi AI untuk solusi finansial.

### Teknologi yang Dipelajari:

- Modern Android Development dengan Jetpack Compose
- MVVM Architecture Pattern
- Firebase integration untuk backend services
- AI/ML integration dengan OpenAI dan Google ML Kit
- Camera API dan image processing
- Material Design 3 implementation

## Lisensi

Proyek ini dikembangkan untuk tujuan edukasi dalam mata kuliah Pengembangan Aplikasi Bergerak.

---
