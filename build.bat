@echo off
REM Pintasan Windows: klik dua kali file ini untuk build semua versi.
REM Untuk build satu versi:  build.bat 1.12.2
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0scripts\build.ps1" %*
pause
