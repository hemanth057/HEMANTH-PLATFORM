
@echo off
setlocal

title HEMANTH Fashion Catalogue Downloader

echo ==========================================
echo     HEMANTH FASHION CATALOGUE DOWNLOADER
echo ==========================================
echo.

set "URL=https://raw.githubusercontent.com/arturayupov/womens-fashion-catalog-open-data/main/data/products.json"
set "OUTPUT=%~dp0fashion-products.json"

echo Downloading genuine Fashion catalogue...
echo Source: Livostyle Open Fashion Data
echo.

curl.exe -L --fail --retry 3 --progress-bar "%URL%" -o "%OUTPUT%"

if errorlevel 1 (
    echo.
    echo ERROR: Catalogue download failed.
    echo Check your internet connection.
    pause
    exit /b 1
)

echo.
echo Checking downloaded JSON file...

powershell.exe -NoProfile -ExecutionPolicy Bypass -Command ^
 "$p='%OUTPUT%'; try { $j=Get-Content -LiteralPath $p -Raw | ConvertFrom-Json; if ($j -is [array]) { $n=$j.Count } else { $n=$j.products.Count }; if ($n -lt 1) { throw 'No products found' }; Write-Host ('Products found: '+$n); Write-Host ('File size: '+[math]::Round((Get-Item $p).Length/1MB,2)+' MB'); } catch { Write-Host ('JSON validation failed: '+$_.Exception.Message); exit 1 }"

if errorlevel 1 (
    echo.
    echo ERROR: Invalid catalogue file.
    pause
    exit /b 1
)

echo.
echo ==========================================
echo DOWNLOAD AND VALIDATION COMPLETED
echo ==========================================
echo.
echo Saved file:
echo %OUTPUT%
echo.
echo Next: Import Fashion products into MongoDB.
echo.
pause
