@echo off
title Claude Code - Interactive Mode (C:\Users\Usuari\Desktop\PetGeniusEcosystem)
cd /d "C:\Users\Usuari\Desktop\PetGeniusEcosystem"
echo.
echo ==========================================
echo   CLAUDE CODE - INTERACTIVE MODE ACTIVE
echo ==========================================
echo.
echo Project: C:\Users\Usuari\Desktop\PetGeniusEcosystem
echo Reading inicio.md for interactive startup...
echo.

:: Set Claude Code to always allow permissions
set CLAUDE_AUTO_APPROVE=true
set CLAUDE_NO_CONFIRM=true

:: Start Claude Code and automatically read inicio.md
claude-code --config .claude\config.yaml --auto-read .claude\inicio.md --interactive-mode

pause
