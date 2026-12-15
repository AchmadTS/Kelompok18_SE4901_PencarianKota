package util;

import model.City;

public class ManualMergeSort {
    public static City[] copyAndSort(City[] source) {
        if (source == null) {
            return new City[0];
        }
        City[] copy = source.clone();
        sort(copy);
        return copy;
    }

    public static void sort(City[] cities) {
        if (cities == null || cities.length <= 1) {
            return;
        }
        mergeSort(cities, 0, cities.length - 1);
    }

    private static void mergeSort(City[] cities, int left, int right) {
        if (left >= right) {
            return;
        }

        int mid = (left + right) / 2;
        mergeSort(cities, left, mid);
        mergeSort(cities, mid + 1, right);
        merge(cities, left, mid, right);
    }

    private static void merge(City[] cities, int left, int mid, int right) {
        int leftSize = mid - left + 1;
        int rightSize = right - mid;
        City[] leftArr = new City[leftSize];
        City[] rightArr = new City[rightSize];

        for (int i = 0; i < leftSize; i++) {
            leftArr[i] = cities[left + i];
        }

        for (int j = 0; j < rightSize; j++) {
            rightArr[j] = cities[mid + 1 + j];
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {
            String nameLeft = leftArr[i].getCity();
            String nameRight = rightArr[j].getCity();

            if (nameLeft.compareToIgnoreCase(nameRight) <= 0) {
                cities[k] = leftArr[i];
                i++;
            } else {
                cities[k] = rightArr[j];
                j++;
            }
            k++;
        }

        while (i < leftSize) {
            cities[k] = leftArr[i];
            i++;
            k++;
        }
        while (j < rightSize) {
            cities[k] = rightArr[j];
            j++;
            k++;
        }
    }
}
