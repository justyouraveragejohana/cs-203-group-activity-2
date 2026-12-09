# CS 203 Group Activity 2
 
## Project overview
 
This Java console program lets you sort or search integer data using several
algorithms. It can generate an input file or read an existing text file, reports
the selected algorithm's runtime and basic operation count, saves the sorted
output to a file, and records each run in an Excel workbook. The input file can
be random, ascending, or descending, with or without repeated numbers, so the
best, average, and worst cases of each algorithm can be compared.
 
## Requirements
 
- JDK 25
- Maven (only needed to build and run from a terminal)
- VS Code Java support, if using the VS Code Run button
 
The project uses Apache POI to create and update the Excel results workbook.
Maven resolves this dependency from `pom.xml`.
 
## Compile and run
 
### In VS Code
 
1. Make sure the project is using JDK 25.
2. Open `src/main/java/menu/AlgorithmRunner.java`.
3. Click **Run** above the `main` method.
 
The Run button compiles and starts the interactive program. Run
`AlgorithmRunner` only; it coordinates input, algorithm selection, and results
reporting.
 
### From a terminal
 
From the project root, compile the project and run the interactive program:
 
```shell
mvn clean package
mvn exec:java -Dexec.mainClass="menu.AlgorithmRunner"
```
 
## Using the program
 
### 1. Choose an input file
 
Choose whether to generate a random input file or use an existing file.
 
**Generate a new input file:**
 
1. Enter how many numbers to generate. Any whole number from 0 up to
   2,147,483,639 (the most a Java array can hold) works, and commas are okay
   (for example, `100,000`). If the computer doesn't have enough memory for
   that many numbers, the program says how many it can handle and asks again.
2. Choose how the numbers should be arranged: random, ascending (smallest to
   biggest), or descending (biggest to smallest).
3. Choose whether numbers can repeat.
   - **Yes:** each number is picked at random from 0 to 1,000, so the same
     number can show up more than once.
   - **No:** the numbers are 0 up to the size minus 1, and each one shows up
     only once.
4. Enter a name for the input file. You don't need to add `.txt`. The file is
   saved in your `Downloads` folder.
 
**Use an existing input file:**
 
Put the `.txt` file in your `Downloads` folder, then enter its name (with or
without `.txt`). It must contain whole numbers (integers), separated by spaces,
commas, tabs, or line breaks. Negative numbers are accepted; decimals and other
characters are not. For example, `12, -3  45` is valid. Empty files are okay.
The program checks the numbers itself to find their order (random, ascending,
or descending) and whether any repeat, so that can be saved in Excel too.
 
### 2. Choose an algorithm
 
Choose one of the sorting or searching algorithms (1-11).
 
- For a search, enter the number to find. Binary search sorts a copy of the
  input before searching. That sort isn't counted or timed, only the search is.
- Quick sort (option 5) asks which pivot to use: first, last, middle, random,
  or median of three.
- Hybrid quick sort (option 11) asks for a cutoff size. Pieces that size or
  smaller get sorted with insertion sort. 16 is a good place to start.
 
Every algorithm works on a copy of the original input, so the input file is
never changed.
 
### 3. Results
 
The program prints the runtime in milliseconds and the basic operation count.
The basic operation for every algorithm is comparing two numbers. For a search
it also prints whether the number was found and its position.
 
**Sorted output file:** after a sort, the sorted numbers are saved in your
`Downloads` folder as `<input file name>-<algorithm>-sorted.txt`, for example
`test-merge-sort-sorted.txt`. The file is saved after the timer stops, so
saving it isn't part of the runtime. Searches don't make a sorted file.
 
**Excel results:** each run is added as a new row in
`Downloads/algorithm-results.xlsx`. The file is made the first time you run
the program. The columns are:
 
- **Run:** Run number
- **Input Size:** How many numbers were in the input file
- **Input Order:** Random, Ascending, or Descending
- **Repeats:** Yes or No
- **Sort or Search:** Which kind of algorithm ran
- **Algorithm:** The algorithm's name. Quick sort includes the pivot (for example, "Quick sort median-of-three pivot") and hybrid quick sort includes the cutoff (for example, "Hybrid quick sort cutoff 16")
- **Input File Name:** Link to the input file
- **Searched Number (k):** The number searched for (N/A for sorts)
- **Position of k:** Where it was found, or Not Found (N/A for sorts)
- **Basic Ops Count:** Number of comparisons
- **Runtime (ms):** How long the algorithm took in milliseconds
- **Sorted File Name:** Link to the sorted output file (N/A for searches)
 
Close the Excel file before running the program. If it's open, the run can't
be saved and the program will say so.
 
## Algorithms
 
- **Sort — Bubble sort:** Repeatedly swaps adjacent out-of-order values.
- **Sort — Heap sort:** Builds a max heap and repeatedly moves its largest value to the end.
- **Sort — Insertion sort:** Inserts each value into its position in the sorted portion.
- **Sort — Merge sort:** Recursively sorts halves and merges them.
- **Sort — Quick sort:** Partitions around a pivot and recursively sorts each side. The pivot can be the first, last, middle, random, or median-of-three value.
- **Sort — Selection sort:** Repeatedly selects the smallest remaining value.
- **Search — Sequential search:** Checks values in order until the target is found or the input ends.
- **Search — Binary search:** Searches a sorted copy by repeatedly halving the search range.
 
### Extra Credit Algorithms
 
These are improved versions of the sorts above. The slides mention
better pivot choices, switching to insertion sort for small subarrays, and
bottom-up merge sort. But binary insertion sort is from outside the slides.
 
- **Sort — Quick sort pivot choice:** Part of option 5. Lets you compare pivots, like how the first or last value as the pivot is the worst case on sorted input.
- **Sort — Bottom-up merge sort:** Merge sort using loops instead of recursion. Merges pieces of size 1, then 2, then 4, and so on, and skips a merge when the two pieces are already in order.
- **Sort — Binary insertion sort:** Insertion sort that uses binary search to find where each value goes. Uses fewer comparisons, but still shifts values one at a time.
- **Sort — Hybrid quick sort:** Quick sort with a random pivot that switches to insertion sort once a piece is at or below the cutoff size.
 
## Project structure
 
- `src/main/java/menu/` — `AlgorithmRunner` entry point, input and algorithm
  menus, and sorting/search result reporting.
- `src/main/java/algorithms/sort/` — the six sorting implementations, plus the
  extra credit sorts (`bottom_up_merge_sort`, `binary_insertion_sort`,
  `hybrid_quick_sort`).
- `src/main/java/algorithms/search/` — sequential and binary search
  implementations.
- `src/main/java/data/generator/` — makes the input files (random, ascending,
  or descending, with or without repeats).
- `src/main/java/data/reader/` — reads and checks the numbers in an input file.
- `src/main/java/data/writer/` — saves the sorted output files.
- `src/main/java/data/excel/` — creates the Excel workbook and saves each run.
 