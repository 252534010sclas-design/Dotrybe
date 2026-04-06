#!/usr/bin/env powershell
<#
.SYNOPSIS
    IP Address Update Script for Dotrybe Project
    
.DESCRIPTION
    Dynamically updates all IP addresses across Android Java files and PHP API files.
    
.PARAMETER NewIP
    New IP address to use. If not provided, auto-detects from ipconfig.
    
.PARAMETER OldIP
    Old IP address to replace (default: 192.168.1.6)
    
.PARAMETER AndroidRoot
    Path to Android app src/main directory
    
.PARAMETER PhpRoot
    Path to PHP API directory
    
.EXAMPLE
    .\update_endpoints.ps1
    .\update_endpoints.ps1 -NewIP 192.168.1.100
    .\update_endpoints.ps1 -NewIP 10.0.0.5 -OldIP 192.168.1.6
    
.NOTES
    Requires PowerShell 3.0 or higher
#>

param(
    [string]$NewIP = $null,
    [string]$OldIP = "192.168.1.6",
    [string]$AndroidRoot = "D:\P\Mobile_App\Projects\Dotrybe\app\src\main",
    [string]$PhpRoot = "C:\xampp\htdocs\dotrybe\api"
)

function Get-LocalIPAddress {
    <#
    .SYNOPSIS
        Get the local IPv4 address from ipconfig
    #>
    try {
        $ipconfig = ipconfig
        $lines = $ipconfig -split "`n"
        foreach ($line in $lines) {
            if ($line -match 'IPv4 Address.*?:\s*([0-9.]+)') {
                $ip = $matches[1]
                if ($ip -notlike "127.*") {
                    return $ip
                }
            }
        }
    } catch {
        Write-Warning "Could not get IP from ipconfig: $_"
    }
    return $null
}

function Update-AndroidApiConstants {
    param(
        [string]$JavaPath,
        [string]$NewIP
    )
    
    if (-not (Test-Path $JavaPath)) {
        Write-Warning "File not found: $JavaPath"
        return $false
    }
    
    $content = Get-Content $JavaPath -Raw -Encoding UTF8
    $original = $content
    
    # Update BASE_URL
    $content = $content -replace 'private\s+static\s+final\s+String\s+BASE_URL\s*=\s*"[^"]*";\s*', `
        "private static final String BASE_URL = ""http://$NewIP"";`n    "
    
    # Update AI_BACKEND_URL (keep :8000)
    $content = $content -replace 'private\s+static\s+final\s+String\s+AI_BACKEND_URL\s*=\s*"[^"]*";\s*', `
        "private static final String AI_BACKEND_URL = ""http://$NewIP`:8000"";`n    "
    
    if ($content -ne $original) {
        Set-Content $JavaPath -Value $content -Encoding UTF8 -NoNewline
        Write-Host "✓ Updated $(Split-Path $JavaPath -Leaf) with IP $NewIP" -ForegroundColor Green
        return $true
    }
    
    return $false
}

function Update-AndroidNetworkSecurity {
    param(
        [string]$XmlPath,
        [string]$NewIP
    )
    
    if (-not (Test-Path $XmlPath)) {
        Write-Warning "File not found: $XmlPath"
        return $false
    }
    
    $content = Get-Content $XmlPath -Raw -Encoding UTF8
    
    # If IP already present
    if ($content -like "*$NewIP*") {
        Write-Host "✓ IP $NewIP already present in $(Split-Path $XmlPath -Leaf)" -ForegroundColor Green
        return $true
    }
    
    # Add new domain-config
    $newDomain = @"
    <domain-config cleartextTrafficPermitted="true">
        <domain includeSubdomains="true">$NewIP</domain>
    </domain-config>
"@
    
    if ($content -match '</network-security-config>') {
        $content = $content -replace '(</network-security-config>)', "$newDomain`n    `$1"
    }
    
    Set-Content $XmlPath -Value $content -Encoding UTF8 -NoNewline
    Write-Host "✓ Updated $(Split-Path $XmlPath -Leaf) to allow cleartext for $NewIP" -ForegroundColor Green
    return $true
}

function Update-PhpFiles {
    param(
        [string]$PhpRoot,
        [string]$OldIP,
        [string]$NewIP
    )
    
    if (-not (Test-Path $PhpRoot)) {
        Write-Warning "PHP directory not found: $PhpRoot"
        return
    }
    
    $phpFiles = Get-ChildItem -Path $PhpRoot -Filter "*.php" -Recurse
    
    if ($phpFiles.Count -eq 0) {
        Write-Warning "No PHP files found in $PhpRoot"
        return
    }
    
    $updatedCount = 0
    
    foreach ($file in $phpFiles) {
        try {
            $content = Get-Content $file.FullName -Raw -Encoding UTF8 -ErrorAction Stop
            $original = $content
            
            # Replace all occurrences of old IP with new IP
            $content = $content -replace [regex]::Escape($OldIP), $NewIP
            
            # Also handle common patterns
            $content = $content -replace "(https?://)$OldIP(/[^`"'\s]*)", "`$1$NewIP`$2"
            $content = $content -replace "`"$OldIP`"", "`"$NewIP`""
            $content = $content -replace "'$OldIP'", "'$NewIP'"
            
            if ($content -ne $original) {
                Set-Content $file.FullName -Value $content -Encoding UTF8 -NoNewline
                Write-Host "  ✓ $(Split-Path $file.FullName -Leaf)" -ForegroundColor Green
                $updatedCount++
            }
        } catch {
            Write-Warning "Error processing $($file.Name): $_"
        }
    }
    
    Write-Host "✓ Updated $updatedCount PHP file(s)" -ForegroundColor Green
}

function Update-JavaFiles {
    param(
        [string]$AndroidRoot,
        [string]$OldIP,
        [string]$NewIP
    )
    
    if (-not (Test-Path $AndroidRoot)) {
        Write-Warning "Android root not found: $AndroidRoot"
        return
    }
    
    $javaFiles = Get-ChildItem -Path $AndroidRoot -Filter "*.java" -Recurse | 
        Where-Object { $_.FullName -notlike "*build*" -and $_.FullName -notlike "*generated*" }
    
    if ($javaFiles.Count -eq 0) {
        return
    }
    
    $updatedCount = 0
    
    Write-Host "`nUpdating Android Java files..." -ForegroundColor Cyan
    
    foreach ($file in $javaFiles) {
        try {
            $content = Get-Content $file.FullName -Raw -Encoding UTF8 -ErrorAction Stop
            $original = $content
            
            $content = $content -replace [regex]::Escape($OldIP), $NewIP
            $content = $content -replace "`"$OldIP`"", "`"$NewIP`""
            $content = $content -replace "'$OldIP'", "'$NewIP'"
            
            if ($content -ne $original) {
                Set-Content $file.FullName -Value $content -Encoding UTF8 -NoNewline
                $relativePath = Resolve-Path -Path $file.FullName -Relative
                Write-Host "  ✓ $relativePath" -ForegroundColor Green
                $updatedCount++
            }
        } catch {
            Write-Warning "Error processing $($file.Name): $_"
        }
    }
    
    Write-Host "✓ Updated $updatedCount Java file(s)" -ForegroundColor Green
}

# Main execution
Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "IP Address Update Tool - Dotrybe Project" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan

# Determine IP
if (-not $NewIP) {
    Write-Host "Detecting local IP address..." -ForegroundColor Yellow
    $NewIP = Get-LocalIPAddress
}

if (-not $NewIP) {
    Write-Host "❌ Could not determine local IP. Please provide -NewIP parameter." -ForegroundColor Red
    exit 1
}

# Normalize paths
$AndroidRoot = [System.IO.Path]::GetFullPath($AndroidRoot)
$PhpRoot = [System.IO.Path]::GetFullPath($PhpRoot)

Write-Host "Old IP:          $OldIP" -ForegroundColor White
Write-Host "New IP:          $NewIP" -ForegroundColor White
Write-Host "Android Root:    $AndroidRoot" -ForegroundColor White
Write-Host "PHP Root:        $PhpRoot" -ForegroundColor White
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

# Update Android files
Write-Host "Updating Android files..." -ForegroundColor Cyan
$javaFile = Join-Path $AndroidRoot "java/com/example/dotrybe/ApiConstants.java"
$xmlFile = Join-Path $AndroidRoot "res/xml/network_security_config.xml"

try {
    Update-AndroidApiConstants -JavaPath $javaFile -NewIP $NewIP
} catch {
    Write-Host "❌ Failed to update ApiConstants.java: $_" -ForegroundColor Red
}

try {
    Update-AndroidNetworkSecurity -XmlPath $xmlFile -NewIP $NewIP
} catch {
    Write-Host "❌ Failed to update network_security_config.xml: $_" -ForegroundColor Red
}

Update-JavaFiles -AndroidRoot $AndroidRoot -OldIP $OldIP -NewIP $NewIP

# Update PHP files
Write-Host ""
Write-Host "Updating PHP files..." -ForegroundColor Cyan
Update-PhpFiles -PhpRoot $PhpRoot -OldIP $OldIP -NewIP $NewIP

Write-Host ""
Write-Host "============================================================" -ForegroundColor Green
Write-Host "✓ Update complete!" -ForegroundColor Green
Write-Host "============================================================" -ForegroundColor Green
Write-Host ""
Write-Host "Next steps:" -ForegroundColor Yellow
Write-Host "1. Rebuild your Android app (./gradlew build)" -ForegroundColor White
Write-Host "2. Test API endpoints with new IP" -ForegroundColor White
Write-Host "3. Restart XAMPP if PHP files changed" -ForegroundColor White
Write-Host "4. Verify database connectivity" -ForegroundColor White
Write-Host ""
