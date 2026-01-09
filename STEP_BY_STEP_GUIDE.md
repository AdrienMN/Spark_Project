# 🚀 Step-by-Step Execution Guide

## Complete Walkthrough: From Zero to Running System

This guide walks you through every step needed to build and run the BAL Addresses Spark project.

---

## 📋 Prerequisites Checklist

Before starting, ensure you have:

- [ ] Java JDK 11 or higher installed
- [ ] Apache Maven installed
- [ ] Apache Spark 3.5.0 downloaded and extracted
- [ ] Python 3.7+ installed (for test data only)
- [ ] At least 10GB free disk space
- [ ] 8GB+ RAM available

### Quick Verification Commands

```bash
# Check Java
java -version
# Should show: java version "11" or higher

# Check Maven
mvn -version
# Should show: Apache Maven 3.6.x or higher

# Check Python
python3 --version
# Should show: Python 3.7.x or higher

# Check Spark (if added to PATH)
spark-submit --version
# Should show: version 3.5.0
```

---

## 📦 Step 1: Extract the Project

```bash
# Linux/Mac
cd ~/Desktop
unzip bal-addresses-spark.zip
cd bal-addresses-spark

# Windows
# Extract ZIP to C:\projects\bal-addresses-spark
# Open Command Prompt or PowerShell
cd C:\projects\bal-addresses-spark
```

**Verify extraction:**
```bash
ls -la
# You should see:
# - bal-project/
# - *.sh scripts (Linux/Mac)
# - *.bat scripts (Windows)
# - *.md documentation
# - generate_test_data.py
```

---

## 🔨 Step 2: Build the Maven Project

```bash
# Navigate to the Java project
cd bal-project

# Clean and build
mvn clean install
```

**Expected Output:**
```
[INFO] Scanning for projects...
[INFO] 
[INFO] ---------< fr.esilv:bal-addresses-spark >----------
[INFO] Building BAL Addresses Spark Processing 1.0.0
[INFO] --------------------------------[ jar ]-------------
[INFO] 
[INFO] --- maven-clean-plugin:2.5:clean (default-clean) @ bal-addresses-spark ---
[INFO] Deleting target
[INFO] 
[INFO] --- maven-resources-plugin:2.6:resources ---
[INFO] --- maven-compiler-plugin:3.11.0:compile ---
[INFO] Compiling 6 source files to target/classes
[INFO] 
[INFO] --- maven-shade-plugin:3.5.0:shade ---
[INFO] Including org.apache.spark:spark-core_2.12:jar:3.5.0
[INFO] Building jar: target/bal-addresses-spark-1.0.0.jar
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  45.234 s
[INFO] ------------------------------------------------------------------------
```

**Verify JAR creation:**
```bash
ls -lh target/*.jar
# Should show: bal-addresses-spark-1.0.0.jar (size ~10-15 MB)
```

**Go back to project root:**
```bash
cd ..
```

---

## 🧪 Step 3: Generate Test Data

```bash
# Run the test data generator
python3 generate_test_data.py
```

**Expected Output:**
```
Generating initial dataset...
Generated: test-data/dump-2025-01-01.csv (5000 records)
Generated: test-data/dump-2025-01-02.csv (5015 records)
Generated: test-data/dump-2025-01-03.csv (5030 records)
...
Generated: test-data/dump-2025-02-19.csv (5784 records)

Test data generation complete!
Generated 50 CSV files in test-data/
```

**Verify test data:**
```bash
ls -la test-data/ | wc -l
# Should show: 52 (50 CSV files + . + ..)

# Check a sample file
head -3 test-data/dump-2025-01-01.csv
```

---

## 🏃 Step 4: Run Your First Integration

### Option A: Single Day (Manual)

```bash
# Linux/Mac
./run_daily_file_integration.sh 2025-01-01 test-data/dump-2025-01-01.csv

# Windows
run_daily_file_integration.bat 2025-01-01 test-data/dump-2025-01-01.csv
```

**Expected Output:**
```
Running daily integration for date: 2025-01-01
CSV file: test-data/dump-2025-01-01.csv

=== Daily Integration Job ===
Date: 2025-01-01
CSV File: test-data/dump-2025-01-01.csv
New data count: 5000
No previous data found. This is the first load.
Differences found: 5000

=== Sample of changes ===
+-----------+-----+
|change_type|count|
+-----------+-----+
|     INSERT| 5000|
+-----------+-----+

Differences saved to: bal.db/bal_diff/day=2025-01-01
Latest snapshot updated: bal.db/bal_latest
=== Integration completed successfully ===

Daily integration completed successfully
```

**Verify output:**
```bash
ls -la bal.db/
ls -la bal.db/bal_diff/day=2025-01-01/
ls -la bal.db/bal_latest/
```

### Option B: Multiple Days

```bash
# Process days 2 and 3
./run_daily_file_integration.sh 2025-01-02 test-data/dump-2025-01-02.csv
./run_daily_file_integration.sh 2025-01-03 test-data/dump-2025-01-03.csv
```

---

## 📊 Step 5: Generate Your First Report

```bash
# Linux/Mac
./run_report.sh

# Windows
run_report.bat
```

**Expected Output:**
```
=== BAL Daily Report ===

Total addresses in database: 5030

=== Addresses per Department ===
+----------+------+
|department|count |
+----------+------+
|13        |503   |
|31        |478   |
|33        |512   |
|34        |489   |
|35        |521   |
|44        |498   |
|59        |476   |
|67        |533   |
|69        |509   |
|75        |511   |
+----------+------+

=== Top 10 Communes by Address Count ===
+-----------------+-----------+-----+
|nom_commune      |code_insee |count|
+-----------------+-----------+-----+
|Strasbourg 45    |67045      |12   |
|Bordeaux 38      |33038      |11   |
|Paris 27         |75027      |11   |
...
+-----------------+-----------+-----+

=== Report completed ===
```

---

## 🎯 Step 6: Full Integration Test

### Linux/Mac: Automated Test

```bash
./test_integration.sh
```

This will:
1. Clean previous data
2. Generate test data
3. Build the project
4. Process 50 days
5. Generate reports
6. Recompute dumps
7. Compare dumps
8. Verify structure

**Runtime:** ~10-15 minutes

### Windows: Manual Loop

```batch
@echo off
setlocal enabledelayedexpansion

REM Process days 1-50
for /L %%i in (1,1,50) do (
    echo Processing day %%i
    python -c "from datetime import datetime, timedelta; print((datetime(2025,1,1) + timedelta(days=%%i-1)).strftime('%%Y-%%m-%%d'))" > temp.txt
    set /p DATE=<temp.txt
    del temp.txt
    
    run_daily_file_integration.bat !DATE! test-data\dump-!DATE!.csv
    
    REM Run report every 10 days
    set /a mod=%%i %% 10
    if !mod! equ 0 run_report.bat
)

echo All days processed!
```

---

## 🔍 Step 7: Recompute Historical Dumps

```bash
# Create output directories
mkdir -p /tmp/dumpA /tmp/dumpB
# Windows: mkdir C:\temp\dumpA C:\temp\dumpB

# Recompute dump at 2025-01-24
./recompute_and_extract_dump_at_date.sh 2025-01-24 /tmp/dumpA
# Windows: recompute_and_extract_dump_at_date.bat 2025-01-24 C:/temp/dumpA

# Recompute dump at 2025-02-10
./recompute_and_extract_dump_at_date.sh 2025-02-10 /tmp/dumpB
# Windows: recompute_and_extract_dump_at_date.bat 2025-02-10 C:/temp/dumpB
```

**Expected Output:**
```
=== Recompute Dump at Date ===
Target Date: 2025-01-24
Output Directory: /tmp/dumpA
Found partition: 2025-01-01
Found partition: 2025-01-02
...
Found partition: 2025-01-24
Total changes loaded: 120450
Reconstructed records: 5354
Dump saved to: /tmp/dumpA
=== Recompute completed ===
```

**Verify dumps:**
```bash
ls -lh /tmp/dumpA/
ls -lh /tmp/dumpB/
# Windows: dir C:\temp\dumpA\ & dir C:\temp\dumpB\
```

---

## 🔄 Step 8: Compare the Two Dumps

```bash
# Linux/Mac
./compute_diff_between_files.sh /tmp/dumpA /tmp/dumpB

# Windows
compute_diff_between_files.bat C:/temp/dumpA C:/temp/dumpB
```

**Expected Output:**
```
=== Compute Diff Between Files ===
Dataset 1: /tmp/dumpA
Dataset 2: /tmp/dumpB
Dataset 1 count: 5354
Dataset 2 count: 5631

=== Difference Summary ===
Only in Dataset 1: 89
Only in Dataset 2: 366
Modified: 187
Unchanged: 5265

=== Sample: Only in Dataset 2 ===
+------------------+--------------------+----------------+----------------+
|id                |nom_voie            |nom_commune     |status          |
+------------------+--------------------+----------------+----------------+
|75027_0134_0052   |Rue de Rivoli       |Paris 27        |IN_DATASET2_ONLY|
|33038_0089_0073   |Boulevard Gambetta  |Bordeaux 38     |IN_DATASET2_ONLY|
...
+------------------+--------------------+----------------+----------------+

=== Diff computation completed ===
```

---

## ✅ Step 9: Verify Output Structure

```bash
# Check directory structure
tree -L 2 bal.db/
# Or on Windows: dir /s bal.db

# Expected structure:
# bal.db/
# ├── bal_diff/
# │   ├── day=2025-01-01/
# │   ├── day=2025-01-02/
# │   └── ... (49 or 50 partitions)
# └── bal_latest/
#     └── part-00000-xxx.parquet

# Count partitions
find bal.db/bal_diff -name "day=*" -type d | wc -l
# Windows: dir /s /b bal.db\bal_diff | find "day=" | find /c "day="
```

**Check file sizes:**
```bash
du -sh bal.db/bal_diff/
du -sh bal.db/bal_latest/
# Windows: dir /s bal.db
```

---

## 🎓 Understanding the Output

### File: bal.db/bal_diff/day=2025-01-02/part-xxxx.parquet

This Parquet file contains the changes that occurred on 2025-01-02:
- New addresses (INSERT)
- Modified addresses (UPDATE)
- Removed addresses (DELETE)

### File: bal.db/bal_latest/part-xxxx.parquet

This Parquet file contains the complete current snapshot of all addresses.

### Reading Parquet Files

You can inspect Parquet files using Spark:

```python
# Using PySpark
from pyspark.sql import SparkSession

spark = SparkSession.builder.appName("Inspect").getOrCreate()

# Read a specific partition
df = spark.read.parquet("bal.db/bal_diff/day=2025-01-02")
df.show(10)
df.printSchema()
df.groupBy("change_type").count().show()

# Read latest
latest = spark.read.parquet("bal.db/bal_latest")
latest.show(10)
```

Or using command-line tools:
```bash
# Using parquet-tools (install with: pip install parquet-tools)
parquet-tools show bal.db/bal_latest/part-*.parquet
```

---

## 🐛 Troubleshooting Common Issues

### Issue 1: "Command not found: spark-submit"

**Solution:**
```bash
# Add Spark to PATH
export SPARK_HOME=/path/to/spark-3.5.0
export PATH=$SPARK_HOME/bin:$PATH

# Or use full path
/path/to/spark-3.5.0/bin/spark-submit ...
```

### Issue 2: "JAVA_HOME not set"

**Solution:**
```bash
# Linux/Mac
export JAVA_HOME=/usr/lib/jvm/java-11-openjdk
export PATH=$JAVA_HOME/bin:$PATH

# Windows
set JAVA_HOME=C:\Program Files\Java\jdk-11
set PATH=%JAVA_HOME%\bin;%PATH%
```

### Issue 3: "Out of memory"

**Solution:**
Edit the scripts to increase memory:
```bash
# Change --driver-memory 2g to --driver-memory 4g or 8g
spark-submit --driver-memory 8g ...
```

### Issue 4: "File not found" (Windows paths)

**Solution:**
Always use forward slashes, even on Windows:
```bash
✓ Correct:  C:/data/file.csv
✗ Wrong:    C:\data\file.csv
```

### Issue 5: Maven build fails

**Solution:**
```bash
# Clean Maven cache
mvn clean

# Update dependencies
mvn clean install -U

# Skip tests if needed
mvn clean install -DskipTests
```

---

## 📈 Next Steps

### 1. Use Real Data

Download actual French BAL data:
```bash
wget https://adresse.data.gouv.fr/data/ban/adresses/latest/csv-bal/adresses-france.csv.gz
gunzip adresses-france.csv.gz

# Process it
./run_daily_file_integration.sh $(date +%Y-%m-%d) adresses-france.csv
```

### 2. Schedule Daily Processing

**Linux (cron):**
```bash
# Edit crontab
crontab -e

# Add daily job at 2 AM
0 2 * * * cd /path/to/project && ./run_daily_file_integration.sh $(date +%Y-%m-%d) /data/latest.csv
```

**Windows (Task Scheduler):**
1. Open Task Scheduler
2. Create Basic Task
3. Set trigger: Daily at 2:00 AM
4. Action: Start a program
5. Program: `run_daily_file_integration.bat`
6. Arguments: `2025-01-08 C:/data/latest.csv`

### 3. Monitor Storage Growth

```bash
# Daily storage check
du -sh bal.db/bal_diff/ bal.db/bal_latest/

# Track over time
echo "$(date),$(du -s bal.db | cut -f1)" >> storage_log.csv
```

---

## 🎉 Success Criteria

You have successfully completed the project when:

- [x] Maven build completes without errors
- [x] Test data is generated (50 CSV files)
- [x] First integration runs successfully
- [x] Report displays statistics
- [x] Historical dumps can be recomputed
- [x] Diff computation works
- [x] Directory structure matches expectations
- [x] Parquet files are created in partitions

---

## 📚 Additional Resources

- **Full Documentation:** See `README.md`
- **Quick Reference:** See `QUICKSTART.md`
- **Submission Details:** See `PROJECT_SUBMISSION.md`
- **Source Code:** Check `bal-project/src/main/java/fr/esilv/`

---

## 🎯 Key Takeaways

1. **Build once:** `mvn clean install`
2. **Run often:** Daily integration for each new CSV
3. **Monitor always:** Regular reports to track growth
4. **Query anytime:** Historical reconstruction at any date

---

**Congratulations! You're now ready to process French BAL addresses at scale! 🚀**
