# Round Robin Algorithm

## Overview

The round robin algorithm has a time quantum of 2 units, meaning that there is a context switch happening after 2 iterations of the while-loop that runs the processes. The algorithm functions on a First-Come, First-Served basis, meaning that the earliest process to arrive in the `READY` queue will be the next process that runs. It will not immediately run a newly arrived process upon the next content switch if an earlier task (including ones that have already taken their turns) was in the `READY` queue before the new process.

## Compilation

On your machine's command line interface (CLI), navigate to a directory where you want to store the contents of the program, then clone the repository using git clone. Compile the program by entering the following into the CLI:
```text
javac Main.java
```
Run the program by entering the following into the CLI:
```text
java Main
```