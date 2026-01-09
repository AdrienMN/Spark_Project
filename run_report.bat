@echo off
REM Script: run_report.bat

echo Running BAL report...

spark-submit --master local[*] --driver-memory 2g --class fr.esilv.SparkMain bal-project\target\bal-addresses-spark-1.0.0.jar report

if %ERRORLEVEL% equ 0 (
    echo Report completed successfully
) else (
    echo Report failed with exit code: %ERRORLEVEL%
)

exit /b %ERRORLEVEL%
