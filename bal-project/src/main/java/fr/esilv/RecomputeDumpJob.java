package fr.esilv;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import static org.apache.spark.sql.functions.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class RecomputeDumpJob {
    
    private static final String BAL_DB_PATH = "bal.db";
    private static final String BAL_DIFF_TABLE = "bal_diff";
    
    public static void run(String targetDate, String outputDir) {
        System.out.println("\n=== Recompute Dump at Date ===");
        System.out.println("Target Date: " + targetDate);
        System.out.println("Output Directory: " + outputDir);
        
        SparkSession spark = SparkSession.builder()
            .appName("BAL Recompute Dump - " + targetDate)
            .config("spark.sql.warehouse.dir", BAL_DB_PATH)
            .enableHiveSupport()
            .getOrCreate();
        
        try {
            // Parse target date
            LocalDate target = LocalDate.parse(targetDate, DateTimeFormatter.ISO_LOCAL_DATE);
            
            // Find all diff partitions up to and including target date
            List<String> dates = new ArrayList<>();
            
            // Start from a reasonable date (e.g., 2025-01-01)
            LocalDate startDate = LocalDate.of(2025, 1, 1);
            LocalDate current = startDate;
            
            while (!current.isAfter(target)) {
                String dateStr = current.format(DateTimeFormatter.ISO_LOCAL_DATE);
                String partitionPath = BAL_DB_PATH + "/" + BAL_DIFF_TABLE + "/day=" + dateStr;
                
                // Check if partition exists
                try {
                    Dataset<Row> test = spark.read().parquet(partitionPath);
                    dates.add(dateStr);
                    System.out.println("Found partition: " + dateStr);
                } catch (Exception e) {
                    // Partition doesn't exist, skip it
                }
                
                current = current.plusDays(1);
            }
            
            if (dates.isEmpty()) {
                System.err.println("No data found up to date: " + targetDate);
                System.exit(1);
            }
            
            // Read all partitions WITH partition column
            Dataset<Row> allChanges = null;
            for (String dateStr : dates) {
                String partitionPath = BAL_DB_PATH + "/" + BAL_DIFF_TABLE + "/day=" + dateStr;
                Dataset<Row> partition = spark.read().parquet(partitionPath);
                // Add the day column manually
                partition = partition.withColumn("day", lit(dateStr));
                
                if (allChanges == null) {
                    allChanges = partition;
                } else {
                    allChanges = allChanges.union(partition);
                }
            }
            
            System.out.println("Total changes loaded: " + allChanges.count());
            
            // Register as temp view
            allChanges.createOrReplaceTempView("all_changes");
            
            // Reconstruct the state at target date
            // Strategy: For each ID, take the latest change up to target date
            Dataset<Row> reconstructedData = spark.sql(
                "WITH ranked_changes AS (" +
                "  SELECT *, " +
                "    ROW_NUMBER() OVER (PARTITION BY id ORDER BY day DESC) as rn " +
                "  FROM all_changes " +
                ") " +
                "SELECT * FROM ranked_changes " +
                "WHERE rn = 1 AND change_type != 'DELETE'"
            );
            
            // Remove the change_type, rn, and day columns
            reconstructedData = reconstructedData.drop("change_type", "rn", "day");
            
            long recordCount = reconstructedData.count();
            System.out.println("Reconstructed records: " + recordCount);
            
            // Save to output directory
            reconstructedData.coalesce(1)
                .write()
                .mode(SaveMode.Overwrite)
                .parquet(outputDir);
            
            System.out.println("Dump saved to: " + outputDir);
            System.out.println("=== Recompute completed ===\n");
            
        } catch (Exception e) {
            System.err.println("Error recomputing dump: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            spark.stop();
        }
    }
}
