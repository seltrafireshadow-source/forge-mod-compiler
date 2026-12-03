# Konsep dasar

Dokumen ini menjelaskan istilah yang sering membingungkan saat compile mod Forge.

| Istilah | Artinya |
|---------|---------|
| Minecraft versi | Jenis game (1.7.10, 1.12.2, 1.16.5) |
| Forge | Mod loader untuk versi game tersebut |
| Gradle | Alat build umum |
| ForgeGradle | Plugin Gradle khusus Minecraft |
| JDK | Compiler Java (wajib versi 8 untuk repo ini) |
| mappings | Nama yang bisa dibaca untuk kode Minecraft yang disamarkan |
| `mods.toml` / `mcmod.info` | Kartu identitas mod |

## Kenapa 3 folder?

Kode Java 1.7.10, 1.12.2, dan 1.16.5 **tidak bisa** dipakai bersama — API Forge berbeda besar. Jadi ada 3 project terpisah. Aset (gambar, suara, `.lang`) bisa dipakai bersama.

## Kenapa JDK 8?

Toolchain Gradle 4.9/7.4.2 dan ForgeGradle 1.2/2.3/5.1 berasal dari era Java 8. Java 17 tidak bisa menjalankannya.

## Jar mana yang dipakai?

File jar di `build/libs` tanpa akhiran `-sources` atau `-deobf`.

## Android Foundation

Lihat `docs/ANDROID-FOUNDATION.md` untuk rencana integrasi ke aplikasi Android.