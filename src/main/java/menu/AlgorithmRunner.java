package menu;

import java.io.IOException;
import java.util.Scanner;

/** Coordinates number-file input and algorithm execution. */
public class AlgorithmRunner {
    /** Starts the interactive program. */
    public static void main(String[] args) {
        // stops POI from printing this: Log4j could not find a logging provider
        System.setProperty("log4j2.loggerContextFactory", 
        "org.apache.logging.log4j.simple.SimpleLoggerContextFactory");
        
        try (Scanner scanner = new Scanner(System.in)) {
            int[] numbers;
            try {
                numbers = NumberFileInput.loadNumbers(scanner);
            } catch (IOException | IllegalArgumentException exception) {
                System.err.println("Could not prepare input file: " + exception.getMessage());
                return;
            }

            AlgorithmSelector.run(numbers, scanner);
        } catch (OutOfMemoryError error) {
            // backup in case the memory check missed it
            System.err.println("Not enough memory for that many numbers on this computer. Try a smaller size.");
        }
    }
}
