import util.BenchmarkRunner;
import model.City;
import strategy.SearchStrategy;
import strategy.SearchResult;
import strategy.LinearSearchStrategy;
import strategy.BinarySearchStrategy;
import util.CsvLoader;
import util.ManualMergeSort;

import java.io.IOException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Scanner input = new Scanner(System.in)) {

            
            City[] cities = CsvLoader.loadCities("data/worldcities.csv");

            System.out.println("Dataset berhasil dimuat!");
            System.out.println("Jumlah kota: " + cities.length);

            
            City[] sortedCities = ManualMergeSort.copyAndSort(cities);

            System.out.println("Data Binary Search siap digunakan!");

            
            while (true) {

                System.out.println("\n===== PENCARIAN KOTA =====");
                System.out.println("1. Linear Search");
                System.out.println("2. Binary Search");
                System.out.println("3. Jalankan Benchmark");
                System.out.println("0. Keluar");
                System.out.print("Pilih algoritma: ");

                int choice;

                try {
                    choice = Integer.parseInt(input.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Input harus berupa angka!");
                    continue;
                }

                if (choice == 0) {
                    System.out.println("Program selesai.");
                    break;
                }
                
                if (choice == 3) {

                    System.out.println("\nMenjalankan Benchmark...");

                    BenchmarkRunner.runFullBenchmark(
                        cities,
                        new LinearSearchStrategy(),
                        new BinarySearchStrategy()
                    );

                    continue;
                }
          
                SearchStrategy strategy;

                if (choice == 1) {
                    strategy = new LinearSearchStrategy();

                } else if (choice == 2) {
                    strategy = new BinarySearchStrategy();

                } else {
                    System.out.println("Pilihan tidak tersedia!");
                    continue;
                }

          
                System.out.print("Masukkan nama kota: ");
                String target = input.nextLine().trim();

                if (target.isEmpty()) {
                    System.out.println("Nama kota tidak boleh kosong!");
                    continue;
                }

          
                City[] searchData;

                if (strategy.requiresSortedData()) {
                    searchData = sortedCities;
                } else {
                    searchData = cities;
                }

          
                SearchResult result =  strategy.search(searchData, target);

          
                System.out.println("\n===== HASIL PENCARIAN =====");
                System.out.println(result);

            }

        } catch (IOException e) {

            System.out.println(
                "Gagal membaca dataset: " + e.getMessage()
            );

        }
    }
}
