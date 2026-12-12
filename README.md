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

### 1. Check your Java version

Open **Terminal** (Mac) or **Command Prompt** (Windows) and type:

```shell
java -version
```

Remember the number it shows (like 22). You'll need it in step 4.

### 2. Download Maven

Go to **maven.apache.org/download.cgi**. Under **Files**, download:

- **Mac:** the **Binary tar.gz archive**
- **Windows:** the **Binary zip archive**

### 3. Set up Maven

**Mac** (in Terminal):

```shell
tar -xf ~/Downloads/apache-maven-3.10.3-bin.tar -C ~
echo 'export PATH="$HOME/apache-maven-3.10.3/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```

If the downloaded file ends in `.tar.gz`, use `tar -xzf` and add `.gz` to the file name in the first line.

**Windows:**

1. Right-click the downloaded zip, choose **Extract All**, and extract it to `C:\` so you get `C:\apache-maven-3.10.3`.
2. In Command Prompt, run:

   ```shell
   set PATH=C:\apache-maven-3.10.3\bin;%PATH%
   ```

   This only lasts while that window is open, so run it again if you open a new one.

Check it worked (it should print a Maven version):

```shell
mvn -version
```

If you downloaded a different Maven version, change `3.10.3` in these commands to that version.

### 4. Change the Java version in pom.xml

Open `pom.xml` in the project folder (TextEdit or Notepad works) and find:

```xml
<maven.compiler.release>25</maven.compiler.release>
```

Change `25` to your Java number from step 1 and save. If your Java is 25 or newer, skip this step.

### 5. Go into the project folder

```shell
cd "path/to/BrownNyakairu-CS203-F26-Project2"
```

Tip: type `cd ` (with a space), drag the folder into the window, and press Enter.

### 6. Run it

```shell
mvn compile exec:java "-Dexec.mainClass=menu.AlgorithmRunner"
```

The first time takes a minute while it downloads what it needs. Then the menu shows up. Type your answer and press Enter for each question.

## Input files

The program asks if you want to **make a new input file** or **use one you already have**.

To use your own file, put it in your **Downloads** folder. It must be a `.txt` file of whole numbers separated by **spaces, commas, tabs, or new lines** (for example `5 3 9`, `5,3,9`, or one number per line). Then type its name when the program asks.

## Output

Everything is saved in your **Downloads** folder: the input files, the sorted output files, and `algorithm-results.xlsx` with a row for every run. Close the Excel file before running the program.