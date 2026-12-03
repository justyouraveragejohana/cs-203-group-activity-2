package menu;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Scanner;
import java.util.Arrays;

import data.reader.NumberFileReader;
import data.generator.RandomNumberFileGenerator;

/* Prompts for either a generated input file or an existing file. */
final class NumberFileInput {
    // name of the input file so it can be saved in the excel sheet
    static String filePath = "";

    // how the numbers in the input file are arranged and if any repeat (this is for the excel sheet)
    static String inputOrder = "";
    static String hasRepeats = "";

    private NumberFileInput() {
    }

    /* Collects the selected file, then returns its validated contents as an array. */
    static int[] loadNumbers(Scanner scanner) throws IOException {
        System.out.println("Choose an input file:");
        System.out.println("1. Generate a random numbered input file");
        System.out.println("2. Use an existing input file");
        int sourceChoice = MenuInput.readNumber(scanner, "Enter a choice (1-2): ", 1, 2);

        Path file;
        if (sourceChoice == 1) {
            file = generateNumbersFile(scanner);
            System.out.println("Generated input file: " + file);
        } else {
            file = askForExistingFile(scanner);
        } 

        // saving just the file name for the excel sheet
        filePath = file.toAbsolutePath().toString();

        int[] numbers = NumberFileReader.readNumbers(file);
        describeNumbers(numbers);
        return numbers;
    }

    // looks at the numbers to find out their order and if there are any repeats
    // not private so the batch runner can use it too
    static void describeNumbers(int[] numbers) {
        boolean ascend = true;
        boolean descend = true;

        // checking numbers next to each other
        for (int i = 0; i < numbers.length - 1; i++) {
            if (numbers[i] > numbers[i + 1]) {
                ascend = false;
            }

            if (numbers[i] < numbers[i + 1]) {
                descend = false;
            }
        }

        if (ascend) {
            inputOrder = "Ascending";
        }
        else if (descend) {
            inputOrder = "Descending";
        }
        else {
            inputOrder = "Random";
        }

        // sort a copy so any repeated numbers end up next to each other
        int[] copy = Arrays.copyOf(numbers, numbers.length);
        Arrays.sort(copy);
        hasRepeats = "No";
        for (int i = 0; i < copy.length - 1; i++) {
            // checking if two numbers next to each other are the same
            if (copy[i] == copy[i + 1]) {
                hasRepeats = "Yes";
                break;
            }
        }
    }


    /* Prompts for the output file size and name, then creates the file. */
    private static Path generateNumbersFile(Scanner scanner) throws IOException {
        // keep asking until we get a size the computer has enough memory for
        int size;
        while(true) {
            // 2,147,483,639 is the most numbers a java array can hold
            size = MenuInput.readNumber(scanner, "Enter the number of random integers to generate: ", 0, 2_147_483_639);

            // program hold about 3 copies of the numbers at once that are 4 bytes each
            long needed = (long) size * 4 * 3;
            long available = Runtime.getRuntime().maxMemory();

            // checking if this computer has enough memory for that many numbers
            if (needed <= available) {
                break;
            }
            System.out.println("This device only has enough memory for " + (available / 12) + " numbers. Try a smaller size.");
        }

        // asking user how the numbers should be ordered so we can test best and worst cases
        System.out.println("How should the INPUT file numbers be arranged?");
        System.out.println("1. Random");
        System.out.println("2. Ascending");
        System.out.println("3. Descending");
        int order = MenuInput.readNumber(scanner, "Enter a choice (1-3): ", 1, 3);

        // asking user if numbers can repeat also to test best and worse cases
        System.out.println("Can numbers repeat?");
        System.out.println("1. Yes");
        System.out.println("2. No");
        boolean repeats = MenuInput.readNumber(scanner, "Enter a choice (1-2): ", 1, 2) == 1;

        // keep asking until we get a file name that works
        while (true) {
            System.out.print("Enter an input file name (no need to add .txt to the end): ");

            try {
                return RandomNumberFileGenerator.generateFile(size, scanner.nextLine().trim(), order, repeats);
            } catch (IllegalArgumentException e) {
                // name was empty or bad character in it so tell them what happened and ask again
                System.out.println(e.getMessage());
            }
        }
    }

    // keeps asking for a file name until it finds a input file that works
    private static Path askForExistingFile(Scanner scanner) {
        while (true) {
            System.out.print("Enter the input file name (ex. test.txt): ");
            String name = scanner.nextLine().trim();

            // adding .txt if they left it off
            if (!name.endsWith(".txt")) {
                name = name + ".txt";
            }

            // looking in downloads folder for saved file
            Path file = Path.of(System.getProperty("user.home"), "Downloads", name);

            try {
                // reading it here just to check if it's a real input file with numbers
                NumberFileReader.readNumbers(file);
                return file;
            } catch (NoSuchFileException e) {
                System.out.println("Could not find that file, make sure it's in your downloads folder and try again.");
            } catch (IOException | IllegalArgumentException e) {
                // file is there but something is wrong with it
                System.out.println("Could not use that file: " + e.getMessage());
            }
        }
    }
}