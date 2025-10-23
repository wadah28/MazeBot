package de.soen.bot.maze;

import java.util.ArrayList;
import java.util.HashSet;

import de.soen.bot.Direction;
import de.soen.bot.Pos;

public class Maze {
    MazeCell[][] cells;
    int width;
    int height;

    public Maze(int w, int h) {
        this.cells = new MazeCell[w][h];
        this.width = w;
        this.height = h;
        var empty = new MazeCell.Unknown();
        for (int x = 0; x < w; x++)
            for (int y = 0; y < h; y++)
                this.cells[x][y] = empty;
        var wall = new Wall();

        if (w == 0 || h == 0)
            return;
        for (int x = 0; x < w; x++) {
            this.cells[x][0] = wall;
            this.cells[x][h - 1] = wall;
        }
        for (int y = 0; y < h; y++) {
            this.cells[0][y] = wall;
            this.cells[w - 1][y] = wall;
        }
    }

    public void set(int x, int y, CellStatus cell) {
        this.cells[x][y] = (MazeCell) cell;
    }

    public void set(Pos pos, CellStatus cell) {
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
                    case MazeCell.Unknown() -> {
                        yield '?';
                    }
                    case Floor() -> {
                        yield ' ';
                    }
                    case Wall() -> {
                        yield '#';
                    }
                    case Finish(int playerId) -> {
                        yield Integer.toString(playerId).charAt(0);
                    }
                };
                sb.append(cell);
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public record Solution(boolean isFinish, Direction[] path) implements Comparable<Solution> {
        @Override
        public int compareTo(Solution o) {
            if (this.isFinish && !o.isFinish)
                return -1;
            if (!this.isFinish && o.isFinish)
                return 1;
            return this.path.length - o.path.length;
        }
    }

    class PathSearcher {
        ArrayList<Direction> path = new ArrayList<Direction>();
        HashSet<Pos> visited = new HashSet<Pos>();
        ArrayList<Solution> solutions = new ArrayList<Solution>();
        int player;

        public PathSearcher(int player) {
            this.player = player;
        }

        boolean go(Pos pos) {
            var cell = get(pos);

            switch (cell) {
                case MazeCell.Unknown() -> {
                    solutions.add(new Solution(false, path.subList(0, path.size() - 1).toArray(Direction[]::new)));
                    return true;
                }
                case Finish(int playerId) -> {
                    if (playerId == this.player) {
                        solutions.add(new Solution(true, path.toArray(Direction[]::new)));
                        return true;
                    }
                }
                case Floor() -> {
                }
                case Wall() -> {
                    return false;
                }
            }

            var neighbours = new Direction[] {
                    Direction.North,
                    Direction.East,
                    Direction.South,
                    Direction.West,
            };
            visited.add(pos);
            var foundOne = false;
            for (var dir : neighbours) {
                var neighbour = pos.addDirection(dir);

                if (get(neighbour) instanceof Wall || visited.contains(neighbour)) {
                    continue;
                }
                path.add(dir);
                if (go(neighbour)) {
                    foundOne = true;
                }
                path.removeLast();
            }
            visited.remove(pos);
            return foundOne;
        }
    }

    public ArrayList<Solution> pathsToFinishOrUnknown(int player, Pos pos) {
        var cell = this.get(pos);
        if (cell instanceof Wall || cell instanceof MazeCell.Unknown)
            return new ArrayList<Solution>();

        var pathSearcher = new PathSearcher(player);
        if (pathSearcher.go(pos)) {
            return pathSearcher.solutions;
        }
        return pathSearcher.solutions;
    }
}
