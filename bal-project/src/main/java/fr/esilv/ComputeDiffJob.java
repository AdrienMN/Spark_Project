package fr.esilv;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import static org.apache.spark.sql.functions.*;

public class ComputeDiffJob {
    
    public static void run(String parquetDir1, String parquetDir2) {
        System.out.println("\n=== Compute Diff Between Files ===");
        System.out.println("Dataset 1: " + parquetDir1);
        System.out.println("Dataset 2: " + parquetDir2);
        
        SparkSession spark = SparkSession.builder()
            .appName("BAL Compute Diff")
            .getOrCreate();
        
        try {
            // Read both datasets
            Dataset<Row> data1 = spark.read().parquet(parquetDir1);
            Dataset<Row> data2 = spark.read().parquet(parquetDir2);
            
            System.out.println("Dataset 1 count: " + data1.count());
            System.out.println("Dataset 2 count: " + data2.count());
            
            // Register as temp views
            data1.createOrReplaceTempView("dataset1");
            data2.createOrReplaceTempView("dataset2");
            
            // Find records only in dataset1 (deletions from perspective of dataset2)
            Dataset<Row> onlyInData1 = spark.sql(
                "SELECT d1.id, d1.nom_voie, d1.nom_commune, 'IN_DATASET1_ONLY' as status " +
                "FROM dataset1 d1 " +
                "LEFT ANTI JOIN dataset2 d2 ON d1.id = d2.id"
            );
            
            // Find records only in dataset2 (insertions from perspective of dataset2)
            Dataset<Row> onlyInData2 = spark.sql(
                "SELECT d2.id, d2.nom_voie, d2.nom_commune, 'IN_DATASET2_ONLY' as status " +
                "FROM dataset2 d2 " +
                "LEFT ANTI JOIN dataset1 d1 ON d2.id = d1.id"
            );
            
            // Find records in both (common)
            Dataset<Row> inBoth = spark.sql(
                "SELECT d1.id, d1.nom_voie, d1.nom_commune, " +
                "  CASE " +
                "    WHEN d1.nom_voie != d2.nom_voie OR d1.nom_commune != d2.nom_commune " +
                "    THEN 'MODIFIED' " +
                "    ELSE 'UNCHANGED' " +
                "  END as status " +
                "FROM dataset1 d1 " +
                "INNER JOIN dataset2 d2 ON d1.id = d2.id"
            );
            
            System.out.println("\n=== Difference Summary ===");
            
            long onlyIn1Count = onlyInData1.count();
            long onlyIn2Count = onlyInData2.count();
            long modifiedCount = inBoth.filter(col("status").equalTo("MODIFIED")).count();
            long unchangedCount = inBoth.filter(col("status").equalTo("UNCHANGED")).count();
            
            System.out.println("Only in Dataset 1: " + onlyIn1Count);
            System.out.println("Only in Dataset 2: " + onlyIn2Count);
            System.out.println("Modified: " + modifiedCount);
            System.out.println("Unchanged: " + unchangedCount);
            
            // Show samples
            if (onlyIn1Count > 0) {
                System.out.println("\n=== Sample: Only in Dataset 1 ===");
                onlyInData1.show(5, false);
            }
            
            if (onlyIn2Count > 0) {
                System.out.println("\n=== Sample: Only in Dataset 2 ===");
                onlyInData2.show(5, false);
            }
            
            if (modifiedCount > 0) {
                System.out.println("\n=== Sample: Modified Records ===");
                inBoth.filter(col("status").equalTo("MODIFIED")).show(5, false);
            }
            
            System.out.println("=== Diff computation completed ===\n");
            
        } catch (Exception e) {
            System.err.println("Error computing diff: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } finally {
            spark.stop();
        }
    }
}
