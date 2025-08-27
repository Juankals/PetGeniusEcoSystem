@echo off
echo ====================================
echo SOLUCION DEFINITIVA HYPERVISOR
echo ====================================
echo.

echo 1. Deteniendo servicios conflictivos...
net stop gvm 2>nul
net stop IntelHaxm 2>nul
sc stop gvm 2>nul
sc delete gvm 2>nul

echo.
echo 2. Limpiando drivers antiguos...
sc delete IntelHaxm 2>nul
sc delete haxm 2>nul

echo.
echo 3. Verificando Hyper-V...
bcdedit /enum | findstr hypervisorlaunchtype

echo.
echo 4. Habilitando Windows Hypervisor Platform...
dism.exe /online /enable-feature /featurename:HypervisorPlatform /all /norestart
dism.exe /online /enable-feature /featurename:VirtualMachinePlatform /all /norestart

echo.
echo 5. Configurando Hyper-V...
bcdedit /set hypervisorlaunchtype auto

echo.
echo ====================================
echo REINICIAR PC OBLIGATORIO
echo ====================================
echo Despues del reinicio:
echo 1. Abrir Android Studio
echo 2. NO instalar HAXM
echo 3. Crear AVD con aceleracion por software
echo.
echo ¿Reiniciar ahora? (S/N)
set /p choice=
if /i "%choice%"=="S" shutdown /r /t 10
if /i "%choice%"=="s" shutdown /r /t 10

pause