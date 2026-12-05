
package menu;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;

import data.generator.RandomNumberFileGenerator;
import data.reader.NumberFileReader;

// runs a whole list of runs by itself so we can leave it going overnight
// it makes the input files, runs every algorithm on each one, and saves every run to excel
// this is only for collecting data, the normal menu is still AlgorithmRunner
public class BatchRunner {

    // ---------- change these to pick what gets run ----------

    // sizes to run, smallest first so if it gets stopped we still have the small ones done
    // starts at 100,000 since smaller sizes aren't really a test
    private static final int[] SIZES = {
        100,000, 200,000, 300,000, 400,000, 500,000, 600,000, 700,000, 800,000, 900,000,
        1,000,000, 2,000,000, 3,000,000, 4,000,000, 5,000,000, 6,000,000, 7,000,000, 8,000,000, 9,000,000,
        10,000,000, 20,000,000, 30,000,000, 40,000,000, 50,000,000, 60,000,000, 70,000,000, 80,000,000, 90,000,000,
        100,000,000, 150,000,000, 200,000,000, 250,000,000, 300,000,000, 350,000,000
    };

    // which input orders to make files for (RANDOM, ASCEND, DESCEND)
    private static final int[] ORDERS = {
        RandomNumberFileGenerator.RANDOM, RandomNumberFileGenerator.ASCEND, RandomNumberFileGenerator.DESCEND
    };

    // false means no repeats (each number from 0 to size-1 shows up once)
    private static final boolean REPEATS = false;

    // which sorts to run, same numbers as the menu
    // 1 bubble, 2 heap, 3 insertion, 4 merge, 5 quick, 6 selection
    private static final int[] SORTS = { 2, 4, 5,};

    // bubble, insertion, and selection sort get skipped above this size because they take too long
    // (at 1,000,000 they already take up to about 14 minutes, and every 10x bigger is about 100x slower)
    private static final int SLOW_SORT_MAX_SIZE = 1_000_000;

    // true also runs the searches on each file:
    // sequential search for the first number (best case), sequential and binary search for -1 (not found, worst case)
    private static final boolean RUN_SEARCHES = true;

    // false skips saving the sorted output files, at 100 million each one is almost 1 GB
    private static final boolean SAVE_SORTED_FILES = false;

    // false deletes each input file after its runs are done, to save disk space
    // (the excel link to it won't open anymore, but the results are still saved)
    private static final boolean KEEP_INPUT_FILES = true;

    // --------------------------------------------------------

    private static final String[] SORT_NAMES = {
        "", "Bubble sort", "Heap sort", "Insertion sort", "Merge sort", "Quick sort", "Selection sort"
    };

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

        // counting how many runs there will be so we can show progress
        int totalRuns = 0;
        for (int size : SIZES) {
            int runsPerFile = (RUN_SEARCHES ? 3 : 0);
            for (int sort : SORTS) {
                if (!skipSort(sort, size)) {
                    runsPerFile++;
                }
            }
            totalRuns += runsPerFile * ORDERS.length;
        }
        int runNumber = 0;
        long batchStart = System.nanoTime();

        System.out.println("===== Batch started, " + totalRuns + " runs =====");
        System.out.println("Java can use about " + (Runtime.getRuntime().maxMemory() / 12)
                + " numbers on this computer.");

        int[] numbers = null;

        // go through every size, then every order for that size
        for (int size : SIZES) {
            // checking if this computer has enough memory for this size (about 3 copies of 4 bytes each)
            if ((long) size * 4 * 3 > Runtime.getRuntime().maxMemory()) {
                System.out.println();
                System.out.println("SKIPPING size " + size + ": not enough memory on this computer.");
                continue;
            }

            for (int order : ORDERS) {
                String fileName = orderName(order) + "-" + size;

                // letting go of the last file's numbers first so we don't hold two big arrays at once
                numbers = null;

                // make the input file and read it back in, the same way the menu does
                System.out.println();
                System.out.println("Making " + fileName + ".txt ...");
                Path inputFile = RandomNumberFileGenerator.generateFile(size, fileName, order, REPEATS);
                numbers = NumberFileReader.readNumbers(inputFile);
                NumberFileInput.filePath = inputFile.toAbsolutePath().toString();
                NumberFileInput.describeNumbers(numbers);

                // run every sort on the same input file
                for (int sort : SORTS) {
                    // checking if this sort would take too long at this size
                    if (skipSort(sort, size)) {
                        continue;
                    }
                    runNumber++;
                    printStart(runNumber, totalRuns, SORT_NAMES[sort], fileName, batchStart);
                    try {
                        AlgorithmSelector.runSort(numbers, sort);
                    } catch (StackOverflowError e) {
                        // quick sort can call itself too many times on sorted input, so skip it and keep going
                        System.out.println("CRASHED: " + SORT_NAMES[sort] + " on " + fileName
                                + " ran out of stack space (called itself too many times). Skipping it.");
                    }
                }

                // checking if we should also run the searches
                if (RUN_SEARCHES && numbers.length > 0) {
                    runNumber++;
                    printStart(runNumber, totalRuns, "Sequential search (first number)", fileName, batchStart);
                    AlgorithmSelector.runSearch(numbers, numbers[0], false);

                    runNumber++;
                    printStart(runNumber, totalRuns, "Sequential search (-1, not found)", fileName, batchStart);
                    AlgorithmSelector.runSearch(numbers, -1, false);

                    runNumber++;
                    printStart(runNumber, totalRuns, "Binary search (-1, not found)", fileName, batchStart);
                    AlgorithmSelector.runSearch(numbers, -1, true);
                } else if (RUN_SEARCHES) {
                    runNumber += 3; // empty file, nothing to search
                }

                // checking if we should delete the input file now that we're done with it
                if (!KEEP_INPUT_FILES) {
                    Files.deleteIfExists(inputFile);
                    System.out.println("Deleted " + fileName + ".txt to save disk space.");
                }
            }
        }

        System.out.println();
        System.out.println("===== Batch finished in " + minutesSince(batchStart) + " minutes =====");
        file.close();
    }

    // checking if a sort is one of the slow ones (bubble, insertion, selection) and the size is too big for it
    private static boolean skipSort(int sort, int size) {
        boolean slowSort = (sort == 1 || sort == 3 || sort == 6);
        return slowSort && size > SLOW_SORT_MAX_SIZE;
    }

    // prints which run is starting and how long the batch has been going
    private static void printStart(int runNumber, int totalRuns, String what, String fileName, long batchStart) {
        System.out.println();
        System.out.println("[" + runNumber + "/" + totalRuns + "] " + what + " on " + fileName
                + " (batch running for " + minutesSince(batchStart) + " min)");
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
