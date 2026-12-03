# Android Foundation (rencana integrasi Android)

Folder `android-app/` direncanakan untuk menjadi pondasi aplikasi Android
yang dapat menghubungkan ke alat compile mod Minecraft di atas.

## Struktur yang direncanakan

```
android-app/
├── src/main/java/      # source Kotlin/Java (akan diisi nanti)
├── src/main/res/       # resource Android
├── src/main/assets/    # asset tambahan
├── gradle/wrapper/     # Gradle wrapper (gradlew)
├── build.gradle        # konfigurasi Gradle Android
└── app/build.gradle    # konfigurasi modul
```

## Titik integrasi utama

1. **Share kode Java**: source di `1.7.10/`, `1.12.2/`, dan `1.16.5/` bisa
   di-import sebagai library Android, atau dikonversi ke Kotlin.
2. **Toolchain yang sama**: Android juga pakai Gradle, jadi tidak perlu
   toolchain baru.
3. **JDK**: legacy mods butuh JDK 8; Android project jangan lari dari itu
   tanpa alasan.
4. **Integrasi nanti**: `adb shell` untuk menjalankan perintah Gradle di
   perangkat, dan interaktif dari aplikasi Android dengan hasil build mod.

## Langkah berikutnya (setelah repo siap)

1. Install Android Studio.
2. Di `android-app/`, buat project baru "ForgeApp"
   (`package=com.example.forgeapp`).
3. Copy source Java dari `1.7.10/`, `1.12.2/`, dan `1.16.5/` ke sana.
4. Sesuaikan Gradle untuk JDK 8.

Dokumen ini akan diperbarui saat implementasi dimulai.