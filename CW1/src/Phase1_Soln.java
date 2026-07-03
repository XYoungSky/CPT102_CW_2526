import java.util.ArrayList;
import java.util.List;

public class Phase1_Soln {

    // Basic map information
    private int rows, cols, P;
    private int[][] cellToIndex; // (row, col) -> index
    private int[][] indexToCoord; // index -> [row, col]
    
    private int startA, startB, targetA, targetB;

    public int solve(String[] map, int T) {
        // 1. Map encoding and indexing
        initializeIndexing(map);

        // 2. Initialize reachability array
        // Third step. The key step: computing reachable states
        // reachable[t][a][b] indicates whether at time t, robot A at cell a and robot B at cell b is feasible
        boolean[][][] reachable = new boolean[T + 1][P][P];
        int[][][] parentA = new int[T + 1][P][P];
        int[][][] parentB = new int[T + 1][P][P];

        for (int t = 0; t <= T; t++) {
            for (int a = 0; a < P; a++) {
                for (int b = 0; b < P; b++) {
                    parentA[t][a][b] = -1;
                    parentB[t][a][b] = -1;
                }
            }
        }

        // Initial state (t=0)
        reachable[0][startA][startB] = true;

        // 3. Iteratively compute reachable states at each time step
        for (int t = 1; t <= T; t++) {
            for (int aPrev = 0; aPrev < P; aPrev++) {
                for (int bPrev = 0; bPrev < P; bPrev++) {
                    // If this state was reachable at the previous time step
                    if (reachable[t - 1][aPrev][bPrev]) {
                        List<Integer> nextA = computeSuccessors(aPrev);
                        List<Integer> nextB = computeSuccessors(bPrev);

                        for (int aNext : nextA) {
                            for (int bNext : nextB) {
                                // 4. Check whether this action pair is legal
                                if (isLegalMove(aPrev, bPrev, aNext, bNext)) {
                                    // Optional task
                                    if (!reachable[t][aNext][bNext]) {
                                        parentA[t][aNext][bNext] = aPrev;
                                        parentB[t][aNext][bNext] = bPrev;
                                    }
                                    reachable[t][aNext][bNext] = true;
                                }
                            }
                        }
                    }
                }
            }

            // Check whether the goal is reached
            if (reachable[t][targetA][targetB]) {
                printSchedule(t, targetA, targetB, parentA, parentB);
                return t;
            }
        }

        return -1; // No solution found within time limit T
    }

    // Write this First. Free cell indexing
    // Initialize indexing: map free cells (. A B a b) to IDs 0...P-1
    private void initializeIndexing(String[] map) {
        rows = map.length;
        cols = map[0].length();
        cellToIndex = new int[rows][cols];
        
        // Initialize as -1 first to represent walls
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) cellToIndex[i][j] = -1;
        }

        List<int[]> freeCells = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char charAt = map[r].charAt(c);
                if (charAt != '#') { // Any non-wall cell is a free cell
                    cellToIndex[r][c] = freeCells.size();   // size acts as Index
                    freeCells.add(new int[]{r, c});     // Add the location of the free cell to ArrayList
                    
                    switch (charAt) {
                        // set the special location, save the index of free cell
                        case 'A' -> startA = cellToIndex[r][c];
                        case 'B' -> startB = cellToIndex[r][c];
                        case 'a' -> targetA = cellToIndex[r][c];
                        case 'b' -> targetB = cellToIndex[r][c];
                        default -> {
                        }
                    }
                }
            }
        }
        P = freeCells.size();
        indexToCoord = freeCells.toArray(new int[P][2]);    // indexToCoord[i][0] -> row of i
    }

    // Second Step. Move computation
    // Compute all cells reachable from the given cell in one step (including wait)
    // id -> coord -> ids
    private List<Integer> computeSuccessors(int identifier) {
        List<Integer> successors = new ArrayList<>();

        // get the location of given index
        int r = indexToCoord[identifier][0];
        int c = indexToCoord[identifier][1];

        // Five possible moves: North N, South S, East E, West W, and Wait
        // Wait, N, S, E, W
        int[][] directions = {{0,0}, {-1,0}, {1,0}, {0,1}, {0,-1}};
        for (int[] d : directions) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && cellToIndex[nr][nc] != -1) {
                successors.add(cellToIndex[nr][nc]);
            }
        }
        // returns the list of identifiers of free cells that can be reached from the cell indexed by the given identifier
        return successors;
    }
    
    // Check whether moves of robots A and B are legal
    private boolean isLegalMove(int aPrev, int bPrev, int aNext, int bNext) {
        // Rule 1: cannot enter the same cell
        if (aNext == bNext) return false;
        // Rule 2: cannot swap positions (exchange cells)
        if (aNext == bPrev && bNext == aPrev) return false;
        return true;
    }

    // Optional task
    private void printSchedule(int t, int currA, int currB, int[][][] parentA, int[][][] parentB) {
        if (t == 0) {
            return;
        }

        int prevA = parentA[t][currA][currB];
        int prevB = parentB[t][currA][currB];

        printSchedule(t - 1, prevA, prevB, parentA, parentB);

        String moveA = getMoveLabel(prevA, currA);
        String moveB = getMoveLabel(prevB, currB);
        System.out.println("tick " + t + ": A=" + moveA + ", B=" + moveB + ".");
    }

    private String getMoveLabel(int from, int to) {
        if (from == to) {
            return "STAY";
        }

        int[] fromCoord = indexToCoord[from];
        int[] toCoord = indexToCoord[to];

        if (toCoord[0] < fromCoord[0]) {
            return "N";
        }
        if (toCoord[0] > fromCoord[0]) {
            return "S";
        }
        if (toCoord[1] < fromCoord[1]) {
            return "W";
        }
        if (toCoord[1] > fromCoord[1]) {
            return "E";
        }

        return "UNKNOWN";
    }

    /**
     * Helper method: run a single test and print the result
     */
    private static void runTest(String testName, Phase1_Soln solver, String[] map, int T, int expected) {
        System.out.println("Test case: " + testName);
        long startTime = System.currentTimeMillis();

        int result = solver.solve(map, T); // Call your solution

        long endTime = System.currentTimeMillis();

        if (result == expected) {
            System.out.println("[PASS] Result: " + result + " (Time: " + (endTime - startTime) + "ms)");
        } else {
            System.err.println("[FAIL] Expected: " + expected + ", but got: " + result);
        }
        System.out.println("--------------------------------------------");
    }

    public static void main(String[] args) {
        Phase1_Soln solver = new Phase1_Soln();

        System.out.println("======\n");

        // --- 1: Single-lane corridor swap ---
        // Expected: -1 (robots must swap in the corridor, which is illegal)
        String[] map1 = {
                "#########",
                "#bA...Ba#",
                "#########"
        };
        runTest("1. Single-lane corridor swap", solver, map1, 10, -1);

        // --- 2: Four-way intersection ---
        // Expected: 5 (one robot must wait at the intersection)
        String[] map2 = {
                "#######",
                "###a###",
                "###.###",
                "#A...B#",
                "###.###",
                "###b###",
                "#######"
        };
        runTest("2. Four-way intersection", solver, map2, 10, 5);

        // --- 3: Parking bay ---
        // Expected: 7 (use the side bay to yield)
        String[] map3 = {
                "#########",
                "#bA...Ba#",
                "####.####",
                "#########"
        };
        runTest("3. Parking bay", solver, map3, 15, 7);

        // --- 4: Sealed target chamber (Impossible) ---
        // Expected: -1 (target a is unreachable)
        String[] map4 = {
                "#########",
                "#A..#.a.#",
                "#.#####.#",
                "#B...b#.#",
                "#########"
        };
        runTest("4. Sealed target chamber", solver, map4, 10, -1);

        // --- 5: Simple Parallel (basic logic validation) ---
        // Expected: 4 (both robots move independently and arrive in 4 steps)
        String[] map5 = {
                "#######",
                "#A...a#",
                "#B...b#",
                "#######"
        };
        runTest("5. Simple Parallel Path", solver, map5, 10, 4);

        System.out.println("=== All tests finished ===");
    }
}