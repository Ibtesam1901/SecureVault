# SecureVault (Wallet) 🔐📱

A zero-trust, hardware-backed native Android digital vault and password manager application. Built with Java, Material Design 3, Android Jetpack Architecture Components, and hardware-backed AndroidKeyStore AES-256-GCM cryptography.

---

## 🌟 Key Features

- **Hardware KeyStore Cryptography**: AES-256-GCM field-level encryption using hardware-backed keys stored inside `AndroidKeyStore`.
- **Master Password Security**: Passwords are hashed using `PBKDF2WithHmacSHA256` with 10,000 iterations and a 16-byte random salt.
- **Biometric Authentication**: Seamless Fingerprint / Face Unlock integration via `androidx.biometric.BiometricPrompt`.
- **Re-Authentication to Reveal**: Viewing sensitive passwords, notes, or government IDs requires re-authentication.
- **Anti-Surveillance (`FLAG_SECURE`)**: System-wide protection against screenshots, screen recording, and task switcher preview leaks.
- **Auto-Lock Timeout**: Automatically locks the app after user-configured inactivity windows (1, 5, or 15 minutes).
- **Auto-Clearing Clipboard**: Copying sensitive data automatically clears the clipboard after 30 seconds.
- **Cryptographic Password Generator**: Generate customizable high-entropy passwords with adjustable length and character sets using `SecureRandom`.
- **Offline-First Zero Knowledge**: All data stays encrypted on device without external network communication.

---

## 🛠 Tech Stack & Architecture

- **Language**: Java 11 / Native Android SDK (minSdk 24, targetSdk 37)
- **UI Framework**: Material Design 3 (`com.google.android.material:material:1.14.0`)
- **Architecture**: MVVM (Model-View-ViewModel) + Repository Pattern
- **Database**: Room Database (`androidx.room:room-runtime:2.6.1`)
- **Security**: 
  - `androidx.security:security-crypto:1.1.0-alpha06`
  - `androidx.biometric:biometric:1.1.0`
- **Async Execution**: Single-Thread Executor Pool + Android Handler/Looper

---

## 🚀 Getting Started

### Prerequisites

- Android Studio (Ladybug / 2024.2+ recommended)
- Java Development Kit (JDK) 11 or 17
- Android SDK 35/37

### Build & Run

1. **Clone the repository**:
   ```bash
   git clone https://github.com/YOUR_USERNAME/SecureVault.git
   cd SecureVault
   ```

2. **Open in Android Studio**:
   Open the root directory in Android Studio and let Gradle sync.

3. **Build the Debug APK**:
   ```bash
   ./gradlew :app:assembleDebug
   ```

4. **Run on Emulator or Device**:
   Click **Run (Shift + F10)** in Android Studio or install via ADB:
   ```bash
   adb install app/build/outputs/apk/debug/app-debug.apk
   ```

---

## 🛡 Security Architecture

```
[ Sensitive User Input ] ──► [ CryptoManager (AES-256-GCM) ] ◄──► [ AndroidKeyStore Hardware ]
                                       │
                                       ▼
                       [ Encrypted Base64 (IV:Ciphertext) ]
                                       │
                                       ▼
                            [ Room SQLite Database ]
```

---

## 📄 License

This project is open source and available under the [MIT License](LICENSE).
