package util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Locale;
import java.util.Random;
import model.City;
import strategy.SearchResult;
import strategy.SearchStrategy;

public class BenchmarkRunner {
    private static final int[] SIZES = { 100, 200, 400, 600, 800, 1000 };
    private static final int TRIALS = 1000;
    private static final int AVG_ROUNDS = 20;
    private static final int SORT_TRIALS = 20;
    private static final String OUTPUT_CSV = "results/benchmark_results.csv";

    public static void runFullBenchmark(City[] dataset, SearchStrategy linear, SearchStrategy binary) {
        if (dataset == null || dataset.length == 0) {
            return;
        }

        warmUp(dataset, linear, binary);

        StringBuilder csv = new StringBuilder();
        csv.append("n,scenario,linear_comparisons,linear_time_ns,binary_comparisons,binary_time_ns,sort_time_ns\n");
        System.out.printf("%-5s | %-7s | %9s | %12s | %9s | %12s | %12s%n", "n", "Kasus", "Lin Step", "Lin Time(ns)", "Bin Step", "Bin Time(ns)", "Sort(ns)");

        for (int n : SIZES) {
            City[] unsorted = takeSample(dataset, n);
            City[] sorted = ManualMergeSort.copyAndSort(unsorted);
            long sortNs = measureSort(unsorted);

            String linearBestTarget = unsorted[0].getCity();
            int midIndex = (n - 1) / 2;
            String binaryBestTarget = sorted[midIndex].getCity();

            double[] linBest = measureTarget(linear, unsorted, linearBestTarget);
            double[] binBest = measureTarget(binary, sorted, binaryBestTarget);
            printAndSaveRow(csv, n, "Best", linBest, binBest, sortNs);

            double[] linAvg = measureAverage(linear, unsorted);
            double[] binAvg = measureAverage(binary, sorted);
            printAndSaveRow(csv, n, "Average", linAvg, binAvg, sortNs);

            double[] linWorst = measureTarget(linear, unsorted, "ZZZ_TIDAK_ADA");
            double[] binWorst = measureTarget(binary, sorted, "ZZZ_TIDAK_ADA");
            printAndSaveRow(csv, n, "Worst", linWorst, binWorst, sortNs);
        }

        saveCsv(OUTPUT_CSV, csv.toString());
    }

    private static void warmUp(City[] dataset, SearchStrategy linear, SearchStrategy binary) {
        City[] warm = takeSample(dataset, 200);
        City[] warmSorted = ManualMergeSort.copyAndSort(warm);

        for (int i = 0; i < 5000; i++) {
            linear.search(warm, "ZZZ_TIDAK_ADA");
            binary.search(warmSorted, "ZZZ_TIDAK_ADA");
        }
        for (int i = 0; i < 200; i++) {
            ManualMergeSort.copyAndSort(warm);
        }
        for (int i = 0; i < 3; i++) {
            measureAverage(linear, warm);
            measureAverage(binary, warmSorted);
        }
    }

    private static City[] takeSample(City[] dataset, int n) {
        Random rand = new Random(42 + n);
        City[] sample = new City[n];

        for (int i = 0; i < n; i++) {
            int randomIndex = rand.nextInt(dataset.length);
            sample[i] = dataset[randomIndex];
        }
        return sample;
    }

    private static long measureSort(City[] unsorted) {
        long totalTime = 0;
        for (int i = 0; i < SORT_TRIALS; i++) {
            long start = System.nanoTime();
            ManualMergeSort.copyAndSort(unsorted);
            totalTime += System.nanoTime() - start;
        }
        return totalTime / SORT_TRIALS;
    }

    private static double[] measureTarget(SearchStrategy strategy, City[] data, String target) {
        long totalSteps = 0;
        long totalTime = 0;

        for (int i = 0; i < TRIALS; i++) {
            SearchResult res = strategy.search(data, target);
            totalSteps += res.getComparisons();
            totalTime += res.getExecutionTimeNanos();
        }

        double avgSteps = (double) totalSteps / TRIALS;
        double avgTime = (double) totalTime / TRIALS;
        return new double[] { avgSteps, avgTime };
    }

    private static double[] measureAverage(SearchStrategy strategy, City[] data) {
        long totalSteps = 0;
        long totalTime = 0;

        for (int r = 0; r < AVG_ROUNDS; r++) {
            for (int i = 0; i < data.length; i++) {
                String target = data[i].getCity();
                SearchResult res = strategy.search(data, target);
                totalSteps += res.getComparisons();
                totalTime += res.getExecutionTimeNanos();
            }
        }

        long totalRuns = (long) data.length * AVG_ROUNDS;
        double avgSteps = (double) totalSteps / totalRuns;
        double avgTime = (double) totalTime / totalRuns;
        return new double[] { avgSteps, avgTime };
    }

    private static void printAndSaveRow(StringBuilder csv, int n, String kasus, double[] lin, double[] bin, long sortNs) {
        System.out.printf(Locale.US, "%-5d | %-7s | %9.1f | %12.1f | %9.1f | %12.1f | %12d%n", n, kasus, lin[0], lin[1], bin[0], bin[1], sortNs);

        String row = String.format(Locale.US, "%d,%s,%.1f,%.1f,%.1f,%.1f,%d%n", n, kasus, lin[0], lin[1], bin[0], bin[1], sortNs);
        csv.append(row);
    }

    private static void saveCsv(String path, String content) {
        File file = new File(path);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
            System.out.println("CSV berhasil disimpan ke: " + path);
        } catch (IOException e) {
            System.out.println("Gagal menyimpan CSV: " + e.getMessage());
        }
    }
}