@echo off
echo ====================================
echo CREANDO AVD SIN ACELERACION HARDWARE
echo ====================================
echo.

set ANDROID_SDK_ROOT=%LOCALAPPDATA%\Android\Sdk
set AVDMANAGER="%ANDROID_SDK_ROOT%\cmdline-tools\latest\bin\avdmanager.bat"

echo Verificando Android SDK...
if not exist %AVDMANAGER% (
    echo ✗ AVD Manager no encontrado
    echo Instala Command Line Tools desde Android Studio:
    echo Tools → SDK Manager → SDK Tools → Android SDK Command-line Tools
    pause
    exit /b 1
)

echo.
echo ✓ SDK encontrado, creando AVD...
echo.

REM Crear AVD básico sin aceleración
%AVDMANAGER% create avd ^
    --force ^
    --name "PetGenius_API30" ^
    --package "system-images;android-30;google_apis;x86_64" ^
    --device "pixel_4"

echo.
echo ====================================
echo AVD CREADO: PetGenius_API30
echo ====================================
echo.
echo Para iniciarlo:
echo 1. Android Studio → Tools → Device Manager
echo 2. Click en "Play" junto a PetGenius_API30
echo.
pause