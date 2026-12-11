# Parallel Sudoku Solver

A Java-based Sudoku solver that uses recursive backtracking to solve standard 9×9 Sudoku puzzles. The project aims to compare sequential execution with parallel execution using Java's Fork/Join framework.

## Project Overview

The application solves Sudoku puzzles using two approaches:

- **Sequential Solver:** Uses recursive backtracking to find a valid solution.
- **Parallel Solver:** Uses task splitting with Java Fork/Join to explore possible solutions concurrently.

The main goal is to study how parallel processing can improve solving performance compared with a traditional sequential algorithm.

## Sudoku Rules

- The board contains 9 rows and 9 columns.
- Empty cells are represented by 0.
- Each row must contain the numbers 1–9 without repetition.
- Each column must contain the numbers 1–9 without repetition.
- Each 3×3 subgrid must contain the numbers 1–9 without repetition.

## Project Structure

```text
src/
├── SudokuBoard.java
├── SudokuSolver.java
├── SequentialSudokuSolver.java
├── ParallelSudokuSolver.java
├── SudokuIO.java
├── SudokuExperiment.java
└── SudokuGUI.java
```

### Main Components

| Class / Interface | Responsibility |
|---|---|
| SudokuBoard | Represents the 9×9 board and provides validation, cloning, and board operations. |
| SudokuSolver | Defines the common solver interface. |
| SequentialSudokuSolver | Solves puzzles using recursive backtracking. |
| ParallelSudokuSolver | Uses Fork/Join task splitting to explore solutions in parallel. |
| SudokuIO | Handles puzzle input and output. |
| SudokuExperiment | Runs experiments and compares execution times. |
| SudokuGUI | Provides the graphical user interface for solving Sudoku puzzles. |


## Sequential Algorithm

The sequential solver uses the backtracking algorithm:

1. Validate the initial board.
2. Find an empty cell.
3. Try numbers from 1 to 9.
4. Check whether each number is a valid move.
5. Place a valid number and recursively solve the remaining board.
6. If the choice leads to a dead end, undo the move and try another number.
7. Continue until the board is solved or all possibilities fail.

The solver works on a cloned board to ensure that the original board remains unchanged if no solution is found.

## Parallel Algorithm

The parallel solver is designed using Java's Fork/Join framework.

Its intended approach includes:

- Splitting the search into independent tasks.
- Exploring different candidate values concurrently.
- Using cloned board states to avoid shared-state conflicts.
- Applying a branching threshold to control task creation.
- Stopping unnecessary tasks when a valid solution is found.

## Solver Contract

Both solver implementations follow the same interface:

```java
public interface SudokuSolver {
    boolean solve(SudokuBoard board);
    String getName();
}
```

- Returns `true` when a valid solution is found.
- Returns `false` when the puzzle is invalid or has no solution.
- Writes the solution into the original board on success.
- Leaves the original board unchanged on failure.

## Testing

Both Sequential and Parallel Sudoku solvers were tested using five puzzles with different difficulty levels (Easy, Medium, and Hard).

The following aspects were checked:
- **Functional Correctness:** Verify that both solvers produce valid Sudoku solutions.
- **Solution Validation:** Ensure that all rows, columns, and 3×3 subgrids follow Sudoku rules.
- **Performance Testing:** Measure and compare the average execution time of both solvers.
- **Result Comparison:** Calculate the speedup using:

  `Speedup = Sequential Time / Parallel Time`

All five puzzles were solved successfully by both implementations, and all generated solutions passed correctness validation.

## Experimental Results

The following table presents the average execution times of the Sequential and Parallel Sudoku solvers across five puzzles with different difficulty levels.

| Puzzle | Difficulty | Sequential Avg. (ms) | Parallel Avg. (ms) | Speedup | Both Valid? |
|:---:|:---:|---:|---:|---:|:---:|
| Puzzle 1 | Easy | 3.7242 | 10.8276 | 0.3440x | True |
| Puzzle 2 | Easy | 0.2951 | 3.7186 | 0.0794x | True |
| Puzzle 3 | Medium | 1.0130 | 3.2132 | 0.3153x | True |
| Puzzle 4 | Hard | 10.6396 | 19.9518 | 0.5333x | True |
| Puzzle 5 | Hard | 97.3300 | 47.1394 | 2.0647x | True |

### Performance Results Analysis

The results show that the Sequential solver outperformed the Parallel solver on the first four puzzles due to parallelization overhead, including task creation, scheduling, and synchronization.

However, the Parallel solver achieved a speedup of 2.0647x on Puzzle 5, demonstrating the potential performance benefits of parallel processing for more computationally demanding puzzles.

Both implementations successfully solved all five puzzles, and all generated solutions passed the correctness validation.

These results demonstrate that parallel processing does not always guarantee faster execution, as performance depends on puzzle complexity and parallelization overhead.

## Technologies Used

- Java
- Object-Oriented Programming (OOP)
- Recursive Backtracking
- Java Concurrency
- Fork/Join Framework

## How to Run

1. Clone or download the project.
2. Open a terminal in the project directory.
3. Compile the source files:

   ```bash
   javac -d out src/SudokuBoard.java src/SudokuSolver.java src/SequentialSudokuSolver.java src/ParallelSudokuSolver.java src/SudokuIO.java src/SudokuExperiment.java src/SudokuGUI.java
   ```
## Prerequisites

- Java Development Kit (JDK 8 or later; tested with JDK 21).
- Java and javac configured in the system PATH.
- No external libraries or dependencies are required.
- A graphical desktop environment is required for the Swing GUI.
- Run all commands from the project root directory.
  
4. Run the application:

   ```bash
   java -cp out SudokuGUI
   ```
   ## how to execute SudokuExperiment
   java -cp out SudokuExperiment
## Project Objectives

- Implement a correct sequential Sudoku solver.
- Develop a parallel Sudoku solver using task splitting.
- Apply object-oriented design principles.
- Compare sequential and parallel performance.
- Understand the impact of concurrency and task management on execution time.

## Team Project

Developed as a university project to study parallel processing, recursive algorithms, and performance comparison in Java.
