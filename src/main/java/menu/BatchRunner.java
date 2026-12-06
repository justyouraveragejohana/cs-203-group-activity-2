package menu;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.ThreadLocalRandom;

import algorithms.search.binary_search;
import algorithms.search.sequential_search;
import algorithms.sort.binary_insertion_sort;
import algorithms.sort.bottom_up_merge_sort;
import algorithms.sort.bubble_sort;
import algorithms.sort.heap_sort;
import algorithms.sort.insertion_sort;
import algorithms.sort.merge_sort;
import algorithms.sort.quick_insertion_sort;
import algorithms.sort.quick_sort;
import algorithms.sort.selection_sort;
import data.generator.RandomNumberFileGenerator;
import data.reader.NumberFileReader;

// runs a whole list of runs by itself so we can leave it going overnight
// it makes the input files, runs every algorithm on each one, and saves every run to excel
// this is only for collecting data, the normal menu is still AlgorithmRunner
public class BatchRunner {

    // the algorithm numbers used in ALGORITHMS below
    private static final int BUBBLE = 1;
    private static final int HEAP = 2;
    private static final int INSERTION = 3;
    private static final int MERGE = 4;
    private static final int SELECTION = 5;
    private static final int QUICK_FIRST = 6;
    private static final int QUICK_LAST = 7;
    private static final int QUICK_MIDDLE = 8;
    private static final int QUICK_RANDOM = 9;
    private static final int QUICK_MIDDLE_OF_THREE = 10;
    private static final int BOTTOM_UP_MERGE = 11;
    private static final int BINARY_INSERTION = 12;
    private static final int HYBRID_QUICK = 13;

    // ---------- change these to pick what gets run ----------

    // sizes to run, smallest first so if it gets stopped we still have the small ones done
    // starts at 100,000 since smaller sizes aren't really a test
    private static final int[] SIZES = {
        100_000, 200_000, 300_000, 400_000, 500_000, 600_000, 700_000, 800_000, 900_000, 1_000_000,
        10_000_000, 20_000_000, 30_000_000, 40_000_000, 50_000_000,
        60_000_000, 70_000_000, 80_000_000, 90_000_000, 100_000_000
    };

    // which input orders to make files for (random is the average case, ascending and descending are the best/worst cases)
    private static final int[] ORDERS = {
        RandomNumberFileGenerator.RANDOM, RandomNumberFileGenerator.ASCEND, RandomNumberFileGenerator.DESCEND
    };

    // runs every order with repeats (numbers from 0 to 1,000) and without repeats (each number from 0 to size-1 once)
    private static final boolean[] REPEATS = { false, true };

    // which algorithms to run
    private static final int[] ALGORITHMS = {
        BUBBLE, HEAP, INSERTION, MERGE, SELECTION,
        QUICK_FIRST, QUICK_LAST, QUICK_MIDDLE, QUICK_RANDOM, QUICK_MIDDLE_OF_THREE,
        BOTTOM_UP_MERGE, BINARY_INSERTION, HYBRID_QUICK
    };

    // cutoff size for hybrid quick sort (pieces this size or smaller get sorted with insertion sort)
    private static final int HYBRID_CUTOFF = 16;

    // bubble, insertion, selection, and binary insertion sort get skipped above this size
    // because they grow like n^2 (at 1,000,000 bubble sort already takes about 14 minutes,
    // and every 10x bigger is about 100x slower, so 10 million would take about a day)
    private static final int SLOW_SORT_MAX_SIZE = 1_000_000;

    // quick sort with the first or last number as the pivot on ascending or descending input is its worst case (n^2)
    // so it gets skipped above this size for the same reason
    private static final int QUICK_WORST_CASE_MAX_SIZE = 1_000_000;

    // with repeats there are only 1,001 different numbers, so at big sizes each number shows up thousands of times
    // all the equal numbers end up on the same side of the pivot, so every quick sort (and hybrid) grows like n^2
    // (about n^2 / 2002 comparisons, 10 million takes about a minute but 100 million would take about 1.5 hours per run)
    // so quick sorts on input with repeats get skipped above this size
    private static final int QUICK_REPEATS_MAX_SIZE = 10_000_000;

    // to make the times more accurate, short runs get repeated and each try is saved as its own excel row
    // so they can be averaged (short times jump around more, long ones barely change)
    private static final int TRIES = 3;
    // runs that take longer than this only run once
    private static final long REPEAT_IF_UNDER_MS = 10_000;

    // true also runs the searches on each file:
    // sequential search for the first number (best case), the middle number (average case), and -1 (not found, worst case)
    // binary search for the middle number (best case, found on the first try) and -1 (not found, worst case)
    private static final boolean RUN_SEARCHES = true;

    // false skips saving the sorted output files, at 100 million each one is almost 1 GB
    private static final boolean SAVE_SORTED_FILES = false;

    // input files bigger than this get deleted after their runs to save disk space
    // (all the files above 1 million together would be around 20 GB)
    // the excel link to a deleted file won't open anymore, but the results are still saved
    private static final int KEEP_INPUT_FILES_UP_TO = 1_000_000;

    // --------------------------------------------------------

    public static void main(String[] args) throws IOException {
        // stops POI from printing this: Log4j could not find a logging provider
        System.setProperty("log4j2.loggerContextFactory",
                "org.apache.logging.log4j.simple.SimpleLoggerContextFactory");

        // everything printed also goes into batch-log.txt in downloads
        // so we have a backup of every result even if the terminal gets cleared
        Path logFile = Path.of(System.getProperty("user.home"), "Downloads", "batch-log.txt");
        PrintStream console = System.out;
        OutputStream file = new FileOutputStream(logFile.toFile(), true); // true adds to the end of the log
        System.setOut(new PrintStream(new BothOutputStream(console, file), true));
        System.setErr(new PrintStream(new BothOutputStream(System.err, file), true));

        SortReporter.saveSortedFiles = SAVE_SORTED_FILES;

        int totalFiles = SIZES.length * ORDERS.length * REPEATS.length;
        int fileNumber = 0;
        long batchStart = System.nanoTime();

        System.out.println("===== Batch started, " + totalFiles + " input files =====");
        System.out.println("Java can use about " + (Runtime.getRuntime().maxMemory() / 12)
                + " numbers on this computer.");

        warmUp();

        int[] numbers = null;

        // go through every size, then every order, then with and without repeats
        for (int size : SIZES) {
            // checking if this computer has enough memory for this size (about 3 copies of 4 bytes each)
            if ((long) size * 4 * 3 > Runtime.getRuntime().maxMemory()) {
                System.out.println();
                System.out.println("SKIPPING size " + size + ": not enough memory on this computer.");
                fileNumber += ORDERS.length * REPEATS.length;
                continue;
            }

            for (int order : ORDERS) {
                for (boolean repeats : REPEATS) {
                    fileNumber++;
                    String fileName = orderName(order) + "-" + (repeats ? "repeats" : "no-repeats") + "-" + size;

                    // letting go of the last file's numbers first so we don't hold two big arrays at once
                    numbers = null;

                    // make the input file and read it back in, the same way the menu does
                    System.out.println();
                    System.out.println("===== File " + fileNumber + "/" + totalFiles + ": making " + fileName
                            + ".txt (batch running for " + minutesSince(batchStart) + " min) =====");
                    Path inputFile = RandomNumberFileGenerator.generateFile(size, fileName, order, repeats);
                    numbers = NumberFileReader.readNumbers(inputFile);
                    NumberFileInput.filePath = inputFile.toAbsolutePath().toString();
                    NumberFileInput.describeNumbers(numbers);

                    // run every algorithm on the same input file
                    for (int algorithm : ALGORITHMS) {
                        // checking if this algorithm would take too long on this file
                        if (skipAlgorithm(algorithm, size, order, repeats)) {
                            System.out.println("Skipping " + algorithmName(algorithm) + " on " + fileName
                                    + " (it would take too long at this size)");
                            continue;
                        }
                        runWithTries(algorithm, numbers, fileName);
                    }

                    // checking if we should also run the searches
                    if (RUN_SEARCHES && numbers.length > 0) {
                        runSearches(numbers, fileName);
                    }

                    // checking if this input file is big enough that we should delete it to save disk space
                    if (size > KEEP_INPUT_FILES_UP_TO) {
                        Files.deleteIfExists(inputFile);
                        System.out.println("Deleted " + fileName + ".txt to save disk space.");
                    }
                }
            }
        }

        System.out.println();
        System.out.println("===== Batch finished in " + minutesSince(batchStart) + " minutes =====");
        file.close();
    }

    // runs one algorithm, then runs it again (up to TRIES times total) if it was quick
    private static void runWithTries(int algorithm, int[] numbers, String fileName) {
        for (int tryNumber = 1; tryNumber <= TRIES; tryNumber++) {
            System.out.println();
            System.out.println(algorithmName(algorithm) + " on " + fileName + " (try " + tryNumber + ")");

            // cleaning up leftover memory first so it doesn't happen in the middle of the timed part
            System.gc();

            long start = System.nanoTime();
            try {
                runAlgorithm(algorithm, numbers);
            } catch (StackOverflowError e) {
                // just in case something calls itself too many times, skip it and keep going
                System.out.println("CRASHED: " + algorithmName(algorithm) + " on " + fileName
                        + " ran out of stack space (called itself too many times). Skipping it.");
                return;
            }
            long tookMs = (System.nanoTime() - start) / 1_000_000;

            // checking if this run was long enough that running it again won't change much
            if (tookMs >= REPEAT_IF_UNDER_MS) {
                return;
            }
        }
    }

    // runs one algorithm on a copy of the numbers and saves it to excel, the same way the menu does
    // the names match the menu so the excel rows line up
    private static void runAlgorithm(int algorithm, int[] numbers) {
        if (algorithm == BUBBLE) {
            AlgorithmSelector.runSort(numbers, 1);
        } else if (algorithm == HEAP) {
            AlgorithmSelector.runSort(numbers, 2);
        } else if (algorithm == INSERTION) {
            AlgorithmSelector.runSort(numbers, 3);
        } else if (algorithm == MERGE) {
            AlgorithmSelector.runSort(numbers, 4);
        } else if (algorithm == SELECTION) {
            AlgorithmSelector.runSort(numbers, 6);
        } else if (algorithm == BOTTOM_UP_MERGE) {
            SortReporter.reportSort(algorithmName(algorithm), numbers, copy -> {
                bottom_up_merge_sort sorter = new bottom_up_merge_sort();
                sorter.sort(copy);
                return sorter.durationInMillis;
            }, () -> bottom_up_merge_sort.basicOpCount);
        } else if (algorithm == BINARY_INSERTION) {
            SortReporter.reportSort(algorithmName(algorithm), numbers, copy -> {
                binary_insertion_sort sorter = new binary_insertion_sort();
                sorter.sort(copy);
                return sorter.durationInMillis;
            }, () -> binary_insertion_sort.basicOpCount);
        } else if (algorithm == HYBRID_QUICK) {
            SortReporter.reportSort(algorithmName(algorithm), numbers, copy -> {
                quick_insertion_sort sorter = new quick_insertion_sort(HYBRID_CUTOFF);
                sorter.sort(copy);
                return sorter.durationInMillis;
            }, () -> quick_insertion_sort.basicOpCount);
        } else {
            // the rest are quick sort with a different pivot
            int pivot = pivotChoice(algorithm);
            SortReporter.reportSort(algorithmName(algorithm), numbers, copy -> {
                quick_sort sorter = new quick_sort(pivot);
                sorter.sort(copy);
                return sorter.durationInMillis;
            }, () -> quick_sort.basicOpCount);
        }
    }

    // runs the best, average, and worst case searches on one file
    private static void runSearches(int[] numbers, String fileName) {
        // the number in the middle spot of the input file (average case for sequential search)
        int middleNumber = numbers[numbers.length / 2];

        // the number binary search checks first, so it's found right away (best case for binary search)
        // binary search sorts its copy first, so this finds the middle number of the sorted numbers
        int[] sortedCopy = Arrays.copyOf(numbers, numbers.length);
        Arrays.sort(sortedCopy);
        int binaryBestNumber = sortedCopy[(sortedCopy.length - 1) / 2];
        sortedCopy = null; // letting go of the copy so we don't use extra memory

        for (int tryNumber = 1; tryNumber <= TRIES; tryNumber++) {
            System.out.println();
            System.out.println("Searches on " + fileName + " (try " + tryNumber + ")");
            AlgorithmSelector.runSearch(numbers, numbers[0], false);       // sequential best case
            AlgorithmSelector.runSearch(numbers, middleNumber, false);     // sequential average case
            AlgorithmSelector.runSearch(numbers, -1, false);               // sequential worst case
            AlgorithmSelector.runSearch(numbers, binaryBestNumber, true);  // binary best case
            AlgorithmSelector.runSearch(numbers, -1, true);                // binary worst case
        }
    }

    // checking if an algorithm would take too long on this file
    private static boolean skipAlgorithm(int algorithm, int size, int order, boolean repeats) {
        // bubble, insertion, selection, and binary insertion sort grow like n^2
        boolean slowSort = (algorithm == BUBBLE || algorithm == INSERTION
                || algorithm == SELECTION || algorithm == BINARY_INSERTION);
        if (slowSort && size > SLOW_SORT_MAX_SIZE) {
            return true;
        }

        // first or last pivot on sorted input is quick sort's worst case
        boolean firstOrLastPivot = (algorithm == QUICK_FIRST || algorithm == QUICK_LAST);
        boolean sortedInput = (order != RandomNumberFileGenerator.RANDOM);
        if (firstOrLastPivot && sortedInput && size > QUICK_WORST_CASE_MAX_SIZE) {
            return true;
        }

        // every quick sort gets slow with lots of repeated numbers
        boolean anyQuickSort = (algorithm >= QUICK_FIRST && algorithm <= QUICK_MIDDLE_OF_THREE)
                || algorithm == HYBRID_QUICK;
        if (anyQuickSort && repeats && size > QUICK_REPEATS_MAX_SIZE) {
            return true;
        }
        return false;
    }

    // runs every algorithm a few times on small inputs before the real runs, without saving anything
    // java speeds code up after it runs it a few times, so this keeps the first real runs from looking slower
    private static void warmUp() {
        System.out.println("Warming up (not saved)...");
        for (int round = 0; round < 3; round++) {
            int[] small = new int[20_000];
            for (int i = 0; i < small.length; i++) {
                small[i] = ThreadLocalRandom.current().nextInt(1001);
            }
            new bubble_sort(small.clone());
            new heap_sort().sort(small.clone());
            new insertion_sort().InsertionSort(small.clone());
            new merge_sort().MergeSort(small.clone());
            new selection_sort().SelectionSort(small.clone());
            for (int pivot = 1; pivot <= 5; pivot++) {
                new quick_sort(pivot).sort(small.clone());
            }
            new bottom_up_merge_sort().sort(small.clone());
            new binary_insertion_sort().sort(small.clone());
            new quick_insertion_sort(HYBRID_CUTOFF).sort(small.clone());
            new sequential_search().search(small, -1);
            int[] sorted = small.clone();
            Arrays.sort(sorted);
            new binary_search().binarySearch(sorted, -1);
        }
        System.out.println("Done warming up.");
    }

    // which pivot each quick sort uses
    private static int pivotChoice(int algorithm) {
        if (algorithm == QUICK_FIRST) {
            return quick_sort.FIRST;
        } else if (algorithm == QUICK_LAST) {
            return quick_sort.LAST;
        } else if (algorithm == QUICK_MIDDLE) {
            return quick_sort.MIDDLE;
        } else if (algorithm == QUICK_RANDOM) {
            return quick_sort.RANDOM;
        }
        return quick_sort.MIDDLE_OF_THREE;
    }

    // the name of each algorithm, the same as the menu uses
    private static String algorithmName(int algorithm) {
        if (algorithm == BUBBLE) {
            return "Bubble sort";
        } else if (algorithm == HEAP) {
            return "Heap sort";
        } else if (algorithm == INSERTION) {
            return "Insertion sort";
        } else if (algorithm == MERGE) {
            return "Merge sort";
        } else if (algorithm == SELECTION) {
            return "Selection sort";
        } else if (algorithm == BOTTOM_UP_MERGE) {
            return "Bottom-up merge sort";
        } else if (algorithm == BINARY_INSERTION) {
            return "Binary insertion sort";
        } else if (algorithm == HYBRID_QUICK) {
            return "Hybrid quick sort cutoff " + HYBRID_CUTOFF;
        }
        return "Quick sort " + quick_sort.pivotName(pivotChoice(algorithm)) + " pivot";
    }

    // turns the order number into a word for the file name
    private static String orderName(int order) {
        if (order == RandomNumberFileGenerator.ASCEND) {
            return "asc";
        } else if (order == RandomNumberFileGenerator.DESCEND) {
            return "desc";
        }
        return "random";
    }

    // how many minutes since the batch started, rounded to one decimal
    private static double minutesSince(long start) {
        return Math.round((System.nanoTime() - start) / 6_000_000_000.0) / 10.0;
    }

    // sends everything to two places at once: the terminal and the log file
    private static class BothOutputStream extends OutputStream {
        private final OutputStream first;
        private final OutputStream second;

        BothOutputStream(OutputStream first, OutputStream second) {
            this.first = first;
            this.second = second;
        }

        @Override
        public void write(int b) throws IOException {
            first.write(b);
            second.write(b);
        }

        @Override
        public void write(byte[] bytes, int offset, int length) throws IOException {
            first.write(bytes, offset, length);
            second.write(bytes, offset, length);
        }

        @Override
        public void flush() throws IOException {
            first.flush();
            second.flush();
        }
    }
}