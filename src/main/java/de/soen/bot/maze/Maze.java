package de.soen.bot.maze;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.PriorityQueue;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.Arrays;
import java.util.Set;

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

    private void set(int x, int y, Cell cell) {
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

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    public String toString() {
        return toString(null);
    }

    public String toString(Integer playerFilter) {
        var sb = new StringBuilder();
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                char cell = switch (this.cells[x][y]) {
                    case Unknown unknown -> '?';
                    case UnknownWalkableCell unknownWalkable -> '.';
                    case Floor floor -> ' ';
                    case Wall wall -> '#';
                    case Finish finish -> Integer.toString(finish.playerId()).charAt(0);
                    case Sheet sheet -> '=';
                    case Form form -> {
                        var c = (char)(((int) 'A') + (form.formId() - 1));
                        if (playerFilter == null) yield c;
                        if (form.playerId() == playerFilter) yield c;
                        yield ' ';
                    }
                };
                sb.append(cell);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public class Path extends ArrayList<Pos> {
        public Path(List<Pos> positions) {
            for (var pos : positions)
                add(pos);
        }

        public Cell endCell() {
            return Maze.this.get(this.getLast());
        }
    }

    /***
     * um negative werte zu verhindern wenn keine Wall am Kante der Labyrinth gibt springt er auf gleich x/y achse in umgekehrte Richtung
     * @param pos akteulle pos  oder eingegeben pos meistns getcurrentPos()
     * @param dir die Richtung
     * @return
     */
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
     * @param positionsToAvoid A set of positions which should be avoided. A path through these positions is considered more costly/longer.
     * @return A map of predecessors. For every position, this map contains the previous position along the path from `src`.
     */
    private HashMap<Pos, Pos> findShortestDistance(Pos src, Set<Pos> positionsToAvoid) {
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
                    int distance = positionsToAvoid.contains(neighbour) ? 10 : 1;
                    
                    // The distance to this neighbour if we came from here (item.pos), as opposed to from somewhere else.
                    int alternativeDistance = distanceToHere + distance;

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
    private Path pathTo(HashMap<Pos, Pos> predecessors, Pos pos) {
        if (predecessors.get(pos) == null) return null;

        var path = new ArrayList<Pos>();
        for (; pos != null; pos = predecessors.getOrDefault(pos, null)) {
            path.add(pos);
        }

        // The starting point is uninteresting, it does not need to be a part of the path.
        path.removeLast();

        // The path was constructed from back to front (walking towards the starting point).
        return new Path(path.reversed());
    }

    /**
     * Find all paths to the cells which are interesting.
     * 
     * @param pos The current position of the bot to start searching from.
     * @param shouldAvoid A predicate, whether a particular position should be avoided.
     * @return All solutions (paths) found.
     */
    public List<Path> findPaths(Pos pos, Predicate<Pos> isInteresting, Predicate<Pos> shouldAvoid) {
        // Gather a set of interesting points, which are worth mapping a path to.
        HashSet<Pos> interesting = new HashSet<>();

        // Gather a set of points to avoid, stepping onto these is considered more costly.
        HashSet<Pos> positionsToAvoid = new HashSet<>();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                var p = new Pos(x, y);
                if (isInteresting.test(p)) {
                    interesting.add(p);
                }
                if (shouldAvoid.test(p)) {
                    positionsToAvoid.add(p);
                }
            }
        }

        var predecessors = findShortestDistance(pos, positionsToAvoid);

        var paths = new ArrayList<Path>();

        for (var interestingPoint : interesting) {
            // Find the shortest path to this point of interest.
            var path = pathTo(predecessors, interestingPoint);

            // No path could be found.
            if (path == null) continue;

            // The path is empty, which means the bot is already right beside this point of interest.
            if (path.isEmpty()) continue;

            paths.add(path);
        }
        return paths;
    }
}
