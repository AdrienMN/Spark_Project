#!/bin/bash

# Script: run_daily_file_integration.sh
# Usage: run_daily_file_integration.sh <date> <csvFile>

if [ $# -ne 2 ]; then
    echo "Usage: $0 <date> <csvFile>"
    echo "Example: $0 2025-01-01 /path/to/dump-2025-01-01.csv"
    exit 1
fi

DATE=$1
CSV_FILE=$2

# Check if CSV file exists
if [ ! -f "$CSV_FILE" ]; then
    echo "Error: CSV file not found: $CSV_FILE"
    exit 1
fi

echo "Running daily integration for date: $DATE"
echo "CSV file: $CSV_FILE"

# Run Spark job
spark-submit \
    --master local[*] \
    --driver-memory 2g \
    --class fr.esilv.SparkMain \
    bal-project/target/bal-addresses-spark-1.0.0.jar \
    daily-integration "$DATE" "$CSV_FILE"

EXIT_CODE=$?

if [ $EXIT_CODE -eq 0 ]; then
    echo "Daily integration completed successfully"
else
    echo "Daily integration failed with exit code: $EXIT_CODE"
fi

exit $EXIT_CODE
