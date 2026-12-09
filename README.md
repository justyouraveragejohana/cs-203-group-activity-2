# CS 203 Group Project 2: Sorting and Searching Algorithms

Group 2: Micaiah Brown and Johana Nyakairu

## What this program does

This is a Java program that runs in the terminal. You give it a file of numbers, pick a sorting or searching algorithm, and it tells you how long the algorithm took and how many comparisons it made. We used it to get all the data in our report.

It can:

- make an input file for you, or use one you already have
- make the numbers random, ascending, or descending, with or without repeats, so you can test the best, average, and worst cases
- save the sorted numbers to a new file
- save every run as a row in an Excel file

## What you need

- **Java (JDK 25)**
- **Maven**, if you're running it from a terminal or a code editor that isn't VS Code. Maven also downloads Apache POI for you, which is what the program uses to make the Excel file.
- A **Downloads** folder in your home folder. The program saves everything there. Most computers already have one. If yours doesn't, make one first, or the program can't save anything.

## How to run it

The file you run is always `src/main/java/menu/AlgorithmRunner.java`. It starts the menu and calls everything else, so you don't need to run any of the other files.

### VS Code

1. Install the **Extension Pack for Java** if you don't have it.
2. Open the project folder.
3. Open `AlgorithmRunner.java` and click **Run** above `main`.

### Terminal (works with any editor)

Open a terminal in the project folder (the one with `pom.xml`) and run:

```shell
mvn clean package
mvn exec:java -Dexec.mainClass="menu.AlgorithmRunner"
```

The first command compiles the code and downloads Apache POI. The second one starts the program. After the first time you only need the second command, unless you change the code.

### Online

The program needs Maven to get Apache POI. So simple online Java compilers (the kind where you paste one file in) won't work, because this project is a lot of files plus a library. Something like **GitHub Codespaces** works, since it gives you a real terminal:

1. On the GitHub repo, click **Code → Codespaces → Create codespace**.
2. In its terminal, run `mkdir -p ~/Downloads` to make the Downloads folder.
3. Run the two terminal commands above.

## Using the program

### 1. Pick your input

You can make a new input file or use one you already have.

**Making a new file:**

1. Enter how many numbers you want. Commas are fine (like `100,000`). The most you can do is 2,147,483,639, which is the biggest a Java array can be. If your computer doesn't have enough memory for that many, the program tells you how many it can handle and asks again.
2. Pick the order: random, ascending (smallest to biggest), or descending (biggest to smallest).
3. Pick if numbers can repeat.
   - **Yes:** every number is random from 0 to 1,000, so the same number can show up more than once.
   - **No:** the numbers are 0 up to the size minus 1, and each one only shows up once.
4. Give the file a name. You don't need to type `.txt`. It gets saved in your Downloads folder.

**Using your own file:**

Put the `.txt` file in your Downloads folder and type its name. The numbers can be split up by spaces, commas, or new lines. The program figures out the order and whether there are repeats by itself, so that can go in the Excel file too.

### 2. Pick an algorithm

| Option | Algorithm |
| --- | --- |
| 1 | Bubble sort |
| 2 | Heap sort |
| 3 | Insertion sort |
| 4 | Merge sort |
| 5 | Quick sort |
| 6 | Selection sort |
| 7 | Sequential search |
| 8 | Binary search |
| 9 | Bottom-up merge sort (extra credit) |
| 10 | Binary insertion sort (extra credit) |
| 11 | Hybrid quick sort (extra credit) |

Some options ask you one more thing:

- **Searches** ask for the number to look for. Binary search sorts a copy of the numbers first, since it only works on sorted data. That sort isn't timed or counted, only the search is.
- **Quick sort** asks which pivot to use: first, last, middle, random, or middle of three.
- **Hybrid quick sort** asks for a cutoff. Any piece that size or smaller gets sorted with insertion sort instead. We used 16.

Every algorithm sorts a copy, so your input file never gets changed.

### 3. Results

The program prints:

- the **runtime** in milliseconds
- the **basic operation count**, which is the number of comparisons. For every algorithm the basic operation is comparing two numbers.
- for searches, whether the number was found and where

**Sorted file:** after a sort, the sorted numbers get saved in Downloads as `<input file name>-<algorithm>-sorted.txt`, like `test-merge-sort-sorted.txt`. It's saved after the timer stops, so saving the file doesn't count in the runtime. Searches don't make this file.

**Excel file:** every run gets added as a new row in `Downloads/algorithm-results.xlsx`. The program makes the file the first time you run it. **Close the Excel file before running the program.** If it's open, the run can't be saved and the program will tell you.

| Column | What it shows |
| --- | --- |
| Run | Run number |
| Input Size | How many numbers were in the file |
| Input Order | Random, Ascending, or Descending |
| Repeats | Yes or No |
| Sort or Search | Which kind of algorithm it was |
| Algorithm | The algorithm's name. Quick sort includes the pivot (like "Quick sort random pivot") and hybrid quick sort includes the cutoff (like "Hybrid quick sort cutoff 16") |
| Input File Name | Link to the input file |
| Searched Number (k) | The number searched for (N/A for sorts) |
| Position of k | Where it was found, or Not Found (N/A for sorts) |
| Basic Ops Count | Number of comparisons |
| Runtime (ms) | How long the algorithm took |
| Sorted File Name | Link to the sorted file (N/A for searches) |

## The algorithms

| Algorithm | How it works |
| --- | --- |
| Bubble sort | Goes through the list swapping numbers next to each other if they're out of order. Stops early if a pass makes no swaps. |
| Heap sort | Builds a max heap, then keeps moving the biggest number to the end. |
| Insertion sort | Takes each number and moves it back into place in the sorted part. |
| Merge sort | Splits the list in half, sorts each half, then merges them back together. |
| Quick sort | Picks a pivot, puts smaller numbers on one side and bigger ones on the other, then sorts each side. |
| Selection sort | Finds the smallest number left and puts it next in line. |
| Sequential search | Checks each number one by one until it finds the target or reaches the end. |
| Binary search | Checks the middle of a sorted list and cuts the list in half each time. |

### Extra credit

These are better versions of the sorts above. The pivot choices, the hybrid quick sort, and bottom-up merge sort come from ideas in the class slides. Binary insertion sort is from outside the slides.

| Algorithm | How it works |
| Quick sort pivot choice | Part of option 5. Lets you compare pivots. For example, using the first or last number as the pivot is the worst case on sorted input. |
| Bottom-up merge sort | Merge sort with loops instead of recursion. It merges pieces of size 1, then 2, then 4, and so on. It skips a merge if the two pieces are already in order. |
| Binary insertion sort | Insertion sort, but it uses binary search to find where each number goes. That means fewer comparisons, but it still has to shift numbers over one at a time. |
| Hybrid quick sort | Quick sort with a random pivot that switches to insertion sort once a piece is at or below the cutoff. |

## How the files are set up

- `src/main/java/menu/`: `AlgorithmRunner` (the file you run), the menus, and the code that prints the results
- `src/main/java/algorithms/sort/`: all the sorts, including the extra credit ones (`bottom_up_merge_sort`, `binary_insertion_sort`, and `quick_insertion_sort`, which is the hybrid quick sort)
- `src/main/java/algorithms/search/`: sequential and binary search
- `src/main/java/data/generator/`: makes the input files
- `src/main/java/data/reader/`: reads the input files and checks the numbers
- `src/main/java/data/writer/`: saves the sorted files
- `src/main/java/data/excel/`: makes the Excel file and saves each run
