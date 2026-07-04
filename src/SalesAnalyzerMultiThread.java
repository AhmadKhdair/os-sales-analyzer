// ID:1230500 ; Name:Ahmad Khdair ; Section:2
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Scanner;

public class SalesAnalyzerMultiThread {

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

    static class WorkerThread extends Thread {
        private final int startIndex;
        private final int endIndex;
        private final char filterChoice;
        private final String filterValue;
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        private final AggregateResult result = new AggregateResult();

        WorkerThread(int startIndex, int endIndex, char filterChoice, String filterValue) {
            this.startIndex = startIndex;
            this.endIndex = endIndex;
            this.filterChoice = filterChoice;
            this.filterValue = filterValue;
        }

        @Override
        public void run() {
            for (int i = startIndex; i < endIndex ; i++) {
                String filePath = FILES[i];
                processSingleFile(filePath, filterChoice, filterValue, result);
            }
        }
        AggregateResult getResult() {
            return result;
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        System.out.println("===== Sales Analyzer – Multithreading - AhmadKhdair - 1230500 =====");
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

        int[] THREAD_COUNTS = {2, 4, 8, 16, 20};

        System.out.println("\n===== running for 2, 4, 8, 16, 20 threads =====\n");
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        for (int threadCount : THREAD_COUNTS) {
            long startTime = System.nanoTime();
            AggregateResult result = runWithThreads(threadCount, filterChoice, filterValue);
            long endTime = System.nanoTime();

            double elapsedMs = (endTime - startTime) / 1_000_000.0;

            System.out.println(">>> Threads = " + threadCount);
            System.out.println("Total Orders  : " + result.totalOrders);
            System.out.println("Total Revenue : " + result.totalRevenue);
            System.out.println("Total Profit  : " + result.totalProfit);
            System.out.printf("Elapsed Time  : %.3f ms%n", elapsedMs);
            System.out.println("----------------------------------------\n");
        }

        scanner.close();
    }

    private static AggregateResult runWithThreads(int threadCount, char filterChoice, String filterValue) throws InterruptedException {

        int files = FILES.length;
        int filesPerThread = (files + threadCount - 1) / threadCount;

        WorkerThread[] workers = new WorkerThread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            int startIndex = i * filesPerThread;
            int endIndex = Math.min(files, startIndex + filesPerThread);
            workers[i] = new WorkerThread(startIndex, endIndex, filterChoice, filterValue);
            workers[i].start();
        }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        AggregateResult total = new AggregateResult();

        for (int i = 0; i < threadCount; i++) {
            WorkerThread w = workers[i];
            if (w == null)
                continue;

            w.join();

            AggregateResult r = w.getResult();
            total.totalOrders += r.totalOrders;
            total.totalRevenue += r.totalRevenue;
            total.totalProfit += r.totalProfit;
        }

        return total;
    }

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
                    result.totalRevenue += Double.parseDouble(totalRevenueStr);
                    result.totalProfit += Double.parseDouble(totalProfitStr);
                }
                catch (NumberFormatException ignore) {
                }
            }
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
        } catch (IOException e) {
            System.err.println("Error reading file " + filePath + ": " + e.getMessage());
        }
    }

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
// ID:1230500 ; Name:Ahmad Khdair ; Section:2
    private static String[] parseCsvLine(String line) {
        return line.split(",", -1);
    }
}
