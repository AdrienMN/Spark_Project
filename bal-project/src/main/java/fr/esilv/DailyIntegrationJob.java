package fr.esilv;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import static org.apache.spark.sql.functions.*;

public class DailyIntegrationJob {
    
    private static final String BAL_DB_PATH = "bal.db";
    private static final String BAL_DIFF_TABLE = "bal_diff";
    private static final String BAL_LATEST_TABLE = "bal_latest";
    
    public static void run(String date, String csvFile) {
        System.out.println("=== Daily Integration Job ===");
        System.out.println("Date: " + date);
        System.out.println("CSV File: " + csvFile);
        
        SparkSession spark = SparkSession.builder()
            .appName("BAL Daily Integration - " + date)
            .config("spark.sql.warehouse.dir", BAL_DB_PATH)
            .enableHiveSupport()
            .getOrCreate();
        
        try {
            // Read the new CSV file
            Dataset<Row> newData = readCSV(spark, csvFile);
            System.out.println("New data count: " + newData.count());
            
            // Path to latest data
            String latestPath = BAL_DB_PATH + "/" + BAL_LATEST_TABLE;
            
            Dataset<Row> previousData = null;
            try {
                // Try to read previous data
                previousData = spark.read().parquet(latestPath);
                System.out.println("Previous data count: " + previousData.count());
            } catch (Exception e) {
                System.out.println("No previous data found. This is the first load.");
            }
            
            // Compute differences
            Dataset<Row> diff;
            if (previousData == null) {
                // First load - all records are insertions
                diff = newData.withColumn("change_type", lit("INSERT"));
            } else {
                diff = computeDifferences(spark, previousData, newData);
            }
            
            long diffCount = diff.count();
            System.out.println("Differences found: " + diffCount);
            
            if (diffCount > 0) {
                // Save differences partitioned by day
                String diffPath = BAL_DB_PATH + "/" + BAL_DIFF_TABLE + "/day=" + date;
                diff.coalesce(1)
                    .write()
                    .mode(SaveMode.Overwrite)
                    .parquet(diffPath);
                System.out.println("Differences saved to: " + diffPath);
                
                // Show sample of changes
                System.out.println("\n=== Sample of changes ===");
                diff.groupBy("change_type").count().show();
            }
            
            // Update the latest snapshot
            newData.coalesce(1)
                .write()
                .mode(SaveMode.Overwrite)
                .parquet(latestPath);
            System.out.println("Latest snapshot updated: " + latestPath);
            
            System.out.println("=== Integration completed successfully ===\n");
            
        } finally {
            spark.stop();
        }
    }
    
    private static Dataset<Row> readCSV(SparkSession spark, String csvFile) {
        // Handle both .gz and regular CSV files
        return spark.read()
            .option("header", "true")
            .option("inferSchema", "true")
            .option("delimiter", ";")
            .option("quote", "\"")
            .option("escape", "\"")
            .option("multiLine", "true")
            .option("encoding", "UTF-8")
            .csv(csvFile);
    }
    
    private static Dataset<Row> computeDifferences(SparkSession spark, 
                                                   Dataset<Row> previousData, 
                                                   Dataset<Row> newData) {
        // Register as temp views
        previousData.createOrReplaceTempView("previous");
        newData.createOrReplaceTempView("new");
        
        // Find insertions (in new but not in previous)
        Dataset<Row> insertions = spark.sql(
            "SELECT n.*, 'INSERT' as change_type " +
            "FROM new n " +
            "LEFT ANTI JOIN previous p ON n.id = p.id"
        );
        
        // Find deletions (in previous but not in new)
        Dataset<Row> deletions = spark.sql(
            "SELECT p.*, 'DELETE' as change_type " +
            "FROM previous p " +
            "LEFT ANTI JOIN new n ON p.id = n.id"
        );
        
        // Find updates (in both but with different values)
        // We'll compare by checking if the entire row is different
        Dataset<Row> updates = spark.sql(
            "SELECT n.*, 'UPDATE' as change_type " +
            "FROM new n " +
            "INNER JOIN previous p ON n.id = p.id " +
            "WHERE NOT (" +
            "  COALESCE(n.id_fantoir, '') = COALESCE(p.id_fantoir, '') AND " +
            "  COALESCE(n.numero, '') = COALESCE(p.numero, '') AND " +
            "  COALESCE(n.rep, '') = COALESCE(p.rep, '') AND " +
            "  COALESCE(n.nom_voie, '') = COALESCE(p.nom_voie, '') AND " +
            "  COALESCE(n.code_postal, '') = COALESCE(p.code_postal, '') AND " +
            "  COALESCE(n.code_insee, '') = COALESCE(p.code_insee, '') AND " +
            "  COALESCE(n.nom_commune, '') = COALESCE(p.nom_commune, '')" +
            ")"
        );
        
        // Union all changes
        return insertions.union(deletions).union(updates);
    }
}
