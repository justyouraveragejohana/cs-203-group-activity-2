package algorithms.sort;

import java.util.concurrent.ThreadLocalRandom;

public class quick_sort {
    public static long basicOpCount = 0;
    public double durationInMillis = 0;  

    // pivot choices the user can pick
    public static final int FIRST = 1;
    public static final int LAST = 2;
    public static final int MIDDLE = 3;
    public static final int RANDOM = 4;
    public static final int MIDDLE_OF_THREE = 5;

    // which pivot the sort uses
    private final int pivotChoice;

    // no pivot picked so it uses a random pivot
    public quick_sort() {
        this.pivotChoice = RANDOM;
    }

    // uses the pivot the user picked
    public quick_sort(int pivotChoice) {
        this.pivotChoice = pivotChoice;
    }



        /**
     * Places the pivot element at its correct position and moves all smaller
     * elements to its left and larger elements to its right (Lomuto partition).
     * A random pivot avoids consistently poor splits for ordered input.
     *
     * @param arr  The array being partitioned
     * @param low  The starting index
     * @param high The ending index
     * @return The final index of the pivot element
     */
    private int partition(int[] arr, int low, int high) {
        int pivotIndex = choosePivot(arr, low, high);
        int pivotValue = arr[pivotIndex];
        arr[pivotIndex] = arr[high];
        arr[high] = pivotValue;

        int pivot = arr[high];
        int i = low - 1;       // Index of the smaller element boundary

        // Compare each element in the subarray against the pivot
        for (int j = low; j < high; j++) {
           basicOpCount++; // Increment counter for the key comparison below
            if (arr[j] <= pivot) {
                i++;

                // Swap arr[i] and arr[j]
                int temp = arr[i];
                arr[i] = arr[j];
                arr[j] = temp;
            }
        }

        // Place the pivot element in its correct sorted position
        int temp = arr[i + 1];
        arr[i + 1] = arr[high];
        arr[high] = temp;

        return i + 1; // Return the pivot index
    }




      
    /**
     * Sorts an array of integers in ascending order using Quick Sort.
     *
     * @param arr The array to be sorted
     */
    public void sort(int[] arr) {
      long startTime = System.nanoTime();
        basicOpCount = 0; // Reset the counter before starting a new sort
        if (arr != null && arr.length > 1) {
            quickSort(arr, 0, arr.length - 1);
        }
      long endTime = System.nanoTime();
      this.durationInMillis = (endTime - startTime) / 1_000_000.0;
    }

    /**
     * Recursively partitions the array and sorts the subarrays.
     *
     * @param arr  The array being sorted
     * @param low  The starting index of the current subarray
     * @param high The ending index of the current subarray
     */
    private void quickSort(int[] arr, int low, int high) {
        while (low < high) {
            // Partition the array and get the pivot's final sorted index
            int pivotIndex = partition(arr, low, high);

            // Recurse on the smaller side and iterate over the larger side
            // to keep the call stack bounded even with an unbalanced pivot.
            if (pivotIndex - low < high - pivotIndex) {
                quickSort(arr, low, pivotIndex - 1);
                low = pivotIndex + 1;
            } else {
                quickSort(arr, pivotIndex + 1, high);
                high = pivotIndex - 1;
            }
        }
       
    }

  
    private int choosePivot(int[] arr, int low, int high) {
        int middle = low + (high - low) / 2;
        if (pivotChoice == FIRST) {
            return low;
        } else if (pivotChoice == LAST) {
            return high;
        } else if (pivotChoice == MIDDLE) {
            return middle;
        } else if (pivotChoice == RANDOM) {
            return ThreadLocalRandom.current().nextInt(low, high + 1);
        }

        // middle of three is just the middle value of the first, middle, and last numbers
        int a = arr[low];
        int b = arr[middle];
        int c = arr[high];
        basicOpCount++; // comparing a and b
        if (a < b) {
            basicOpCount++; // comparing b and c
            if (b < c) {
                return middle; // a < b < c, so b is in the middle
            }
            basicOpCount++; // comparing a and c
            if (a < c) {
                return high; // a < c <= b, so c is in the middle
            }
            return low; // c <= a < b, so a is in the middle
        } else {
            basicOpCount++; // comparing a and c
            if (a < c) {
                return low; // b <= a < c, so a is in the middle
            }
            basicOpCount++; // comparing b and c
            if (b < c) {
                return high; // b < c <= a, so c is in the middle
            }
            return middle; // c <= b <= a, so b is in the middle
        }
    }

    public static String pivotName(int choice) {
        if (choice == FIRST) {
            return "first";
        } else if (choice == LAST) {
            return "last";
        } else if (choice == MIDDLE) {
            return "middle";
        } else if (choice == RANDOM) {
            return "random";
        }
        return "middle-of-three";
    }
}
