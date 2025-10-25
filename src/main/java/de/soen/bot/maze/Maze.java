package de.soen.bot.maze;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import de.soen.bot.Direction;
import de.soen.bot.Pos;

public class Maze {
    private MazeCell[][] cells;
    private int width;
    private int height;

    public Maze(int width, int height) {
        this.cells = new MazeCell[width][height];
        this.width = width;
        this.height = height;

        // Initialize all cells to the Unknown cell.
        var empty = new MazeCell.Unknown();
        for (int x = 0; x < width; x++)
            for (int y = 0; y < height; y++)
                this.cells[x][y] = empty;
        

        // Turn all edges into Wall cells.
        var wall = new Wall();

        if (width == 0 || height == 0)
            return;
        
        for (int x = 0; x < width; x++) {
            this.cells[x][0] = wall; // top wall
            this.cells[x][height - 1] = wall; // bottom wall
        }
        for (int y = 0; y < height; y++) {
            this.cells[0][y] = wall; // left wall
            this.cells[width - 1][y] = wall; // right wall
        }
    }

    public void set(int x, int y, Cell cell) {
        this.cells[x][y] = (MazeCell) cell;
    }

    public void set(Pos pos, Cell cell) {
        this.set(pos.x(), pos.y(), cell);
    }

    public MazeCell get(int x, int y) {
        return this.cells[x][y];
    }

    public MazeCell get(Pos pos) {
        return this.cells[pos.x()][pos.y()];
    }

    public String toString() {
        var sb = new StringBuilder();
        for (int y = 0; y < this.height; y++) {
            for (int x = 0; x < this.width; x++) {
                char cell = switch (this.cells[x][y]) {
                    case MazeCell.Unknown() -> '?';
                    case Floor() -> ' ';
                    case Wall() -> '#';
                    case Finish(int playerId) -> Integer.toString(playerId).charAt(0);
                };
                sb.append(cell);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public record Solution(boolean isFinish, Direction[] path) implements Comparable<Solution> {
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
            return this.path.length - other.path.length;
        }
    }

    private class PathSearcher {
        ArrayList<Solution> solutions = new ArrayList<Solution>();
        
        private ArrayList<Direction> path = new ArrayList<Direction>();
        private HashSet<Pos> visited = new HashSet<Pos>();
        private int player;

        public PathSearcher(int player) {
            this.player = player;
        }

        private void addSolution(boolean endsAtFinish) {
            List<Direction> path = this.path;
            if (!endsAtFinish) {
                // If instead of leading to a Finish cell, this plan leads to an Unknown cell,
                // then do not include the last direction. Because the Unknown cell might turn
                // out to be a Wall, which the bot cannot enter.
                path = path.subList(0, this.path.size() - 1);
            }
            this.solutions.add(new Solution(endsAtFinish, path.toArray(Direction[]::new)));
        }

        /**
         * Search for a path from a position.
         * @param pos The position to start search from.
         * @return Whether at least one path was found.
         */
        boolean searchFromPos(Pos pos) {
            var cell = get(pos);

            switch (cell) {
                case MazeCell.Unknown() -> {
                    addSolution(false);
                    return true;
                }
                case Finish(int playerId) -> {
                    if (playerId == this.player) {
                        addSolution(true);
                        return true;
                    }
                }
                case Floor() -> {}
                case Wall() -> {
                    return false;
                }
            }

            // Mark this position as visited to avoid searching from here again.
            visited.add(pos);

            var foundAtLeastOneSolution = false;
            for (var dir : Direction.all) {
                // The neighbouring cell in this direction.
                var neighbour = pos.addDirection(dir);

                if (get(neighbour) instanceof Wall) {
                    // This neighbouring cell is a wall.
                    continue;
                }

                if (visited.contains(neighbour)) {
                    // If a path through this pos was already tried, to not try again.
                    continue;
                }
                // Add the direction of this neighbour to the current path.
                path.add(dir);

                // Recursively keep searching from here on.
                if (searchFromPos(neighbour)) {
                    foundAtLeastOneSolution = true;
                }

                path.removeLast(); // backtrack
            }

            visited.remove(pos); // backtrack
            return foundAtLeastOneSolution;
        }
    }

    /**
     * Find all paths to the Finish cell of `player` or an Unknown cell.
     * @param player Whose finish to look for.
     * @param pos The current position of the bot to start searching from.
     * @return All solutions (paths) found.
     */
    public ArrayList<Solution> pathsToFinishOrUnknown(int player, Pos pos) {
        var cell = get(pos);
        if (cell instanceof Wall || cell instanceof MazeCell.Unknown)
            return new ArrayList<Solution>();

        var pathSearcher = new PathSearcher(player);
        pathSearcher.searchFromPos(pos);
        return pathSearcher.solutions;
    }
}
