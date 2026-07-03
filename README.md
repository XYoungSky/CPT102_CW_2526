# CPT102 Coursework

This repository contains the two take-home phases of the CPT102 Data Structures coursework. The goal is to find an optimal collision-free schedule for two robots moving simultaneously on a hospital grid.

The robots may move north, east, south, west, or wait. They cannot enter walls, occupy the same cell, or swap cells in one tick. The solver returns the minimum makespan, or `-1` when no valid schedule is found.

## Structure

```text
.
├── docs/                  Coursework specifications
├── CW1/src/Phase1_Soln.java
└── CW2/src/Phase2_Soln.java
```

Coursework documents:

- [Overview](<docs/CPT102 CW overview.pdf>)
- [Phase 1 specification](<docs/CPT102 CW1.pdf>)
- [Phase 2 specification](<docs/CPT102 CW2.1.pdf>)

## Solutions

| Phase | Approach | Entry point |
| --- | --- | --- |
| Phase 1 | Array-based reachability search with a time limit `T` | `solve(String[] map, int T)` |
| Phase 2 | Breadth-first search over robot configuration states | `solve(String[] map)` |

Both solutions print one optimal schedule when a solution is found.

## Run

JDK 17 or later is recommended.

```bash
mkdir -p build/cw1 build/cw2

javac -d build/cw1 CW1/src/Phase1_Soln.java
java -cp build/cw1 Phase1_Soln

javac -d build/cw2 CW2/src/Phase2_Soln.java
java -cp build/cw2 Phase2_Soln
```

Phase 1 runs five embedded test cases. Phase 2 runs a simple parallel-path example with an expected makespan of `4`.
