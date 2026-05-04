# Mini OS Simulator – FUE 2026
### Memory & Disk Management Simulator

> **Course:** Operating Systems-2 (CSC322 / CS432) · Spring 2026  
> **Faculty:** Computers and Information Technology · Computer Science Department  
> **University:** Future University in Egypt (FUE)  
> **Language:** Java (JDK 8 or higher)

---

## Table of Contents

1. [Project Overview](#1-project-overview)
2. [File Structure](#2-file-structure)
3. [How to Compile & Run](#3-how-to-compile--run)
4. [Program Inputs](#4-program-inputs)
5. [System Components](#5-system-components)
   - [Part A – Page Replacement](#part-a--page-replacement-algorithms)
   - [Part B – Disk Scheduling](#part-b--disk-scheduling-algorithms)
   - [Part C – Integration](#part-c--integration)
6. [Output Format](#6-output-format)
7. [Sample Run](#7-sample-run)
8. [Key Design Decisions](#8-key-design-decisions)

---

## 1. Project Overview

This project is a single-file Java simulator that models two core operating-system subsystems:

- **Virtual memory management** — simulates page replacement when the OS must decide which page to evict from RAM
- **Disk I/O scheduling** — simulates how the disk head moves to service pending read/write requests

The three parts of the simulation are:

| Part | What it does |
|------|-------------|
| A | Runs page replacement and shows a step-by-step frame table |
| B | Runs disk scheduling and shows head movement with total seek distance |
| C | Connects both: page faults automatically generate disk requests, which are then serviced by the chosen disk algorithm |

---

## 2. File Structure

```
MiniOSSimulator.java     ← single source file, contains everything
README.md                ← this file
```

All three parts live inside one public class with static methods. No external libraries are needed.

---

## 3. How to Compile & Run

**Step 1 – Compile:**
```bash
javac MiniOSSimulator.java
```

**Step 2 – Run:**
```bash
java MiniOSSimulator
```

The program will guide you through all inputs step by step in the terminal. No command-line arguments are needed.

---

## 4. Program Inputs

### Memory Inputs

| Input | Example |
|-------|---------|
| Number of frames | `3` |
| Page reference string length | `8` |
| Page reference string (space-separated) | `7 0 1 2 0 3 0 4` |
| Algorithm choice | `1` (FIFO), `2` (LRU), `3` (Optimal), `4` (Second Chance) |

### Disk Inputs

| Input | Example |
|-------|---------|
| Initial head position | `53` |
| Disk size / max cylinder | `200` |
| Number of disk requests | `8` |
| Disk request queue (space-separated) | `98 183 37 122 14 124 65 67` |
| Initial direction | `0` = left, `1` = right |
| Algorithm choice | `1` (FCFS), `2` (SCAN), `3` (CSCAN), `4` (LOOK), `5` (CLOOK) |

> **Note:** Direction only affects SCAN and LOOK. FCFS, CSCAN, and CLOOK always start by going right.

---

## 5. System Components

### Part A – Page Replacement Algorithms

#### FIFO (First-In First-Out)
The page that has been in memory the longest is evicted first. The program uses an `ArrayList` as a queue — the page at index `0` is always the oldest. Simple to implement but can cause Belady's anomaly (more frames → more faults).

#### LRU (Least Recently Used)
Evicts the page that was used least recently. The program tracks the last step each page was accessed using a plain `int[]` array (`lastUsedTime`). On a fault, it scans all frames and removes the one with the smallest timestamp.

#### Optimal (OPT)
Looks ahead in the reference string and evicts the page whose **next use is farthest in the future**. If a page will never be used again, it is the best candidate for eviction. Produces the minimum possible page faults — used as a theoretical benchmark.

#### Second Chance (Clock Algorithm)
Each page has a **reference bit**. On a page hit, the bit is set to `true`. On a fault, the algorithm scans from the front:
- If a page's bit is `false` → evict it
- If a page's bit is `true` → clear the bit, move the page to the back (give it a second chance), and continue scanning

This approximates LRU without the cost of tracking exact timestamps.

---

### Part B – Disk Scheduling Algorithms

#### FCFS (First-Come First-Served)
Requests are serviced in the exact order they were received. Simple and fair, but can cause very large head movements.

#### SCAN (Elevator Algorithm)
The head moves in one direction, services all requests it encounters, travels to the disk boundary (`0` or `diskSize - 1`), then reverses direction and services the other side. Behaves like an elevator.

#### CSCAN (Circular SCAN)
Like SCAN, but after reaching the end of the disk the head **jumps back to cylinder 0** (without servicing requests on the way back) and sweeps in the same direction again. Provides more uniform wait times than SCAN.

#### LOOK
Same as SCAN, but the head only travels as far as the **last pending request** in each direction — it does not go all the way to the disk boundary. More efficient than SCAN.

#### CLOOK (Circular LOOK)
Same as CSCAN, but the head jumps back to the **lowest pending request** instead of cylinder 0. Combines the efficiency of LOOK with the uniform wait time of CSCAN.

---

### Part C – Integration

This is the core of the project. It connects memory and disk together:

```
Page reference string
        ↓
  FIFO page replacement
        ↓
   Page fault detected?
        ↓ YES
  Generate disk request
  (block = page × 10)
        ↓
  Add to disk request queue
        ↓
After all pages processed...
        ↓
  Run chosen disk scheduling
  algorithm on all requests
```

**How the disk block address is assigned:**  
Block number = page number × 10 (a simple simulation mapping — page 7 → block 70, page 3 → block 30, etc.)

**Output per step:**
- Frame table state
- HIT or FAULT
- If FAULT: which page was replaced and which disk block was requested

After all pages are processed, the full list of disk requests is serviced by the disk algorithm the user chose.

---

## 6. Output Format

### Page Replacement Table (Parts A & C)

```
Step  Page  Frames                   Status
----  ----  -------                  ------
1     7     [7]                      FAULT
2     0     [7, 0]                   FAULT
3     1     [7, 0, 1]                FAULT
4     2     [2, 0, 1]                FAULT
5     0     [2, 0, 1]                HIT
...
--------------------------------------------------
Total Page Faults : 6
Page Fault Rate   : 75.00%
```

- `FAULT` = the page was not in memory and had to be loaded from disk
- `HIT` = the page was already in memory, no disk access needed

### Disk Scheduling Output (Parts B & C)

```
Head Movement: 53 -> 65 -> 67 -> 98 -> 122 -> 124 -> 183
Total Seek Distance : 236
Average Seek Time   : 33.71
```

---

## 7. Sample Run

Use these values to quickly test all three parts:

```
--- MEMORY MANAGEMENT SETUP ---
Enter number of frames: 3
Enter page reference string length: 8
Enter page reference string (space-separated): 7 0 1 2 0 3 0 4
Select algorithm (1-4): 1

--- DISK SCHEDULING SETUP ---
Enter initial head position: 53
Enter disk size (max cylinder): 200
Enter number of disk requests: 8
Enter disk request queue (space-separated): 98 183 37 122 14 124 65 67
Enter initial direction (0=left, 1=right): 1
Select algorithm (1-5): 2
```

---

## 8. Key Design Decisions

- **Single file** — everything is in `MiniOSSimulator.java` for easy submission and compilation
- **Basic Java only** — uses `ArrayList`, `Collections.sort()`, and plain `for` loops; no streams, lambdas, or switch expressions
- **No external libraries** — compiles and runs with any standard JDK installation
- **Part C uses FIFO internally** — keeps the integration output easy to trace by hand
- **Page numbers up to 999** — the `lastUsedTime[]` and `referenceBit[]` arrays are sized 1000; increase if needed
- **Disk block mapping** — block = page × 10 is defined in one place in `runIntegration()` and can be changed easily

---

*Mini OS Simulator · FUE 2026 · CSC322 / CS432*