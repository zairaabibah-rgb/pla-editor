@echo off
REM Build PLA Editor - Windows 32-bit dan 64-bit
cd java
javac -source 8 -target 8 *.java
echo Selesai. Jalankan dengan: java Main
