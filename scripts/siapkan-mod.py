#!/usr/bin/env python3
"""
siapkan-mod.py — menyalin mod dari folder "taruh-mod-di-sini" ke src/main.

Cara pakai:
    python3 scripts/siapkan-mod.py 1.12.2

Yang didukung di dalam "taruh-mod-di-sini/<versi>":
  - file ZIP berisi source mod
  - folder berisi source mod
  - file .java langsung
  - file resource (.json, .toml, .lang, .png, mcmod.info, dll)

Layout yang dikenali otomatis:
  src/main/java/...        -> disalin apa adanya
  src/...                   -> disalin apa adanya
  java/com/...              -> jadi src/main/java/com/...
  com/...                   -> jadi src/main/java/com/...
  assets/..., META-INF/...  -> jadi src/main/resources/+
  satu file .java           -> diletakkan sesuai "package ...;" di dalamnya

Skrip ini TIDAK menghapus source contoh. File dengan path yang sama akan
ditimpa oleh file dari mod kamu.
"""

from __future__ import annotations

import argparse
import os
import re
import shutil
import sys
import tempfile
import zipfile
from pathlib import Path

SKIP_PARTS = {
    ".git", ".github", ".gradle", ".idea", "build", "out", "run",
    "gradle", "taruh-mod-di-sini", "__MACOSX", ".vscode",
}
SKIP_FILES = {".DS_Store", "Thumbs.db", "BACA-INI.md", "README.md", ".gitkeep"}

JAVA_ROOTS = {
    "com", "net", "org", "io", "me", "de", "fr", "ru", "cn", "co", "dev",
    "team", "xyz", "gg", "at", "be", "ch", "dk", "es", "fi", "it", "jp",
    "kr", "nl", "no", "pl", "se", "tr", "ua", "uk", "us", "br", "ca",
    "au", "in", "id", "mod", "mods",
}

RESOURCE_ROOTS = {
    "assets", "data", "META-INF", "lang", "textures", "models",
    "blockstates", "sounds", "recipes", "advancements", "loot_tables",
    "structures", "patchouli_books", "mixin", "mixins",
}

RESOURCE_SUFFIXES = {
    ".json", ".toml", ".lang", ".png", ".jpg", ".jpeg", ".ogg", ".wav",
    ".cfg", ".properties", ".txt", ".xml", ".mcmeta", ".info", ".accesswidener",
}

JAVA_FILE = re.compile(r"^\s*package\s+([\w.]+)\s*;", re.MULTILINE)


def log(msg: str) -> None:
    print(f"[siapkan] {msg}", flush=True)


def safe_extract(zf: zipfile.ZipFile, dest: Path) -> None:
    dest = dest.resolve()
    for member in zf.infolist():
        name = member.filename
        if name.startswith("/") or ".." in Path(name).parts:
            log(f"  ! lewati path tidak aman di ZIP: {name}")
            continue
        target = (dest / name).resolve()
        if target != dest and not str(target).startswith(str(dest) + os.sep):
            log(f"  ! lewati path tidak aman di ZIP: {name}")
            continue
        if member.is_dir():
            target.mkdir(parents=True, exist_ok=True)
        else:
            target.parent.mkdir(parents=True, exist_ok=True)
            with zf.open(member) as src, open(target, "wb") as out:
                shutil.copyfileobj(src, out)


def unwrap_single_folder(root: Path) -> Path:
    current = root
    for _ in range(4):
        children = [
            p for p in current.iterdir()
            if p.name not in SKIP_FILES and not p.name.startswith(".")
        ]
        if len(children) != 1 or not children[0].is_dir():
            break
        child = children[0]
        if child.name in {"src", "java", "resources", "assets", "data", "META-INF"}:
            break
        current = child
    return current


def copy_tree(src: Path, dst: Path) -> int:
    copied = 0
    for path in sorted(src.rglob("*")):
        if path.is_dir():
            continue
        rel = path.relative_to(src)
        if any(part in SKIP_PARTS for part in rel.parts):
            continue
        if path.name in SKIP_FILES:
            continue
        target = dst / rel
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copy2(path, target)
        copied += 1
    return copied


def place_java_file(src: Path, java_root: Path, keep_relative: Path | None = None) -> bool:
    try:
        text = src.read_text(encoding="utf-8", errors="replace")
    except OSError:
        return False
    match = JAVA_FILE.search(text)
    if match:
        target = java_root.joinpath(*match.group(1).split(".")) / src.name
    elif keep_relative is not None:
        target = java_root / keep_relative
    else:
        target = java_root / src.name
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(src, target)
    return True


def has_java(path: Path) -> bool:
    return any(path.rglob("*.java"))


def install_root(root: Path, project: Path) -> tuple[int, int]:
    java_root = project / "src" / "main" / "java"
    res_root = project / "src" / "main" / "resources"
    java_count = 0
    res_count = 0

    root = unwrap_single_folder(root)

    if (root / "src").is_dir():
        src_dir = root / "src"
        if (src_dir / "main").is_dir():
            src_dir = src_dir / "main"
        for name in ("java", "resources"):
            if (src_dir / name).is_dir():
                dst = java_root if name == "java" else res_root
                n = copy_tree(src_dir / name, dst)
                if name == "java":
                    java_count += n
                else:
                    res_count += n
        for path in sorted(src_dir.iterdir()):
            if path.is_file() and path.name not in {"java", "resources"}:
                if path.suffix.lower() in RESOURCE_SUFFIXES or path.name in {"mcmod.info", "pack.mcmeta"}:
                    res_root.mkdir(parents=True, exist_ok=True)
                    shutil.copy2(path, res_root / path.name)
                    res_count += 1
        return java_count, res_count

    if (root / "java").is_dir() or (root / "resources").is_dir():
        if (root / "java").is_dir():
            java_count += copy_tree(root / "java", java_root)
        if (root / "resources").is_dir():
            res_count += copy_tree(root / "resources", res_root)
        root = Path("__done__")

    if root == Path("__done__"):
        return java_count, res_count

    for child in sorted(root.iterdir(), key=lambda p: p.name):
        if child.name in SKIP_FILES or child.name.startswith("."):
            continue
        if any(part in SKIP_PARTS for part in child.parts):
            continue

        if child.is_dir():
            name = child.name
            if name in RESOURCE_ROOTS and not has_java(child):
                res_count += copy_tree(child, res_root)
            elif name in JAVA_ROOTS or has_java(child):
                java_count += copy_tree(child, java_root / name)
            else:
                res_count += copy_tree(child, res_root)
                log(f"  ? folder '{name}' tidak dikenali, disalin ke resources/")
        else:
            suffix = child.suffix.lower()
            if suffix == ".java":
                if place_java_file(child, java_root):
                    java_count += 1
            elif suffix in RESOURCE_SUFFIXES or child.name in {"mcmod.info", "pack.mcmeta"}:
                res_root.mkdir(parents=True, exist_ok=True)
                shutil.copy2(child, res_root / child.name)
                res_count += 1
            else:
                log(f"  ? file '{child.name}' tidak dikenali, dilewati")

    return java_count, res_count


def process_input(path: Path, project: Path, temp_dir: Path) -> tuple[int, int]:
    if path.is_dir():
        log(f"  • folder: {path.name}")
        return install_root(path, project)
    if path.suffix.lower() == ".zip":
        log(f"  • ZIP: {path.name}")
        extract_to = temp_dir / f"zip-{abs(hash(path))}"
        extract_to.mkdir(parents=True, exist_ok=True)
        try:
            with zipfile.ZipFile(path) as zf:
                safe_extract(zf, extract_to)
        except zipfile.BadZipFile:
            log(f"  ! ZIP rusak / bukan ZIP: {path.name}")
            return 0, 0
        return install_root(extract_to, project)
    if path.suffix.lower() == ".java":
        log(f"  • file Java: {path.name}")
        java_root = project / "src" / "main" / "java"
        return (1, 0) if place_java_file(path, java_root) else (0, 0)
    if path.suffix.lower() in RESOURCE_SUFFIXES or path.name in {"mcmod.info", "pack.mcmeta"}:
        log(f"  • resource: {path.name}")
        res_root = project / "src" / "main" / "resources"
        res_root.mkdir(parents=True, exist_ok=True)
        shutil.copy2(path, res_root / path.name)
        return 0, 1
    log(f"  ? file tidak dikenali: {path.name}")
    return 0, 0


def main() -> int:
    parser = argparse.ArgumentParser(description="Siapkan source mod sebelum build.")
    parser.add_argument("versi", help="Folder versi: 1.7.10, 1.12.2, atau 1.16.5")
    args = parser.parse_args()

    project = Path(args.versi)
    input_dir = project / "taruh-mod-di-sini"
    if not input_dir.is_dir():
        log(f"Folder {input_dir} tidak ada.")
        return 1

    items = [
        p for p in sorted(input_dir.iterdir())
        if p.name not in SKIP_FILES and not p.name.startswith(".")
    ]
    if not items:
        log(f"{input_dir} kosong → memakai source contoh yang sudah ada.")
        return 0

    log(f"Versi {args.versi}: memproses {len(items)} item dari {input_dir}")
    total_java = total_res = 0
    with tempfile.TemporaryDirectory() as tmp:
        temp_dir = Path(tmp)
        for item in items:
            java_count, res_count = process_input(item, project, temp_dir)
            total_java += java_count
            total_res += res_count

    if total_java == 0 and total_res == 0:
        log("Tidak ada file mod yang dikenali. Build dibatalkan agar kamu tidak")
        log("mendapat jar contoh tanpa sadar. Cek nama file/struktur ZIP kamu.")
        return 1

    if total_java == 0:
        log("Peringatan: tidak ada file .java yang ditemukan, hanya resource.")
    log(f"Selesai: {total_java} file Java, {total_res} file resource disalin.")
    return 0


if __name__ == "__main__":
    sys.exit(main())