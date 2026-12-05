package algorithms.sort;

import java.util.concurrent.ThreadLocalRandom;

public class quick_insertion_sort {
    
    public static long basicOpCount = 0;
    public double durationInMillis = 0;

    private final int cutoff; // pieces this size or smaller get sorted with insertion sort

    public quick_insertion_sort(int cutoff) {
        this.cutoff = cutoff;
    }

    public void sort(int[] arr) {
        long startTime = System.nanoTime();
        basicOpCount = 0;
        if (arr.length > 1) {
            quickSort(arr, 0, arr.length - 1);
        }
        long endTime = System.nanoTime();
        this.durationInMillis = (endTime - startTime) / 1_000_000.0;
    }

    private void quickSort(int[] arr, int low, int high) {
        // keep using quick sort when the piece is still bigger than the cutoff
        while (high - low + 1 > cutoff) {
            int pivotIndex = partition(arr, low, high);

            // it calls itself on the smaller side and it's looping on the bigger side to keep it small
            if (pivotIndex - low < high - pivotIndex) {
                quickSort(arr, low, pivotIndex - 1);
                low = pivotIndex + 1;
            } else {
                quickSort(arr, pivotIndex + 1, high);
                high = pivotIndex - 1;
            }
        }

        // the piece is small now so insertion sort finishes the rest
        insertionSort(arr, low, high);
    }

    private static int partition(int[] arr, int low, int high) {
        int pivotIndex = ThreadLocalRandom.current().nextInt(low, high + 1);
        int temp = arr[pivotIndex];
        arr[pivotIndex] = arr[high];
        arr[high] = temp;

        int pivot = arr[high];
        int i = low - 1;
        for (int j = low; j < high; j++) {
            basicOpCount++;
            if (arr[j] <= pivot) {
                i++;
                temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }
        temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;
        return i + 1;
    }

    private static void insertionSort(int[] arr, int low, int high) {
        for (int i = low + 1; i <= high; i++) {
            int val = arr[i];
            int j = i - 1;
            // move bigger numbers one spot to the right to make room
            while (j >= low) {
                basicOpCount++;
                if (arr[j] <= val) {
                    break;
                }
                arr[j + 1] = arr[j];
                j--;
            }
            arr[j + 1] = val;
        }
    }
}
