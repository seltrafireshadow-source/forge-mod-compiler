# Troubleshooting singkat

Cari error **pertama**, bukan baris terakhir.

| Error | Penyebab | Solusi |
|-------|----------|--------|
| `Unsupported class file major version 61` / `Could not determine java version` | Java bukan 8 | Pakai JDK 8, atau build via GitHub Actions |
| `./gradlew: Permission denied` | gradlew tidak executable | `chmod +x gradlew` (otomatis di CI) |
| Jar masih "Mod Contoh" | `taruh-mod-di-sini` kosong | Unggah ZIP/folder source, lalu commit |
| `Tidak ada file mod yang dikenali` | Struktur ZIP salah | Bungkus `src/main/java` dalam ZIP |
| `Could not resolve` / timeout download | Server Forge lambat | Jalankan ulang workflow |
| Mod tidak muncul di game | Jar salah / versi Forge cocok | Pakai jar tanpa `-sources`, pastikan Forge versi sama |

Detail: lihat `docs/TROUBLESHOOTING.md` (jika tersedia) atau buat Issue di repo ini.