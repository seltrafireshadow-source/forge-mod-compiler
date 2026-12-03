# Android Forge Compile Tool

Repo untuk **compile source mod Minecraft Forge** menjadi file `.jar`:

| Versi | Minecraft | Forge | Toolchain |
|-------|-----------|-------|-----------|
| `1.7.10/` | 1.7.10 | 10.13.4.1614 | ForgeGradle fork 1.2 + Gradle 7.4.2 + JDK 8 |
| `1.12.2/` | 1.12.2 | 14.23.5.2847 | ForgeGradle 2.3 + Gradle 4.9 + JDK 8 |
| `1.16.5/` | 1.16.5 | 36.2.42 | ForgeGradle 5.1 + Gradle 7.1.1 + JDK 8 |

Folder `android-app/` adalah **pondasi aplikasi Android** yang nantinya akan menghubungkan ke tool compile ini.

---

## Cara paling mudah (tidak perlu install apa pun)

1. **Taruh source mod** ZIP atau folder ke `taruh-mod-di-sini/` di folder versi yang diinginkan.
2. **Commit** perubahan ke GitHub.
3. Buka tab **Actions** → pilih **Build Mod** → tekan **Run workflow** → pilih versi → tekan hijau.
4. Tunggu ✅, lalu unduh `*.jar` dari **Artifacts** (atau dari **Releases** kalau buat tag `v*`).

Hasil jar siap dipakai di folder `.minecraft/mods` dengan Forge yang sesuai.

---

## Build di komputer sendiri (opsional)

Butuh **JDK 8** dan **Python 3**. Java 17 tidak bisa digunakan.

```bash
./build.sh          # semua versi
./build.sh 1.12.2   # satu versi saja
```

Windows: klik dua kali `build.bat`.

---

## Android Foundation

Lihat `docs/ANDROID-FOUNDATION.md` untuk rencana integrasi ke aplikasi Android (via `adb` / Gradle).

---

## Struktur penting

```
1.7.10/, 1.12.2/, 1.16.5/   <- project Forge tiap versi
├── taruh-mod-di-sini/       <- TARUH SOURCE MOD DI SINI (ZIP/folder/file .java)
├── src/                     <- hasil olahan siapkan-mod.py (bagian dari build)
├── build.gradle
├── gradle/wrapper/
└── gradlew
scripts/siapkan-mod.py       <- memproses taruh-mod-di-sini sebelum build
build.sh / build.bat         <- build lokal
.github/workflows/build.yml  <- tombol Run workflow di GitHub
docs/ANDROID-FOUNDATION.md   <- rencana integrasi Android
```

---

## Penting

Satu source mod **TIDAK bisa** compile untuk semua versi. Kode 1.7.10/1.12.2/1.16.5 berbeda. Aset (gambar, suara, `.lang`) bisa dipakai bersama; kode Java tidak.

Kalau ingin mengganti nama mod / `modid` / package, baca `docs/GANTI-IDENTITAS-MOD.md`.