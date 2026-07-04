// ID:1230500 ; Name:Ahmad Khdair ; Section:2
import java.io.*;
import java.util.Scanner;

public class SalesAnalyzerMultiProcess {

    private static final String[] FILES = {
            "src/data/xaa.csv",
            "src/data/xab.csv",
            "src/data/xac.csv",
            "src/data/xad.csv",
            "src/data/xae.csv",
            "src/data/xaf.csv",
            "src/data/xag.csv",
            "src/data/xah.csv",
            "src/data/xai.csv",
            "src/data/xaj.csv",
            "src/data/xak.csv",
            "src/data/xal.csv",
            "src/data/xam.csv",
            "src/data/xan.csv",
            "src/data/xao.csv",
            "src/data/xap.csv",
            "src/data/xaq.csv",
            "src/data/xar.csv",
            "src/data/xas.csv",
            "src/data/xat.csv"
    };

    static class AggregateResult {
        long totalOrders;
        double totalRevenue;
        double totalProfit;
    }

    public static void main(String[] args) throws Exception {

        if (args.length > 0 && "child".equals(args[0])) { // for children process
            runChild(args);
            return;
        }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        Scanner scanner = new Scanner(System.in);

        System.out.println("Sales Analyzer – Multiprocessing- AhmadKhdair - 1230500");
        System.out.println("Choose filter type:");
        System.out.println("a. Region");
        System.out.println("b. Country");
        System.out.println("c. Item Type");
        System.out.println("d. Sales Channel");
        System.out.print("Enter choice (a/b/c/d): ");

        String choiceInput = scanner.nextLine().trim().toLowerCase();
        if (choiceInput.isEmpty()) {
            System.out.println("No choice entered.");
            return;
        }

        char filterChoice = choiceInput.charAt(0);
        if (filterChoice != 'a' && filterChoice != 'b' &&
                filterChoice != 'c' && filterChoice != 'd') {
            System.out.println("Invalid choice.");
            return;
        }

        System.out.print("Enter filter value: ");
        String filterValue = scanner.nextLine().trim();
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        int[] CHILD_COUNTS = {2, 4, 8, 16, 20}; // fot testing all numOfChildren processes

        System.out.println("\n===== running for 2, 4, 8, 16, 20 child processes =====\n");

        for (int childCount : CHILD_COUNTS) {
            long startTime = System.nanoTime();
            AggregateResult result = runAsParentAggregate(childCount, filterChoice, filterValue);
            long endTime = System.nanoTime();

            double elapsedMs = (endTime - startTime) / 1_000_000.0;

            System.out.println(">>> Child processes = " + childCount);
            System.out.println("Total Orders  : " + result.totalOrders);
            System.out.println("Total Revenue : " + result.totalRevenue);
            System.out.println("Total Profit  : " + result.totalProfit);
            System.out.printf("Elapsed Time  : %.3f ms%n", elapsedMs);
            System.out.println("----------------------------------------\n");
        }
        scanner.close();
    }

    private static AggregateResult runAsParentAggregate(int childCount, char filterChoice, String filterValue) throws Exception {
        Process[] children = new Process[childCount];
        int files = FILES.length;
        int filesPerChild = (files + childCount - 1) / childCount; // divide numOfFiles in children processes

        String javaBin = System.getProperty("java.home") + File.separator + "bin" + File.separator + "java";
        String classpath = System.getProperty("java.class.path");
        String className = SalesAnalyzerMultiProcess.class.getName();
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        for (int i = 0; i < childCount; i++) { // for each child process
            int startIndex = i * filesPerChild;
            int endIndex = Math.min(files, startIndex + filesPerChild);
            ProcessBuilder pb = new ProcessBuilder(javaBin,
                    "-cp",
                    classpath,
                    className,
                    "child",
                    String.valueOf(filterChoice),
                    filterValue,
                    String.valueOf(startIndex),
                    String.valueOf(endIndex));
            children[i] = pb.start();
        }
        AggregateResult total = new AggregateResult();
        for (int i = 0; i < childCount; i++) {
            Process p = children[i];
            if (p == null)
                continue;
            BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
            String line = reader.readLine();
            if (line != null && !line.isEmpty()) {
                String[] parts = line.trim().split(";");
                if (parts.length == 3) {
                    try {
                        long orders = Long.parseLong(parts[0]);
                        double revenue = Double.parseDouble(parts[1]);
                        double profit = Double.parseDouble(parts[2]);
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
                        total.totalOrders += orders;
                        total.totalRevenue += revenue;
                        total.totalProfit += profit;
                    } catch (NumberFormatException ignore) {
                        // ignore
                    }
                }
            }
            p.waitFor();
        }
        return total;
    }

    private static void runChild(String[] args) {
        if (args.length < 5) {
            System.err.println("Child: not enough arguments.");
            return;
        }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        char filterChoice = args[1].charAt(0);
        String filterValue = args[2];
        int startIndex = Integer.parseInt(args[3]);
        int endIndex = Integer.parseInt(args[4]);

        AggregateResult result = new AggregateResult();

        for (int i = startIndex; i < endIndex ; i++) {
            String filePath = FILES[i];
            processSingleFile(filePath, filterChoice, filterValue, result);
        }

        System.out.println(result.totalOrders + ";" +
                result.totalRevenue + ";" +
                result.totalProfit);
    }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
    private static void processSingleFile(String filePath, char filterChoice, String filterValue, AggregateResult result) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String header = br.readLine();
            if (header == null) {
                return;
            }

            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = parseCsvLine(line);
                if (cols.length < 14) {
                    continue;
                }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
                String region = cols[0].trim();
                String country = cols[1].trim();
                String itemType = cols[2].trim();
                String salesChannel = cols[3].trim();
                String totalRevenueStr = cols[11].trim();
                String totalProfitStr = cols[13].trim();

                if (!matchesFilter(filterChoice, filterValue, region, country, itemType, salesChannel)) {
                    continue;
                }

                result.totalOrders++;

                try {
                    double revenue = Double.parseDouble(totalRevenueStr);
                    double profit = Double.parseDouble(totalProfitStr);
                    result.totalRevenue += revenue;
                    result.totalProfit += profit;
                } catch (NumberFormatException ignore) {
                }
            }

        } catch (IOException e) {
            System.err.println("Error reading file " + filePath + ": " + e.getMessage());
        }
    }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
    private static boolean matchesFilter(char filterChoice, String value, String region, String country, String itemType, String salesChannel) {
        switch (filterChoice) {
            case 'a':
                return region.equalsIgnoreCase(value);
            case 'b':
                return country.equalsIgnoreCase(value);
            case 'c':
                return itemType.equalsIgnoreCase(value);
            case 'd':
                return salesChannel.equalsIgnoreCase(value);
            default:
                return false;
        }
    }

    private static String[] parseCsvLine(String line) {
        return line.split(",", -1);
    }
}
