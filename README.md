# CS 203 Group Activity 2

A Java console program for running sorting and searching algorithms on integer data. It reports each run's timing and operation count, then records the results in an Excel workbook.

## Requirements

- Java 25 (JDK), the latest LTS release
- Apache Maven 3.9 or later

Check that both are available from your terminal:

```text
java -version
mvn -version
```

## Build and run

From the project root, compile the project and start the interactive algorithm menu:

```text
mvn clean compile
mvn exec:java -Dexec.mainClass=Menu.AlgorithmRunner
```

The program first asks how to get its input:

1. **Generate a random input file**: enter a count from 0 to 1,000,000 and a file name. The program writes that many integers (each from 0 to 10) to a `.txt` file in your `Downloads` folder; it adds `.txt` if omitted.
2. **Use an existing input file**: place a `.txt` file in your `Downloads` folder and enter its name. It must contain one 32-bit integer per line. Blank lines and invalid numbers are rejected.

Next, choose one of the six sorting or two searching algorithms. For a search, enter the integer to find. Binary search sorts a copy of the input before searching; sorting and searching do not change the original input data.

An existing input file must have one integer on each line, for example:

```text
14
-3
27
```

Results, including timing and basic-operation counts, are printed in the terminal. Search results show a zero-based index and a one-based element position. Each run is also appended to `Downloads/algorithm-results.xlsx`; close the workbook in Excel before running the program if it is already open.

## Source files

All Java source files are under `src/main/java`:

| Path | Purpose |
| --- | --- |
| `Menu/AlgorithmRunner.java` | Application entry point; loads input and starts the algorithm menu. |
| `Menu/NumberFileInput.java` | Prompts for generated or existing input files. |
| `Menu/AlgorithmSelector.java` | Displays algorithm choices and runs the selected algorithm. |
| `Menu/menu_input.java` | Validates numeric menu and search input. |
| `Menu/SortReporter.java` | Prints sort timing and operation counts and saves the run. |
| `Menu/SearchReporter.java` | Prints search results, position, timing, and operation count. |
| `algorithms/sort/` | Bubble, heap, insertion, merge, quick, and selection sort implementations. |
| `algorithms/search/` | Sequential and binary search implementations. |
| `data/generator/RandomNumberFileGenerator.java` | Creates random-number text files; can also be run on its own with `mvn exec:java -Dexec.mainClass=data.generator.RandomNumberFileGenerator`. |
| `data/reader/NumberFileReader.java` | Validates and reads integer text files. |
| `data/excel/excel_data.java` | Appends run details to `algorithm-results.xlsx`. |
| `Main.java` | Separate Apache POI smoke-test entry point; creates `test.xlsx` and is not the algorithm menu. |
