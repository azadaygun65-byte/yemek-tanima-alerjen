@echo off
chcp 65001 >nul
rem Emulatorun galerisine fotograf gonderir.
rem  - Cift tiklarsaniz: Indirilenler'deki EN YENI fotograf gider.
rem  - Bir veya birden cok fotografi bu dosyanin uzerine surukleyip birakirsaniz: o fotograflar gider.

set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" (
  echo adb bulunamadi: %ADB%
  pause & exit /b 1
)
"%ADB%" get-state >nul 2>&1 || (
  echo Emulator acik degil. Once Android Studio'dan emulatoru baslatin.
  pause & exit /b 1
)

if "%~1"=="" (
  for /f "delims=" %%F in ('powershell -NoProfile -Command "(Get-ChildItem -LiteralPath (Join-Path $env:USERPROFILE 'Downloads') -File | Where-Object { $_.Extension -match '^\.(jpe?g|png|webp)$' } | Sort-Object LastWriteTime -Descending | Select-Object -First 1).FullName"') do call :gonder "%%F"
) else (
  for %%F in (%*) do call :gonder "%%~F"
)
echo.
echo Tamam. Uygulamada "Galeriden Sec" ile en ustte gorunur.
pause
exit /b 0

:gonder
set "AD=tepsi_%RANDOM%%RANDOM%%~x1"
echo Gonderiliyor: %~nx1
"%ADB%" push "%~1" "/sdcard/Pictures/%AD%" >nul || (echo   HATA: kopyalanamadi & exit /b 1)
"%ADB%" shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file:///sdcard/Pictures/%AD%" >nul
exit /b 0
