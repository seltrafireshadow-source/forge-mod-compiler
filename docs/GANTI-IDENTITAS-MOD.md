# Ganti identitas mod (modid, nama, package, versi)

## Aturan modid
- huruf kecil `a-z`, angka `0-9`, dan `_` saja
- 2–64 karakter
- bukan `minecraft`, `forge`, `fml`, `javafml`
- unik, mis. `tambangajaib`

## File yang harus diubah

| File | Yang diubah |
|------|-------------|
| `1.7.10/build.gradle` | `version`, `group`, `archivesBaseName` |
| `1.12.2/build.gradle` | idem |
| `1.16.5/build.gradle` | idem |
| `.../src/main/java/.../*.java` | `package`, nama class, `modid` |
| `1.7.10/src/main/resources/mcmod.info` | `modid`, `name`, `authorList` |
| `1.12.2/src/main/resources/mcmod.info` | idem |
| `1.16.5/src/main/resources/META-INF/mods.toml` | `modId`, `displayName`, dependencies |

## Contoh 1.16.5 mods.toml

```toml
[[mods]]
modId="tambangajaib"
version="${fileVersion}"
displayName="Tambang Ajaib"
description='''Deskripsi mod kamu.'''

[[dependencies.tambangajaib]]
modId="forge"
mandatory=true
versionRange="[36,)"
ordering="NONE"
side="BOTH"
```

Baca `docs/GANTI-IDENTITAS-MOD.md` (yang lebih detail) untuk checklist lengkap.