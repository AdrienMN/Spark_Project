# Quick Start Guide - BAL Addresses Spark Project

## Prerequisites Installation

### 1. Install Java JDK 11+
- Download from: https://adoptium.net/
- Set JAVA_HOME environment variable

### 2. Install Apache Maven
- Download from: https://maven.apache.org/download.cgi
- Add to PATH

### 3. Install Apache Spark
- Download from: https://spark.apache.org/downloads.html
- Version: 3.5.0 (Pre-built for Apache Hadoop 3.3)
- Extract and add `bin` directory to PATH
- Set SPARK_HOME environment variable

### 4. Install Python 3.7+
- For test data generation only

## Setup Steps

### Step 1: Extract the Project
```bash
# Extract the zip file to your desired location
unzip bal-addresses-spark.zip
cd bal-addresses-spark
```

### Step 2: Build the Project
```bash
cd bal-project
mvn clean install
```

Expected output:
```
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
```

The JAR file will be created at: `bal-project/target/bal-addresses-spark-1.0.0.jar`

### Step 3: Generate Test Data
```bash
# Go back to project root
cd ..

# Generate 50 days of test data
python3 generate_test_data.py
```

This creates CSV files in `test-data/` directory.

## Running the Tests

### Option 1: Full Integration Test (Linux/Mac)
```bash
./test_integration.sh
```

### Option 2: Manual Step-by-Step Testing

#### A. Process Daily Files
```bash
# Linux/Mac
./run_daily_file_integration.sh 2025-01-01 test-data/dump-2025-01-01.csv
./run_daily_file_integration.sh 2025-01-02 test-data/dump-2025-01-02.csv
# ... continue for all days

# Windows
run_daily_file_integration.bat 2025-01-01 test-data/dump-2025-01-01.csv
run_daily_file_integration.bat 2025-01-02 test-data/dump-2025-01-02.csv
```

#### B. Generate Report
```bash
# Linux/Mac
./run_report.sh

# Windows
run_report.bat
```

#### C. Recompute Historical Dumps
```bash
# Linux/Mac
mkdir -p /tmp/dumpA /tmp/dumpB
./recompute_and_extract_dump_at_date.sh 2025-01-24 /tmp/dumpA
./recompute_and_extract_dump_at_date.sh 2025-02-10 /tmp/dumpB

# Windows
mkdir C:\temp\dumpA C:\temp\dumpB
recompute_and_extract_dump_at_date.bat 2025-01-24 C:/temp/dumpA
recompute_and_extract_dump_at_date.bat 2025-02-10 C:/temp/dumpB
```

#### D. Compare Dumps
```bash
# Linux/Mac
./compute_diff_between_files.sh /tmp/dumpA /tmp/dumpB

# Windows
compute_diff_between_files.bat C:/temp/dumpA C:/temp/dumpB
```

## Expected Output Structure

After running the integration, you should see:

```
bal.db/
├── bal_diff/
│   ├── day=2025-01-01/
│   │   └── part-00000-xxx.parquet
│   ├── day=2025-01-02/
│   │   └── part-00000-xxx.parquet
│   ├── ...
│   └── day=2025-02-19/
│       └── part-00000-xxx.parquet
└── bal_latest/
    └── part-00000-xxx.parquet
```

## Verifying Results

### Check Number of Partitions
```bash
# Linux/Mac
ls -la bal.db/bal_diff/ | grep "day=" | wc -l

# Windows (PowerShell)
(Get-ChildItem bal.db/bal_diff -Directory -Filter "day=*").Count
```

Should show: 50 partitions (or 49 if first day has no diff)

### Check Latest Snapshot
```bash
# Linux/Mac
ls -lh bal.db/bal_latest/

# Windows
dir bal.db\bal_latest\
```

Should show 1 parquet file with the latest snapshot.

## Troubleshooting

### Issue: "spark-submit command not found"
**Solution:** Add Spark bin directory to PATH or use full path:
```bash
/path/to/spark/bin/spark-submit ...
```

### Issue: "JAVA_HOME not set"
**Solution:** Set environment variable:
```bash
# Linux/Mac
export JAVA_HOME=/path/to/jdk
export PATH=$JAVA_HOME/bin:$PATH

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-11
set PATH=%JAVA_HOME%\bin;%PATH%
```

### Issue: Maven build fails
**Solution:** Check Maven is installed:
```bash
mvn --version
```

### Issue: Out of memory during Spark job
**Solution:** Increase driver memory in scripts:
```bash
--driver-memory 4g  # or even 8g for large datasets
```

### Issue: Windows path issues
**Solution:** Use forward slashes even on Windows:
```
C:/data/file.csv  ✓ Correct
C:\data\file.csv  ✗ May cause issues
```

## Performance Metrics

With the test dataset (5000-6000 addresses):
- Daily integration: ~10-20 seconds
- Report generation: ~5-10 seconds  
- Dump recomputation: ~15-30 seconds
- Diff computation: ~10-15 seconds

## Next Steps

1. **Use Real Data:** Replace test CSV files with actual BAL downloads
2. **Schedule Daily Runs:** Use cron (Linux) or Task Scheduler (Windows)
3. **Scale Up:** Adjust Spark configuration for larger datasets
4. **Monitor Storage:** Track incremental storage growth over time

## Support

For issues or questions:
1. Check the README.md for detailed documentation
2. Review the Java source code for implementation details
3. Check Spark logs in the current directory

## License

Educational project - ESILV Big Data Course
