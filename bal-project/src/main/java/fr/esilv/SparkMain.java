package fr.esilv;

public class SparkMain {
    
    public static void main(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: SparkMain <command> [args...]");
            System.err.println("Commands:");
            System.err.println("  daily-integration <date> <csvFile>");
            System.err.println("  report");
            System.err.println("  recompute-dump <date> <outputDir>");
            System.err.println("  compute-diff <parquetDir1> <parquetDir2>");
            System.exit(1);
        }
        
        String command = args[0];
        
        try {
            switch (command) {
                case "daily-integration":
                    if (args.length < 3) {
                        System.err.println("Usage: daily-integration <date> <csvFile>");
                        System.exit(1);
                    }
                    DailyIntegrationJob.run(args[1], args[2]);
                    break;
                    
                case "report":
                    ReportJob.run();
                    break;
                    
                case "recompute-dump":
                    if (args.length < 3) {
                        System.err.println("Usage: recompute-dump <date> <outputDir>");
                        System.exit(1);
                    }
                    RecomputeDumpJob.run(args[1], args[2]);
                    break;
                    
                case "compute-diff":
                    if (args.length < 3) {
                        System.err.println("Usage: compute-diff <parquetDir1> <parquetDir2>");
                        System.exit(1);
                    }
                    ComputeDiffJob.run(args[1], args[2]);
                    break;
                    
                default:
                    System.err.println("Unknown command: " + command);
                    System.exit(1);
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.exit(1);
        }
    }
}
