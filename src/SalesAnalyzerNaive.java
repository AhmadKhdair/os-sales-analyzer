// ID:1230500 ; Name:Ahmad Khdair ; Section:2
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class SalesAnalyzerNaive {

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

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Naive – Single Thread - AhmadKhdair - 1230500");
        System.out.println("Choose filter type:");
        System.out.println("a. Region");
        System.out.println("b. Country");
        System.out.println("c. Item Type");
        System.out.println("d. Sales Channel");
        System.out.print("Enter choice (a/b/c/d): ");

        String choiceInput = scanner.nextLine().trim().toLowerCase();
        if (choiceInput.isEmpty()) {
            System.out.println("No choice entered.");
            scanner.close();
            return;
        }
        char filterChoice = choiceInput.charAt(0);
        if (filterChoice != 'a' && filterChoice != 'b' &&
                filterChoice != 'c' && filterChoice != 'd') {
            System.out.println("Invalid choice.");
            scanner.close();
            return;
        }
        System.out.print("Enter filter value : ");
        String filterValue = scanner.nextLine().trim();
        long startTotal=System.nanoTime();
        long startTime = System.nanoTime();
        AggregateResult result = processAllFilesNaive(filterChoice, filterValue);
        long endTime = System.nanoTime();
        double elapsedMs = (endTime - startTime) / 1_000_000.0; // convert it into milli from nano

        System.out.println("\n===== Result =====");
        System.out.print("Filter: ");
        switch (filterChoice) {
            case 'a':
                System.out.println("Region = " + filterValue);
                break;
            case 'b':
                System.out.println("Country = " + filterValue);
                break;
            case 'c':
                System.out.println("Item Type = " + filterValue);
                break;
            case 'd':
                System.out.println("Sales Channel = " + filterValue);
                break;
        }
        System.out.println("Total Orders : " + result.totalOrders + "\nTotal Revenue: " + result.totalRevenue + "\nTotal Profit : " + result.totalProfit + "\nElapsed Time : " + elapsedMs + " ms");
        long endTotal=System.nanoTime();
        double totalTime=(double)(endTotal-startTotal)/1_000_000;
        double parallelTime=(double)(endTime-startTime)/1_000_000;
        double serialTime=totalTime-parallelTime;
        double serialPortionTime=serialTime/totalTime;
        System.out.println("Total Time:"+totalTime);
        System.out.println("Parallel Time:"+parallelTime);
        System.out.println("Serial Time:"+serialTime);
        System.out.println("Serial Portion:"+serialPortionTime);
        scanner.close();
    }

    private static AggregateResult processAllFilesNaive(char filterChoice, String filterValue) {
        AggregateResult result = new AggregateResult();

        for (String filePath : FILES) {
            processSingleFile(filePath, filterChoice, filterValue, result);
        }

        return result;
    }

    private static void processSingleFile(String filePath, char filterChoice, String filterValue, AggregateResult result){
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String header = br.readLine();
            if (header == null) {
                return;
            }

            String line;
            while ((line = br.readLine()) != null) {
                String[] cols = parseCsvLine(line);
                if (cols.length < 14)
                    continue;

                String region       = cols[0].trim();
                String country      = cols[1].trim();
                String itemType     = cols[2].trim();
                String salesChannel = cols[3].trim();
                String totalRevenueStr = cols[11].trim();
                String totalProfitStr  = cols[13].trim();

                if (!matchesFilter(filterChoice, filterValue, region, country, itemType, salesChannel)) {
                    continue;
                }

                result.totalOrders++;
                try {
                    double revenue = Double.parseDouble(totalRevenueStr);
                    double profit  = Double.parseDouble(totalProfitStr);
                    result.totalRevenue += revenue;
                    result.totalProfit  += profit;
                } catch (NumberFormatException e) {}
            }

        } catch (IOException e) {
            System.err.println("Error reading file " + filePath + ": " + e.getMessage());
        }
    }

    private static boolean matchesFilter(char filterChoice, String value, String region, String country, String itemType, String salesChannel){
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