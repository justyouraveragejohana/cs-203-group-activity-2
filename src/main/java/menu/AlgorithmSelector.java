package menu;

import algorithms.search.binary_search;
import algorithms.search.sequential_search;
import algorithms.sort.bubble_sort;
import algorithms.sort.heap_sort;
import algorithms.sort.insertion_sort;
import algorithms.sort.merge_sort;
import algorithms.sort.quick_sort;
import algorithms.sort.selection_sort;
import algorithms.sort.bottom_up_merge_sort;
import algorithms.sort.quick_insertion_sort;
import algorithms.sort.binary_insertion_sort;

import java.util.Arrays;
import java.util.Scanner;

import data.excel.excel_data;

// Prompts for and runs a sorting or searching algorithm. 
final class AlgorithmSelector {
    private AlgorithmSelector() {
    }

    // Runs the selected algorithm using the supplied numbers as the source data.
    static void run(int[] originalNumbers, Scanner scanner) {
        System.out.println("Choose an algorithm:");
        System.out.println("1. Bubble sort");
        System.out.println("2. Heap sort");
        System.out.println("3. Insertion sort");
        System.out.println("4. Merge sort");
        System.out.println("5. Quick sort");
        System.out.println("6. Selection sort");
        System.out.println("7. Sequential search");
        System.out.println("8. Binary search");
        System.out.println("9. Bottom-up merge sort");
        System.out.println("10. Binary insertion sort");
        System.out.println("11. Hybrid quick sort (quick sort + insertion sort)");
        
        // keeps asking until the type a number from 1 to 11
        int choice = MenuInput.readNumber(scanner, "Enter a choice (1-11): ", 1, 11);

        if (choice == 5) {
            // quick sort asks which pivot the user wants to use first
            System.out.println("Choose the pivot:");
            System.out.println("1. First number");
            System.out.println("2. Last number");
            System.out.println("3. Middle number");
            System.out.println("4. Random number");
            System.out.println("5. Middle of three numbers (first, middle, last)");
            int pivotChoice = MenuInput.readNumber(scanner, "Enter a choice (1-5): ", 1, 5);
            runQuickSort(originalNumbers, pivotChoice);
        } else if (choice == 7 || choice == 8) {
            runSelectedSearch(originalNumbers, scanner, choice == 8);
        } else if (choice >= 9) {
            runExtraCreditSort(originalNumbers, scanner, choice);
        } else {
            runSort(originalNumbers, choice);
        }
    }

    // runs the extra credit sorts
    private static void runExtraCreditSort(int[] originalNumbers, Scanner scanner, int choice) {
        switch (choice) {
            case 9:
                SortReporter.reportSort("Bottom-up merge sort", originalNumbers, numbers -> {
                    bottom_up_merge_sort sorter = new bottom_up_merge_sort();
                    sorter.sort(numbers);
                    return sorter.durationInMillis;
                }, () -> bottom_up_merge_sort.basicOpCount);
                break;
            case 10:
                SortReporter.reportSort("Binary insertion sort", originalNumbers, numbers -> {
                    binary_insertion_sort sorter = new binary_insertion_sort();
                    sorter.sort(numbers);
                    return sorter.durationInMillis;
                }, () -> binary_insertion_sort.basicOpCount);
                break;
            case 11:
                // pieces this size or smaller get finished with insertion sort
                System.out.println("Pieces this size or smaller get sorted with insertion sort (16 is a good place to start).");
                int cutoff = MenuInput.readNumber(scanner, "Enter the cutoff size (1-1000): ", 1, 1000);
                SortReporter.reportSort("Hybrid quick sort cutoff " + cutoff, originalNumbers, numbers -> {
                    quick_insertion_sort sorter = new quick_insertion_sort(cutoff);
                    sorter.sort(numbers);
                    return sorter.durationInMillis;
                }, () -> quick_insertion_sort.basicOpCount);
                break;
            default:
                throw new IllegalArgumentException("Unknown sorting algorithm choice: " + choice);
        }
    }

    // Reads the target and runs the selected search algorithm.
    private static void runSelectedSearch(
            int[] originalNumbers, Scanner scanner, boolean useBinarySearch) {
        // keeps asking until they enter a whole number
        int target = MenuInput.readAnyNumber(scanner, "Enter the number to search for: ");
        runSearch(originalNumbers, target, useBinarySearch);
    }

    // Dispatches the selected sorting algorithm. */
    // not private so the batch runner can use it too
    static void runSort(int[] originalNumbers, int choice) {
        switch (choice) {
            case 1:
                SortReporter.reportSort("Bubble sort", originalNumbers,
                        numbers -> new bubble_sort(numbers).durationInMillis,
                        () -> bubble_sort.basicOpCount);
                break;
            case 2:
                SortReporter.reportSort("Heap sort", originalNumbers, numbers -> {
                    heap_sort sorter = new heap_sort();
                    sorter.sort(numbers);
                    return sorter.durationInMillis;
                }, () -> heap_sort.basicOpCount);
                break;
            case 3:
                SortReporter.reportSort("Insertion sort", originalNumbers, numbers -> {
                    insertion_sort sorter = new insertion_sort();
                    sorter.InsertionSort(numbers);
                    return sorter.durationInMillis;
                }, () -> insertion_sort.basicOpCount);
                break;
            case 4:
                SortReporter.reportSort("Merge sort", originalNumbers, numbers -> {
                    merge_sort sorter = new merge_sort();
                    sorter.MergeSort(numbers);
                    return sorter.durationInMillis;
                }, () -> merge_sort.basicOpCount);
                break;
            case 5:
                SortReporter.reportSort("Quick sort", originalNumbers, numbers -> {
                    quick_sort sorter = new quick_sort();
                    sorter.sort(numbers);
                    return sorter.durationInMillis;
                }, () -> quick_sort.basicOpCount);
                break;
            case 6:
                SortReporter.reportSort("Selection sort", originalNumbers, numbers -> {
                    selection_sort sorter = new selection_sort();
                    sorter.SelectionSort(numbers);
                    return sorter.durationInMillis;
                }, () -> selection_sort.basicOpCount);
                break;
            default:
                throw new IllegalArgumentException("Unknown sorting algorithm choice: " + choice);
        }
    }

    // runs quick sort with the pivot the user picked
    private static void runQuickSort(int[] originalNumbers, int pivotChoice) {
        String name = "Quick sort " + quick_sort.pivotName(pivotChoice) + " pivot";
        SortReporter.reportSort(name, originalNumbers, numbers -> {
            quick_sort sorter = new quick_sort(pivotChoice);
            sorter.sort(numbers);
            return sorter.durationInMillis;
        }, () -> quick_sort.basicOpCount);
    }

    // Copies the source data and reports the selected search result and timing.
    // not private so the batch runner can use it too
    static void runSearch(int[] originalNumbers, int target, boolean useBinarySearch) {
        int[] algorithmInput = Arrays.copyOf(originalNumbers, originalNumbers.length);
        int index;
        double durationInMillis;
        long basicOperations;
        String algorithmName;

        if (useBinarySearch) {
            // binary search only works on sorted array, so sort copy first
            // sort isn't counted or timed, only the search is
            Arrays.sort(algorithmInput);
            binary_search searcher = new binary_search();
            index = searcher.binarySearch(algorithmInput, target);
            durationInMillis = searcher.durationInMillis;
            basicOperations = binary_search.basicOpCount;
            algorithmName = "Binary search";
            System.out.println("Binary search sorts its copy before searching.");
        } else {
            sequential_search searcher = new sequential_search();
            index = searcher.search(algorithmInput, target);
            durationInMillis = searcher.durationInMillis;
            basicOperations = sequential_search.basicOpCount;
            algorithmName = "Sequential search";
        }

        SearchReporter.reportSearch(
                algorithmName, target, index, durationInMillis, basicOperations);
        
        // checking if the number was found so we knoe what to put in the position column
        String position;
        if (index >= 0) {
            position = String.valueOf(index);
        } else {
            position = "Not Found";
        }

        // save this run to excel
        // sorted file is N/A since searches dont make a sroted output file
        excel_data.saveRun(originalNumbers.length, NumberFileInput.inputOrder, NumberFileInput.hasRepeats, "Search", algorithmName, 
        NumberFileInput.filePath, String.valueOf(target), position, basicOperations, durationInMillis, "N/A");
    }
}