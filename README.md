# BAL Addresses Spark Processing

Automated solution for incremental processing of French BAL (Base d'Adresses Locale) addresses using Apache Spark.

## Overview

This project implements an efficient long-term storage solution for French address data that:
- Saves only incremental changes (INSERT/UPDATE/DELETE) each day
- Stores changes in partitioned Parquet files (by day)
- Can reconstruct the full dataset at any historical date
- Enables efficient 30+ year data retention

### Storage Efficiency

**Naive approach:** 30 years × 365 days × 2GB = ~21TB  
**Incremental approach:** ~50MB per day × 365 × 30 = ~547GB (40x reduction!)

## Architecture

```
bal.db/
├── bal_diff/              # Incremental changes (partitioned by day)
│   ├── day=2025-01-01/
│   ├── day=2025-01-02/
│   └── ...
└── bal_latest/            # Current snapshot (for quick access)
```

## Requirements

- Java 11 or higher
- Apache Maven 3.6+
- Apache Spark 3.5.0 (provided at runtime)
- Python 3.7+ (for test data generation)

## Build Instructions

```bash
cd bal-project
mvn clean install
```

This creates: `target/bal-addresses-spark-1.0.0.jar`

## Usage

### 1. Daily File Integration

Process a new CSV file and compute incremental changes:

```bash
./run_daily_file_integration.sh 2025-01-01 /path/to/dump-2025-01-01.csv
```

**What it does:**
- Reads the new CSV file
- Compares with previous day's data
- Identifies INSERT/UPDATE/DELETE changes
- Saves changes to `bal.db/bal_diff/day=YYYY-MM-DD/`
- Updates latest snapshot

### 2. Generate Report

Display statistics on current data:

```bash
./run_report.sh
```

**Output:**
- Total number of addresses
- Addresses per department (first 2 digits of INSEE code)
- Top 10 communes by address count

### 3. Recompute Dump at Date

Reconstruct the full dataset as it existed on a specific date:

```bash
./recompute_and_extract_dump_at_date.sh 2025-01-24 /tmp/dumpA
```

**What it does:**
- Reads all incremental changes up to target date
- Applies changes in chronological order
- Exports full dataset to output directory

### 4. Compare Two Datasets

Compute differences between two Parquet datasets:

```bash
./compute_diff_between_files.sh /tmp/dumpA /tmp/dumpB
```

**Output:**
- Records only in Dataset 1
- Records only in Dataset 2
- Modified records (same ID, different data)
- Unchanged records

## CSV Format

The French BAL addresses CSV uses semicolon (`;`) as delimiter with these columns:

```
id;id_fantoir;numero;rep;nom_voie;code_postal;code_insee;nom_commune;...
```

**Key columns:**
- `id`: Unique identifier (primary key)
- `code_insee`: INSEE commune code (first 2 digits = department)
- `nom_voie`: Street name
- `numero`: House number
- `nom_commune`: Commune name

## Testing

### Generate Test Data

```bash
python3 generate_test_data.py
```

Generates 50 CSV files (2025-01-01 to 2025-02-19) with:
- Initial dataset: 5,000 addresses
- Daily changes: 3% modification rate (insertions/updates/deletions)

### Run Integration Tests

```bash
./test_integration.sh
```

**Test workflow:**
1. Generates 50 days of test data
2. Processes daily integrations
3. Runs reports
4. Recomputes dumps at 2 specific dates
5. Compares the dumps
6. Verifies output structure

## Implementation Details

### Change Detection Algorithm

```java
// Insertions: in new but not in previous
SELECT * FROM new LEFT ANTI JOIN previous ON new.id = previous.id

// Deletions: in previous but not in new
SELECT * FROM previous LEFT ANTI JOIN new ON previous.id = new.id

// Updates: in both but with different values
SELECT * FROM new 
INNER JOIN previous ON new.id = previous.id 
WHERE new.data != previous.data
```

### Date Reconstruction

To reconstruct data at date D:
1. Read all partitions from day=start to day=D
2. For each ID, take the latest change
3. Exclude records with change_type='DELETE'

### Partitioning Strategy

- **Partition key:** day (date)
- **Format:** `day=YYYY-MM-DD`
- **Benefit:** Easy to query specific date ranges

## Performance Considerations

### Spark Configuration

```bash
--master local[*]           # Use all available cores
--driver-memory 2g          # Adjust based on dataset size
```

### Optimization Tips

1. **Coalesce output:** Single file per partition for small daily changes
2. **Parquet compression:** Snappy (default) provides good balance
3. **Schema evolution:** Parquet handles schema changes gracefully
4. **Predicate pushdown:** Date partitioning enables efficient queries

## Windows Compatibility

The scripts use `/` paths but Spark handles Windows paths (`C:/data/`) automatically.

For Windows users:
- Use forward slashes: `C:/data/dump-2025-01-01.csv`
- Or double backslashes: `C:\\data\\dump-2025-01-01.csv`

## Troubleshooting

### Error: "File not found"

Check that:
- CSV file exists at specified path
- Path uses correct separators for your OS

### Error: "Out of memory"

Increase driver memory:
```bash
--driver-memory 4g
```

### Error: "No previous data found"

This is normal for the first run. All records are treated as INSERTs.

### Date command issues (macOS/Linux)

The test script includes fallbacks for different date command implementations.

## Project Structure

```
bal-project/
├── pom.xml                          # Maven configuration
├── src/main/java/fr/esilv/
│   ├── SparkMain.java              # Main entry point
│   ├── Address.java                # Address data model
│   ├── DailyIntegrationJob.java   # Daily processing
│   ├── ReportJob.java              # Statistics generation
│   ├── RecomputeDumpJob.java      # Historical reconstruction
│   └── ComputeDiffJob.java        # Dataset comparison
└── target/
    └── bal-addresses-spark-1.0.0.jar

Scripts:
├── run_daily_file_integration.sh
├── run_report.sh
├── recompute_and_extract_dump_at_date.sh
├── compute_diff_between_files.sh
├── generate_test_data.py
└── test_integration.sh
```

## Future Enhancements

Potential improvements:
- Add data quality checks and validation
- Implement incremental backup to cloud storage
- Add web interface for querying historical data
- Support for real-time streaming updates
- Implement data compaction for very old partitions
- Add support for multiple concurrent versions

## License

Educational project for ESILV Big Data course.

## Author

Created as a demonstration of incremental data processing with Apache Spark.
