# CPT102 Coursework: Optimal Synchronised Robot Scheduling

This repository contains the two take-home phases of the CPT102 Data Structures coursework. The project computes a collision-free synchronised schedule for two hospital courier robots moving on a rectangular grid. If a schedule exists, the objective is to minimise its **makespan**: the number of simultaneous movement ticks required for both robots to reach their targets.

The coursework is implemented in two ways:

- **Phase 1:** array-based reachability search up to a user-supplied time bound `T`.
- **Phase 2:** breadth-first search (BFS) over an implicit configuration graph.

## Coursework Documents

- [Coursework overview](<docs/CPT102 CW overview.pdf>)
- [Phase 1 task sheet](<docs/CPT102 CW1.pdf>)
- [Phase 2 task sheet](<docs/CPT102 CW2.1.pdf>)

## Problem Definition

Each map is represented by a rectangular `String[]`. Every character has the following meaning:

| Symbol | Meaning |
| --- | --- |
| `#` | Wall or blocked cell |
| `.` | Free cell |
| `A` | Starting position of Robot A |
| `B` | Starting position of Robot B |
| `a` | Target position of Robot A |
| `b` | Target position of Robot B |

At every tick, each robot chooses one move from north, east, south, west, or wait. A pair of moves is legal only when:

1. Neither robot moves into a wall or outside the map.
2. The robots do not occupy the same cell after the tick.
3. The robots do not swap cells during the same tick.

The solver returns the minimum makespan and prints one corresponding optimal schedule. It returns `-1` when no valid schedule can be found under the phase-specific search conditions.

## Repository Structure

```text
CPT102_CW_2526/
├── README.md
├── docs/
│   ├── CPT102 CW overview.pdf
│   ├── CPT102 CW1.pdf
│   └── CPT102 CW2.1.pdf
├── CW1/
│   └── src/
│       └── Phase1_GroupL2_15_Soln.java
└── CW2/
    └── src/
        └── Phase2_GroupL2_15_Soln.java
```

## Implementations

### Phase 1: Array-Based Reachability

`Phase1_GroupL2_15_Soln.solve(String[] map, int T)` indexes all `P` free cells and uses `reachable[t][a][b]` to record whether the joint robot state `(a, b)` can be reached at time `t`. It examines legal pairs of successor moves level by level until it reaches `(targetA, targetB)` or the maximum time `T`.

Parent arrays retain predecessor states so that one optimal schedule can be reconstructed and printed. If no target state is found at or before `T`, the method returns `-1`.

### Phase 2: Configuration Graph and BFS

`Phase2_GroupL2_15_Soln.solve(String[] map)` treats each legal pair of robot positions `(a, b)` as a graph vertex. A directed edge represents one legal pair of simultaneous moves and therefore has unit cost. Successor vertices are generated on demand rather than stored in a complete adjacency list.

BFS visits vertices in non-decreasing distance from the start state. Consequently, the first visit to the target state gives a shortest path and an optimal makespan. Parent arrays are used to reconstruct the movement schedule. Unlike Phase 1, this search does not require a user-supplied time limit.

## Requirements and Running the Code

Use JDK 17 or later. From the repository root, compile into a local `build` directory:

```bash
mkdir -p build/cw1 build/cw2

javac -d build/cw1 CW1/src/Phase1_GroupL2_15_Soln.java
java -cp build/cw1 Phase1_GroupL2_15_Soln

javac -d build/cw2 CW2/src/Phase2_GroupL2_15_Soln.java
java -cp build/cw2 Phase2_GroupL2_15_Soln
```

Both source files expose their `solve` methods for use with other maps. Their `main` methods run the examples currently included in the source code.

## Current Test Cases

Phase 1 contains five embedded tests:

| Test | Expected makespan |
| --- | ---: |
| Single-lane corridor swap | `-1` |
| Four-way intersection | `5` |
| Parking bay | `7` |
| Sealed target chamber | `-1` |
| Simple parallel path | `4` |

Phase 2 currently runs the simple parallel path example. Both robots move east for four ticks, producing a makespan of `4`.

## Complexity Summary

Let `P` be the number of free cells and `T` the Phase 1 maximum search time. Each robot has at most five possible moves, so each joint state has at most 25 candidate successor pairs; this is a constant factor.

| Phase | Time complexity | Space complexity | Main reason |
| --- | --- | --- | --- |
| Phase 1 | `O(TP^2)` | `O(TP^2)` | Stores and processes joint states separately for every time layer up to `T` |
| Phase 2 | `O(V + E) = O(P^2)` | `O(P^2)` | At most `P(P - 1)` legal joint states and a constant number of outgoing moves per state |

Map indexing additionally takes `O(rows * columns)` time and space. Reconstructing a returned schedule takes time and temporary storage proportional to its makespan.

## Submission Checklist

The task sheets specify the following submission names, where `{X}` is the allocated group identifier.

### Phase 1

- `Phase1_Group{X}_Soln.java`
- `Phase1_Group{X}_Report.pdf` (maximum 6 pages, excluding the appendix)
- `Phase1_Group{X}_Test.zip`, containing the supplied tests and additional group-designed maps, including at least one impossible case

The Phase 1 report should cover the solution and data structures, complexity analysis, limitations, and possible improvements.

### Phase 2

- `Phase2_Group{X}_Soln.java`
- `Phase2_Group{X}_Report.pdf` (maximum 6 pages, excluding the cover page and appendix)

The Phase 2 report should explain the graph model, graph construction cost, search algorithm and optimality, time and space complexity, and comparison with Phase 1. The groupwork submission cover sheet should be used as the report cover page. Any optional research and design challenge must be submitted as a separate `Phase2_Group{X}_OptionalTask.pdf`.

The source files in this repository use the group identifier `L2_15`.

## Academic Integrity and AI Disclosure

The take-home task sheets permit substantive use of generative AI, but every group member remains responsible for understanding the complete solution. Any AI assistance must be fully disclosed in the report appendix, including the tool name, version, access date, and a precise description of how it contributed. The individual in-class tests prohibit AI use and assess understanding of the submitted group work.
