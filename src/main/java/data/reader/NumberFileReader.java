package data.reader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.io.BufferedReader;
import java.util.Arrays;

/** Reads integer data files into arrays for the search and sorting algorithms. */
public final class NumberFileReader {
    // this is the most amount of numbers an array in java can hold, '- 8' is to allocate the extra space java uses to store alongside every array so it can manage it
    private static final int MAX_ARRAY_SIZE = Integer.MAX_VALUE - 8;

    private NumberFileReader() {
    }

    // reads the numbers from the file into the array
    // the numbers are allowed to be separated by numbers, spaces, commas and new lines for old files to work
    // reads once character at a time and builds each number as it goes so it never has to hold the whole file as text so we have more memory/space to use
    public static int[] readNumbers(Path file) throws IOException {
        if (file == null) {
            throw new IllegalArgumentException("File path cannot be null.");
        }
        if (!Files.exists(file)) {
            throw new NoSuchFileException(file.toString());
        }
        if (!Files.isRegularFile(file)) {
            throw new IOException("Path is not a regular file: " + file);
        }
        if (!Files.isReadable(file)) {
            throw new IOException("File is not readable: " + file);
        }

        int[] numbers = new int[1024]; // here it starts small and gets bigger when the file fills up
        int count = 0; // counts how many numbers have been read so far
        long current = 0; // the number we're building rn

        boolean negative = false;
        boolean inNumber = false; // if were in the middle of a number
        StringBuilder badPiece = null; // only used if something in the file isn't a number

        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            int c;

            // keep reading a character at a time
            while((c = reader.read()) != -1) {
                char ch = (char) c;

                // checking if the character is a break between numbers
                if (ch == ' ' || ch == ',' || ch == '\n' || ch == '\r' || ch == '\t') {
                    if (badPiece != null) {
                        throwBadPiece(count, file, badPiece);
                    }
                    if (negative && !inNumber) {
                        throwBadPiece(count, file, new StringBuilder("-"));
                    }
                    // save when we finish a new number
                    if (inNumber) {
                        numbers = saveNumber(numbers, count, current, negative, file);
                        count++;
                        current = 0;
                        negative = false;
                        inNumber = false;
                    }
                } else if (ch >= '0' && ch <= '9' && badPiece == null) {
                    // adding this digit onto the end of the we're building
                    current = current * 10 + (ch - '0');
                    inNumber = true;

                    // checking if the number got too big to fit in an int
                    if (current > 2_147_483_648L) {
                        throw new IOException("Number " + (count + 1) + " in " + file.getFileName() + " is too big to fit in an int.");
                    }
                } else if (ch == '-' && !inNumber && !negative && badPiece == null) {
                    negative = true;
                } else {
                    if (badPiece == null) {
                        badPiece = new StringBuilder();
                        if (negative) {
                            badPiece.append('-');
                        }
                        if (inNumber) {
                            badPiece.append(current);
                        }
                    }
                    badPiece.append(ch);
                }
            }
        }

        if (badPiece != null) {
            throwBadPiece(count, file, badPiece);
        }
        if (inNumber) {
            numbers = saveNumber(numbers, count, current, negative, file);
            count++;
        } else if (negative) {
            throwBadPiece(count, file, new StringBuilder("-"));
        }

        // cutting the array down to exactly how many numbers there are
        return Arrays.copyOf(numbers, count);
    }

    // puts the finished number in the array making the array bigger first if its full
    private static int[] saveNumber(int[] numbers, int count, long current, boolean negative, Path file) throws IOException {
        long value = negative ? -current : current;

        // checking if it fits in an int
        if (value > Integer.MAX_VALUE || value < Integer.MIN_VALUE) {
            throw new IOException("Number " + (count + 1) + " in " + file.getFileName() + " is too big to fit in an int.");
        }

        // checking if the array is full so it can make it bigger
        if (count == numbers.length) {
            //checking if we already hit the most a java array can hold
            if (numbers.length == MAX_ARRAY_SIZE) {
                throw new IOException(file.getFileName() + " has more than " + MAX_ARRAY_SIZE + " numbers, which is the most a java array can hold.");
            }
            // using long so the new size can't go past the int limit
            long newSize = (long) numbers.length + numbers.length / 2;
            numbers = Arrays.copyOf(numbers, (int) Math.min(newSize, MAX_ARRAY_SIZE));
        }
        numbers[count] = (int) value;
        return numbers;
    }

    // stops reading and says which numbers in the file was wrogn
    private static void throwBadPiece(int count, Path file, StringBuilder badPiece) throws IOException {
        throw new IOException("Number " + (count + 1) + " in " + file.getFileName() + " is not a whole number: " + badPiece);
    }
}
