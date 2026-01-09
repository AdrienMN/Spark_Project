@echo off
REM Script: run_daily_file_integration.bat
REM Usage: run_daily_file_integration.bat <date> <csvFile>

if "%~2"=="" (
    echo Usage: %0 ^<date^> ^<csvFile^>
    echo Example: %0 2025-01-01 test-data\dump-2025-01-01.csv
    exit /b 1
)

set DATE=%~1
set CSV_FILE=%~2

if not exist "%CSV_FILE%" (
    echo Error: CSV file not found: %CSV_FILE%
    exit /b 1
)

echo Running daily integration for date: %DATE%
echo CSV file: %CSV_FILE%

spark-submit --master local[*] --driver-memory 2g --class fr.esilv.SparkMain bal-project\target\bal-addresses-spark-1.0.0.jar daily-integration "%DATE%" "%CSV_FILE%"

if %ERRORLEVEL% equ 0 (
    echo Daily integration completed successfully
) else (
    echo Daily integration failed with exit code: %ERRORLEVEL%
)

exit /b %ERRORLEVEL%
