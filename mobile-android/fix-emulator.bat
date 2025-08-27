@echo off
echo ====================================
echo SOLUCIONANDO EMULADOR ANDROID
echo ====================================
echo.

echo 1. Habilitando Windows Hypervisor Platform...
dism.exe /online /enable-feature /featurename:HypervisorPlatform /all /norestart

echo.
echo 2. Habilitando Virtual Machine Platform...
dism.exe /online /enable-feature /featurename:VirtualMachinePlatform /all /norestart

echo.
echo 3. Verificando SDK de Android...
set ANDROID_SDK_ROOT=%LOCALAPPDATA%\Android\Sdk
if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" (
    echo ✓ Android SDK encontrado
) else (
    echo ✗ Android SDK no encontrado
)

echo.
echo 4. Listando dispositivos conectados...
if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" (
    "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" devices
) else (
    echo No se puede verificar dispositivos - SDK no encontrado
)

echo.
echo ====================================
echo REINICIA EL PC DESPUÉS DE ESTO
echo ====================================
pause