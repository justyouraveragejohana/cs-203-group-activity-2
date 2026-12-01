package data.generator;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Scanner;
import java.util.concurrent.ThreadLocalRandom;
import java.util.Arrays;

/** Creates user-named text files containing random integer data. */
public class RandomNumberFileGenerator {
    private static final int MAX_SIZE = 1_000_000;
    // nextInt uses an exclusive upper bound, so this generates values from 0 through 10.
    private static final int MAX_RANDOM_NUMBER = 1000;

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.print("Enter the number of random integers to generate (0-1,000,000): ");
            if (!scanner.hasNextInt()) {
                System.err.println("Please enter a whole number.");
                return;
            }

            int size = scanner.nextInt();
            scanner.nextLine();
            System.out.print("Enter an output file name: ");
            String fileName = scanner.nextLine().trim();

            try {
                Path outputFile = generateFile(size, fileName);
                System.out.println("Saved " + size + " random integers to " + outputFile);
            } catch (IllegalArgumentException exception) {
                System.err.println(exception.getMessage());
            } catch (IOException exception) {
                System.err.println("Could not write the output file: " + exception.getMessage());
            }
        }
    }

    // 3 different ways the numbers can be orded in the input file

    //randomly sorted
    public static final int RANDOM = 1;
    // sorted in ascending or smallest to biggest order
    public static final int ASCEND = 2;
    // sorted in descending or biggest to smallest order
    public static final int DESCEND = 3;

    // make a file with the numbers in a random order with repeats allowed
    public static Path generateFile(int size, String fileName) throws IOException {
        return generateFile(size, fileName, RANDOM, true);
    }

    // make a file in the order the user picked
    // when repeats is true, the numbers can show up more than once, else they show up only once
    // saves it to downloads folder 
    
    /** Writes the requested count to a working-directory file, adding .txt when needed. */
    public static Path generateFile(int size, String fileName, int order, boolean repeats) throws IOException {
        if (size < 0 || size > MAX_SIZE) {
            throw new IllegalArgumentException("Size must be between 0 and " + MAX_SIZE + ".");
        }
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be empty.");
        }

        String outputName = fileName.trim();
        if (outputName.contains("/") || outputName.contains("\\")
                || outputName.equals(".") || outputName.equals("..")) {
            throw new IllegalArgumentException("Enter a file name, not a path.");
        }
        if (!outputName.toLowerCase(Locale.ROOT).endsWith(".txt")) {
            outputName += ".txt";
        }
        // saving the input file in the user's downloads folder
        Path outputFile = Path.of(System.getProperty("user.home"), "Downloads", outputName);

        //making the numbers first
        int[] numbers = new int[size];
        if (repeats) {
            // picking a random number for each spot so the numbers can show up more than once
            for (int i = 0; i < size; i++) {
                numbers[i] = ThreadLocalRandom.current().nextInt(MAX_RANDOM_NUMBER + 1);
            }
        } else {
            // putting the numbers in first so each one only shows up once
            for (int i = 0; i < size; i++) {
                numbers[i] = i;
            } 
            // mixing the numbers up by swapping each spot with a random spot
            for (int i = size - 1; i > 0; i--) {
                int j = ThreadLocalRandom.current().nextInt(i + 1);
                int temp = numbers[i];
                numbers[i] = numbers[j];
                numbers[j] = temp;
            }
        }

        // checking if the user wants it ascending or descending
        if (order == ASCEND || order == DESCEND) {
            Arrays.sort(numbers); //smallest to biggest
        }
        if (order == DESCEND) {
            for (int i = 0; i < size / 2; i++) {
                // flip sorted ASCEND array
                int temp = numbers[i];
                numbers[i] = numbers[size - 1 - i];
                numbers[size - 1 - i] = temp;
            }
        }

        try (BufferedWriter writer = Files.newBufferedWriter(outputFile, StandardCharsets.UTF_8)) {
            for (int i = 0; i < size; i++) {
                int number = ThreadLocalRandom.current().nextInt(MAX_RANDOM_NUMBER + 1);
                writer.write(Integer.toString(number));

                // putting a space between numbers so they all go one line
                if (i < size - 1) {
                    writer.write(" ");
                }
            }
            writer.newLine();
        }
        return outputFile.toAbsolutePath();
    }
}
