@echo off
REM Script: recompute_and_extract_dump_at_date.bat
REM Usage: recompute_and_extract_dump_at_date.bat <date> <outputDir>

if "%~2"=="" (
    echo Usage: %0 ^<date^> ^<outputDir^>
    echo Example: %0 2025-01-24 C:\temp\dumpA
    exit /b 1
)

set DATE=%~1
set OUTPUT_DIR=%~2

echo Recomputing dump at date: %DATE%
echo Output directory: %OUTPUT_DIR%

spark-submit --master local[*] --driver-memory 2g --class fr.esilv.SparkMain bal-project\target\bal-addresses-spark-1.0.0.jar recompute-dump "%DATE%" "%OUTPUT_DIR%"

if %ERRORLEVEL% equ 0 (
    echo Recompute dump completed successfully
) else (
    echo Recompute dump failed with exit code: %ERRORLEVEL%
)

exit /b %ERRORLEVEL%
