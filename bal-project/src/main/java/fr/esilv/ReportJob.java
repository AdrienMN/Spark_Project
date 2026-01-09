package fr.esilv;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

public class ReportJob {
    
    private static final String BAL_DB_PATH = "bal.db";
    private static final String BAL_LATEST_TABLE = "bal_latest";
    
    public static void run() {
        System.out.println("\n=== BAL Daily Report ===");
        
        SparkSession spark = SparkSession.builder()
            .appName("BAL Report")
            .config("spark.sql.warehouse.dir", BAL_DB_PATH)
            .enableHiveSupport()
            .getOrCreate();
        
        try {
            String latestPath = BAL_DB_PATH + "/" + BAL_LATEST_TABLE;
            
            Dataset<Row> data = spark.read().parquet(latestPath);
            
            // Total number of addresses
            long totalAddresses = data.count();
            System.out.println("\nTotal addresses in database: " + totalAddresses);
            
            // Number of addresses per department (first 2 digits of code_insee)
            System.out.println("\n=== Addresses per Department ===");
            data.createOrReplaceTempView("addresses");
            
            Dataset<Row> perDepartment = spark.sql(
                "SELECT " +
                "  SUBSTRING(code_insee, 1, 2) as department, " +
                "  COUNT(*) as count " +
                "FROM addresses " +
                "WHERE code_insee IS NOT NULL " +
                "GROUP BY SUBSTRING(code_insee, 1, 2) " +
                "ORDER BY department"
            );
            
            perDepartment.show(100, false);
            
            // Additional statistics
            System.out.println("\n=== Top 10 Communes by Address Count ===");
            Dataset<Row> topCommunes = spark.sql(
                "SELECT " +
                "  nom_commune, " +
                "  code_insee, " +
                "  COUNT(*) as count " +
                "FROM addresses " +
                "WHERE nom_commune IS NOT NULL " +
                "GROUP BY nom_commune, code_insee " +
                "ORDER BY count DESC " +
                "LIMIT 10"
            );
            
            topCommunes.show(false);
            
            System.out.println("=== Report completed ===\n");
            
        } catch (Exception e) {
            System.err.println("Error generating report: " + e.getMessage());
            e.printStackTrace();
        } finally {
            spark.stop();
        }
    }
}
