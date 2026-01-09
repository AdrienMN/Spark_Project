@echo off
REM Script: compute_diff_between_files.bat
REM Usage: compute_diff_between_files.bat <parquetDir1> <parquetDir2>

if "%~2"=="" (
    echo Usage: %0 ^<parquetDir1^> ^<parquetDir2^>
    echo Example: %0 C:\temp\dumpA C:\temp\dumpB
    exit /b 1
)

set PARQUET_DIR1=%~1
set PARQUET_DIR2=%~2

echo Computing diff between:
echo   Dataset 1: %PARQUET_DIR1%
echo   Dataset 2: %PARQUET_DIR2%

spark-submit --master local[*] --driver-memory 2g --class fr.esilv.SparkMain bal-project\target\bal-addresses-spark-1.0.0.jar compute-diff "%PARQUET_DIR1%" "%PARQUET_DIR2%"

if %ERRORLEVEL% equ 0 (
    echo Diff computation completed successfully
) else (
    echo Diff computation failed with exit code: %ERRORLEVEL%
)

exit /b %ERRORLEVEL%
