# Taruh mod 1.7.10 di folder ini

Folder ini adalah **tempat input**. Kamu boleh memasukkan:

- file **ZIP** berisi source mod, atau
- **folder** kode (mis. `com/...`), atau
- file **`.java`** langsung.

Struktur ZIP yang paling aman:

```
mod-1.7.10.zip
└── src/
    ├── main/
    │   ├── java/com/contoh/modid/Modid.java
    │   └── resources/mcmod.info
```

**Penting:** kode 1.7.10 memakai `cpw.mods.fml...` dan `mcmod.info`.
Jangan memakai kode 1.12.2/1.16.5 di sini — tidak akan compile.

Setelah mengunggah:

1. Commit perubahan.
2. Buka tab **Actions** → **Build Mod** → **Run workflow**.
3. Pilih `1.7.10` (atau `semua`).
4. Unduh artifact `mod-1.7.10`.

Baca `README.md` di root repo untuk penjelasan lengkap.