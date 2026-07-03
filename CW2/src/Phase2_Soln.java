import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Phase2_Soln {

    // Map basic information
    private int rows, cols, P;
    private int[][] cellToIndex; // (row, col) -> index
    private int[][] indexToCoord; // index -> [row, col]
    private int startA, startB, targetA, targetB;

    public int solve(String[] map) {
        // 1. Map encoding and indexing
        initializeIndexing(map);

        // 2. Initialize BFS helper data structures
        // visited[a][b] indicates whether state (robot A at a, robot B at b) has been visited
        boolean[][] visited = new boolean[P][P];

        // For backtracking the shortest path
        int[][] parentA = new int[P][P];
        int[][] parentB = new int[P][P];
        int[][] dist = new int[P][P];

        for (int a = 0; a < P; a++) {
            for (int b = 0; b < P; b++) {
                parentA[a][b] = -1;
                parentB[a][b] = -1;
            }
        }

        // BFS queue storing state pairs [a, b]
        Queue<int[]> queue = new LinkedList<>();

        // Initial state (S_A, S_B)
        queue.add(new int[]{startA, startB});
        visited[startA][startB] = true;
        dist[startA][startB] = 0;

        // 3. Start breadth-first search (BFS)
        while (!queue.isEmpty()) {
            int[] curr = queue.poll();
            int aPrev = curr[0];
            int bPrev = curr[1];

            // Check if target state (T_A, T_B) is reached
            if (aPrev == targetA && bPrev == targetB) {
                printOptimalSchedule(aPrev, bPrev, parentA, parentB, dist[aPrev][bPrev]);
                return dist[aPrev][bPrev];
            }

            // Dynamically generate successor states (edges in the state graph)
            List<Integer> nextA = computeSuccessors(aPrev);
            List<Integer> nextB = computeSuccessors(bPrev);

            for (int aNext : nextA) {
                for (int bNext : nextB) {
                    // Check if the edge is legal: no collision, no swapping positions
                    if (isLegalMove(aPrev, bPrev, aNext, bNext)) {
                        // If the neighbor state has not been visited
                        if (!visited[aNext][bNext]) {
                            visited[aNext][bNext] = true;
                            parentA[aNext][bNext] = aPrev;
                            parentB[aNext][bNext] = bPrev;
                            dist[aNext][bNext] = dist[aPrev][bPrev] + 1;
                            queue.add(new int[]{aNext, bNext});
                        }
                    }
                }
            }
        }

        return -1; // Queue empty and target not found => no solution
    }

    // ========= Helper methods reused from Phase 1 =========

    private void initializeIndexing(String[] map) {
        rows = map.length;
        cols = map[0].length();
        cellToIndex = new int[rows][cols];

        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                cellToIndex[i][j] = -1;
            }
        }

        List<int[]> freeCells = new ArrayList<>();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                char charAt = map[r].charAt(c);
                if (charAt != '#') { 
                    cellToIndex[r][c] = freeCells.size();
                    freeCells.add(new int[]{r, c});
                    switch (charAt) {
                        case 'A' -> startA = cellToIndex[r][c];
                        case 'B' -> startB = cellToIndex[r][c];
                        case 'a' -> targetA = cellToIndex[r][c];
                        case 'b' -> targetB = cellToIndex[r][c];
                    }
                }
            }
        }

        P = freeCells.size();
        indexToCoord = freeCells.toArray(new int[P][2]);
    }

    private List<Integer> computeSuccessors(int identifier) {
        List<Integer> successors = new ArrayList<>();
        int r = indexToCoord[identifier][0];
        int c = indexToCoord[identifier][1];
        
        // Wait, N, S, E, W
        int[][] directions = {{0, 0}, {-1, 0}, {1, 0}, {0, 1}, {0, -1}};
        for (int[] d : directions) {
            int nr = r + d[0];
            int nc = c + d[1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols && cellToIndex[nr][nc] != -1) {
                successors.add(cellToIndex[nr][nc]);
            }
        }
        return successors;
    }

    private boolean isLegalMove(int aPrev, int bPrev, int aNext, int bNext) {
        // Rule 1: cannot occupy the same cell
        if (aNext == bNext) return false;
        // Rule 2: cannot swap positions (exchange cells)
        if (aNext == bPrev && bNext == aPrev) return false;
        return true;
    }

    // ========= Path backtracking and printing =========

    private void printOptimalSchedule(int finalA, int finalB, int[][] parentA, int[][] parentB, int makespan) {
        // Because we need to print from t=0 to the target, backtrack in reverse using arrays/lists
        int[] pathA = new int[makespan + 1];
        int[] pathB = new int[makespan + 1];
        
        int currA = finalA;
        int currB = finalB;
        
        for (int t = makespan; t >= 0; t--) {
            pathA[t] = currA;
            pathB[t] = currB;
            int prevA = parentA[currA][currB];
            int prevB = parentB[currA][currB];
            currA = prevA;
            currB = prevB;
        }
        
        for (int t = 1; t <= makespan; t++) {
            String moveA = getMoveLabel(pathA[t - 1], pathA[t]);
            String moveB = getMoveLabel(pathB[t - 1], pathB[t]);
            System.out.println("Tick " + t + ": A=" + moveA + ", B=" + moveB);
        }
    }

    private String getMoveLabel(int from, int to) {
        if (from == to) return "WAIT";
        int[] fromCoord = indexToCoord[from];
        int[] toCoord = indexToCoord[to];
        if (toCoord[0] < fromCoord[0]) return "N";
        if (toCoord[0] > fromCoord[0]) return "S";
        if (toCoord[1] < fromCoord[1]) return "W";
        if (toCoord[1] > fromCoord[1]) return "E";
        return "UNKNOWN";
    }

    public static void main(String[] args) {
        Phase2_Soln solver = new Phase2_Soln();
        String[] map5 = {
            "#######",
            "#A...a#",
            "#B...b#",
            "#######"
        };
        int result = solver.solve(map5);
        System.out.println("Makespan: " + result);
    }
}
