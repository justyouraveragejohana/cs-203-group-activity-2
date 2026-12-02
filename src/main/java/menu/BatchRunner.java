package menu;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.file.Path;

import data.generator.RandomNumberFileGenerator;
import data.reader.NumberFileReader;

// runs a whole list of runs by itself so we can leave it going overnight
// it makes the input files, runs every algorithm on each one, and saves every run to excel
// this is only for collecting data, the normal menu is still AlgorithmRunner
public class BatchRunner {

    // ---------- change these to pick what gets run ----------

    // sizes to run, smallest first so if it gets stopped we still have the small ones done
    private static final int[] SIZES = {
        100_000, 200_000, 300_000, 400_000, 500_000, 600_000, 700_000, 800_000, 900_000, 1_000_000
    };

    // which input orders to make files for
    private static final int[] ORDERS = {
        RandomNumberFileGenerator.ASCEND, RandomNumberFileGenerator.DESCEND
    };

    // false means no repeats (each number from 0 to size-1 shows up once)
    private static final boolean REPEATS = false;

    // which sorts to run, same numbers as the menu
    // 1 bubble, 2 heap, 3 insertion, 4 merge, 5 quick, 6 selection
    private static final int[] SORTS = {1, 2, 3, 4, 5, 6};

    // true also runs the searches on each file:
    // sequential search for the first number (best case), sequential and binary search for -1 (not found, worst case)
    private static final boolean RUN_SEARCHES = true;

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

        // counting how many runs there will be so we can show progress
        int runsPerFile = SORTS.length + (RUN_SEARCHES ? 3 : 0);
        int totalRuns = SIZES.length * ORDERS.length * runsPerFile;
        int runNumber = 0;
        long batchStart = System.nanoTime();

        System.out.println("===== Batch started, " + totalRuns + " runs =====");

        // go through every size, then every order for that size
        for (int size : SIZES) {
            for (int order : ORDERS) {
                String fileName = orderName(order) + "-" + size;

                // make the input file and read it back in, the same way the menu does
                Path inputFile = RandomNumberFileGenerator.generateFile(size, fileName, order, REPEATS);
                int[] numbers = NumberFileReader.readNumbers(inputFile);
                NumberFileInput.filePath = inputFile.toAbsolutePath().toString();
                NumberFileInput.describeNumbers(numbers);

                // run every sort on the same input file
                for (int sort : SORTS) {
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
            }
        }

        System.out.println("===== Batch finished in " + minutesSince(batchStart) + " minutes =====");
        file.close();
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