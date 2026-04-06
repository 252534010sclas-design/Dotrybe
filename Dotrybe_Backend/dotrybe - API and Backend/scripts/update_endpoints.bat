@echo off
REM ============================================================
REM IP Address Update Script for Dotrybe Project
REM ============================================================
REM This script updates all IP addresses in Android and PHP files
REM
REM Usage:
REM   update_endpoints.bat
REM   update_endpoints.bat 192.168.1.100
REM ============================================================

setlocal enabledelayedexpansion

REM Get new IP from argument or use auto-detect
if "%1"=="" (
    echo.
    echo Detecting local IP address...
    REM Simple method: Get first non-loopback IPv4 from ipconfig
    for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /R "IPv4 Address"') do (
        set "IP=%%a"
        set "IP=!IP: =!"
        if not "!IP:~0,3!"=="127" (
            goto :found_ip
        )
    )
    echo Error: Could not detect IP address
    echo Please provide IP as argument: update_endpoints.bat 192.168.1.100
    exit /b 1
) else (
    set "IP=%1"
)

:found_ip
echo New IP Address: !IP!
echo.

REM Call Python script with arguments
python "%~dp0update_endpoints.py" --ip "!IP!" --old-ip "192.168.1.6"

endlocal
pause
