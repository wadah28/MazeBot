package de.soen.bot.maze;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.stream.Stream;
import java.util.Arrays;

import de.soen.bot.Direction;
import de.soen.bot.Pos;

public class Maze {
    private Cell[][] cells;
    private int width;
    private int height;

    public Maze(int width, int height) {
        this.cells = new Cell[width][height];
        this.width = width;
        this.height = height;

        // Initialize all cells to the Unknown cell.
        var empty = new Unknown();
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                this.cells[x][y] = empty;
    }

    public void set(int x, int y, Cell cell) {
        this.cells[x][y] = cell;
    }

    public void set(Pos pos, Cell cell) {
        this.set(pos.x(), pos.y(), cell);
    }

    public Cell get(int x, int y) {
        return this.cells[x][y];
    }

    public Cell get(Pos pos) {
        return this.cells[pos.x()][pos.y()];
    }

    public String toString() {
        var sb = new StringBuilder();
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                char cell = switch (this.cells[x][y]) {
                    case Unknown() -> '?';
                    case Floor() -> ' ';
                    case Wall() -> '#';
                    case Finish finish -> Integer.toString(finish.playerId()).charAt(0);
                    case Form form -> 'F';
                };
                sb.append(cell);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public record Solution(boolean isFinish, List<Pos> path) implements Comparable<Solution> {
        // Compare solutions, such that the best solution is the smallest one.
        @Override
        public int compareTo(Solution other) {
            // If this is a finishing solution but `other` is not, this is smaller than `other`.
            if (this.isFinish && !other.isFinish)
                return -1;
            
            // If this is not a finishing solution but `other` is, this is bigger than `other`.
            if (!this.isFinish && other.isFinish)
                return 1;
            
            // Neither this nor `other` is a finishing solution, compare based on path length.
            return this.path.size() - other.path.size();
        }
    }

    /**
     * Test whether a position is within the bounds of the Maze.
     * @param pos The position to test.
     * @return true if the position is within the Maze.
     */
    public boolean isWithinMaze(Pos pos) {
        return pos.x() >= 0 && pos.x() < width && pos.y() > 0 && pos.y() < height;
    }

    public Pos neighbourInDirection(Pos pos, Direction dir) {
        var neighbour = pos.addDirection(dir);
        return new Pos((neighbour.x() + width) % width, (neighbour.y() + height) % height);
    }

    /**
     * Find all surrounding positions of `p` that a bot can walk to.
     * @param p The position whose neighbours to return.
     * @return The position of all neighbouring cells which can be traversed.
     */
    private Stream<Pos> getTraversableNeighbours(Pos p) {
        return Arrays.stream(Direction.all)
            .map(dir -> neighbourInDirection(p, dir))
            .filter(neighbour -> get(neighbour).canTraverse());
    }

    /**
     * The Dijkstra's algorithm below needs a queue of positions with an associated costs.
     */
    private record QueueItem(Pos pos, int cost) implements Comparable<QueueItem> {
        // The PriorityQueue needs its elements to be Comparable.
        // Small elements have a higher priority. Positions with a low cost have a higher priority.
        @Override
        public int compareTo(QueueItem o) {
            return Integer.compare(this.cost, o.cost);
        }
    }

    /**
     * This method implements Dijkstra's path-finding algorithm.
     * It calculates the shortest path from a starting point to all other (reachable) points.
     * 
     * <p>
     * Dijkstra's algorithm is meant to search a graph, the Maze can be treated as a graph.
     * Every Pos is a vertex and the edges of a vertex are calculated using `getTraversableNeighbours(pos)`.
     * </p>
     * 
     * See: "https://en.wikipedia.org/wiki/Dijkstra's_algorithm#Pseudocode"
     * 
     * @param src The position from which to calculate shortest paths to all other points.
     * @return A map of predecessors. For every position, this map contains the previous position along the path from `src`.
     */
    private HashMap<Pos, Pos> findShortestDistance(Pos src) {
        // Avoid recalculating the distance to a position, by marking it as `visited`.
        HashSet<Pos> visited = new HashSet<>();

        // This map stores the currently known shortest distance from `src` to a position.
        HashMap<Pos, Integer> distances = new HashMap<>();

        // This map stores the predecessors of every position.
        // To find the shortest path from the src to any particular position, 
        // you can start at the destination and walk backwards. The function `pathTo` implements this.
        //
        // For Example:
        // Given a maze like this:
        //   0    5  8          
        //  0########          S is the starting point `src`  
        //   #>S<<#v#          
        //   #^##^<<#          Every position points to the neighbour which is next-closest to the S.
        //   #^<<^#^#          After the algorithm has run, the map contains one entry for every arrow:
        //   ########            Pos(1, 1): Pos(2, 1) // Left of the S
        //  5                    Pos(1, 2): Pos(1, 1)
        //                       Pos(1, 3): Pos(1, 2)
        //                       Pos(2, 3): Pos(1, 3)
        //                       Pos(3, 1): Pos(2, 1) // Right of the S
        //                       ...
        //                       And so on
        HashMap<Pos, Pos> predecessors = new HashMap<>();

        // The queue of positions to explore next. This queue is ordered according to the distance of that position.
        // Positions with a low distance get explored first.
        PriorityQueue<QueueItem> queue = new PriorityQueue<>();
        
        // The distance from the starting point to itself is always zero.
        distances.put(src, 0);

        // Start by exploring from the starting point.
        queue.add(new QueueItem(src, 0));

        // While there are positions yet to be explored.
        while (!queue.isEmpty()) {
            // Take position with the lowest distance out of the queue.
            var item = queue.remove();

            if (visited.contains(item.pos)) {
                // The shortest path to this position has already been calculated.
                continue;
            }
            
            // Avoid calculating the path to this position again by marking it as visited.
            visited.add(item.pos);

            int distanceToHere = distances.get(item.pos);

            // Look at all neighbouring positions,
            getTraversableNeighbours(item.pos)
                // that have not yet been visited.
                .filter(neighbour -> !visited.contains(neighbour))
                .forEach(neighbour -> {
                    // All movements between cells in the maze take a single turn.
                    final int DISTANCE_BETWEEN_CELLS = 1;
                    
                    // The distance to this neighbour if we came from here (item.pos), as opposed to from somewhere else.
                    int alternativeDistance = distanceToHere + DISTANCE_BETWEEN_CELLS;

                    // The currently known shortest distance to this neighbour.
                    int neighbourDistance = distances.getOrDefault(neighbour, Integer.MAX_VALUE);

                    if (alternativeDistance < neighbourDistance) {
                        // A better path to this neighbour was found.

                        // Update the currently known distance.
                        distances.put(neighbour, alternativeDistance);

                        // Update the predecessor map.
                        // A path to this neighbour now goes through here (item.pos).
                        predecessors.put(neighbour, item.pos);

                        // Because the distance to this neighbour has changed, 
                        // recalculate paths starting from the neighbour.
                        queue.add(new QueueItem(neighbour, alternativeDistance));
                    }
                });
        }
        return predecessors;
    }

    /**
     * Extract the path to a particular position from the map of predecessor.
     * @param predecessors The map of predecessors (output of findShortestDistance above)
     * @param pos The position to which to extract the path to.
     * @return The path from the starting position to `pos`, it contains `pos` but not the starting position.
     *   If no path could be found, pathTo returns null.
     */
    private static List<Pos> pathTo(HashMap<Pos, Pos> predecessors, Pos pos) {
        if (predecessors.get(pos) == null) return null;

        var path = new ArrayList<Pos>();
        for (; pos != null; pos = predecessors.getOrDefault(pos, null)) {
            path.add(pos);
        }

        // The starting point is uninteresting, it does not need to be a part of the path.
        path.removeLast();

        // The path was constructed from back to front (walking towards the starting point).
        return path.reversed();
    }

    /**
     * Find all paths to the Finish cell of `player` or an Unknown cell.
     * @param player Whose finish to look for.
     * @param pos The current position of the bot to start searching from.
     * @return All solutions (paths) found.
     */
    public List<Solution> pathsToFinishOrUnknown(int player, Pos pos) {
        var predecessors = findShortestDistance(pos);
        
        var solutions = new ArrayList<Solution>();
        
        // Gather a set of interesting points, which are worth mapping a path to.
        HashSet<Pos> interesting = new HashSet<>();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                var p = new Pos(x, y);
                var cell = get(p);
                boolean isInteresting = switch (cell) {
                    // The finish is certainly interesting!
                    case Finish finish -> { yield true; }

                    // If a Floor cell is next to an Unknown cell, then it is interesting.
                    case Floor() -> {
                        for (var dir : Direction.all) {
                            var neighbour = neighbourInDirection(p, dir);
                            if (get(neighbour) instanceof Unknown) yield true;
                        }
                        yield false;
                    }

                    // Uninteresting:
                    case Unknown() -> { yield false; }
                    case Wall() -> { yield false; }
                    case  Form form -> {yield true; }
                };
                if (isInteresting) {
                    interesting.add(p);
                }
            }
        }

        for (var interestingPoint : interesting) {
            // Find the shortest path to this point of interest.
            var path = pathTo(predecessors, interestingPoint);
            
            // No path could be found.
            if (path == null) continue;

            // The path is empty, which means the bot is already right beside this point of interest.
            if (path.isEmpty()) continue;

            var cell = get(interestingPoint);
            var isFinish = (cell instanceof Finish finish && finish.playerId() == player);

            solutions.add(new Solution(isFinish, path));
        }
        return solutions;
    }
}
