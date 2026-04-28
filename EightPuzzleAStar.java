import java.util.*;

class Node {
    int[][] state;
    Node parent;
    int g; // cost so far
    int h; // heuristic
    int f; // total cost
    String move;

    public Node(int[][] state, Node parent, int g, int h, String move) {
        this.state = state;
        this.parent = parent;
        this.g = g;
        this.h = h;
        this.f = g + h;
        this.move = move;
    }
}

public class EightPuzzleAStar {

    static int[][] goal = {
        {1,2,3},
        {4,5,6},
        {7,8,0}
    };

    // Choose heuristic: true = Manhattan, false = Misplaced
    static boolean useManhattan = true;

    public static void main(String[] args) {

        int[][] start = {
            {1,2,3},
            {4,0,6},
            {7,5,8}
        };

        solve(start);
    }

    static void solve(int[][] start) {
        PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
        Set<String> closed = new HashSet<>();

        Node startNode = new Node(start, null, 0, heuristic(start), "Start");
        open.add(startNode);

        while (!open.isEmpty()) {

            Node current = open.poll();

            System.out.println("\nCurrent Node (f=" + current.f + ", g=" + current.g + ", h=" + current.h + ")");
            printState(current.state);

            if (isGoal(current.state)) {
                System.out.println("\n✅ Goal Reached!");
                printSolution(current);
                return;
            }

            closed.add(stateToString(current.state));

            for (Node neighbor : getNeighbors(current)) {

                if (closed.contains(stateToString(neighbor.state))) continue;

                open.add(neighbor);
            }

            printOpenList(open);
            printClosedList(closed);
        }
    }

    // Generate neighbors
    static List<Node> getNeighbors(Node node) {
        List<Node> neighbors = new ArrayList<>();

        int x = 0, y = 0;

        // Find blank (0)
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (node.state[i][j] == 0) {
                    x = i;
                    y = j;
                }

        int[][] directions = {
            {-1,0}, {1,0}, {0,-1}, {0,1}
        };

        String[] moves = {"Up", "Down", "Left", "Right"};

        for (int i = 0; i < 4; i++) {
            int nx = x + directions[i][0];
            int ny = y + directions[i][1];

            if (nx >= 0 && ny >= 0 && nx < 3 && ny < 3) {

                int[][] newState = copy(node.state);

                // swap
                newState[x][y] = newState[nx][ny];
                newState[nx][ny] = 0;

                int g = node.g + 1;
                int h = heuristic(newState);

                neighbors.add(new Node(newState, node, g, h, moves[i]));
            }
        }

        return neighbors;
    }

    // Heuristic function
    static int heuristic(int[][] state) {
        return useManhattan ? manhattan(state) : misplaced(state);
    }

    // Misplaced Tiles
    static int misplaced(int[][] state) {
        int count = 0;
        for (int i = 0; i < 3; i++)
            for (int j = 0; j < 3; j++)
                if (state[i][j] != 0 && state[i][j] != goal[i][j])
                    count++;
        return count;
    }

    // Manhattan Distance
    static int manhattan(int[][] state) {
        int dist = 0;

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {

                int value = state[i][j];

                if (value != 0) {
                    int goalX = (value - 1) / 3;
                    int goalY = (value - 1) % 3;

                    dist += Math.abs(i - goalX) + Math.abs(j - goalY);
                }
            }
        }

        return dist;
    }

    // Goal check
    static boolean isGoal(int[][] state) {
        return Arrays.deepEquals(state, goal);
    }

    // Print solution path
    static void printSolution(Node node) {
        List<Node> path = new ArrayList<>();

        while (node != null) {
            path.add(node);
            node = node.parent;
        }

        Collections.reverse(path);

        System.out.println("\n🔹 Solution Path:");
        for (Node n : path) {
            System.out.println("Move: " + n.move + " | g=" + n.g + " h=" + n.h + " f=" + n.f);
            printState(n.state);
        }
    }

    static void printState(int[][] state) {
        for (int[] row : state) {
            for (int val : row)
                System.out.print(val + " ");
            System.out.println();
        }
        System.out.println();
    }

    static int[][] copy(int[][] state) {
        int[][] newState = new int[3][3];
        for (int i = 0; i < 3; i++)
            newState[i] = state[i].clone();
        return newState;
    }

    static String stateToString(int[][] state) {
        StringBuilder sb = new StringBuilder();
        for (int[] row : state)
            for (int val : row)
                sb.append(val);
        return sb.toString();
    }

    static void printOpenList(PriorityQueue<Node> open) {
        System.out.println("\nOpen List:");
        for (Node n : open) {
            System.out.println("f=" + n.f + " g=" + n.g + " h=" + n.h);
            printState(n.state);
        }
    }

    static void printClosedList(Set<String> closed) {
        System.out.println("\nClosed List:");
        for (String s : closed)
            System.out.println(s);
    }
}