import java.text.ParseException;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;

record Wall() implements CellStatus, MazeCell {
    public String toString() {
        return "Wall";
    }
}

record Floor() implements CellStatus, MazeCell {
    public String toString() {
        return "Floor";
    }
}

record Finish(int playerId) implements CellStatus, MazeCell {
}

sealed interface CellStatus permits Wall, Floor, Finish {
    public static CellStatus read(Scanner in) throws ParseException {
        String line = in.nextLine();
        if (line.equals("WALL"))
            return new Wall();
        if (line.equals("FLOOR"))
            return new Floor();
        if (line.startsWith("FINISH ")) {
            var splits = line.split(" ");
            var playerId = Integer.parseInt(splits[1]);
            return new Finish(playerId);
        }
        throw new ParseException(line, 0);
    }
}

record Neighbours<T>(T north, T east, T south, T west) {
    public T get(Direction dir) {
        return switch (dir) {
            case North() -> north;
            case East() -> east;
            case South() -> south;
            case West() -> west;
        };
    }
}

record Input(String lastActionResult, CellStatus currentCell, Neighbours<CellStatus> neighbourCells) {
    public static Input read(Scanner in) throws ParseException {
        var lastActionResult = in.nextLine();
        var cellStatusCurrent = CellStatus.read(in);
        var cellStatusNorth = CellStatus.read(in);
        var cellStatusEast = CellStatus.read(in);
        var cellStatusSouth = CellStatus.read(in);
        var cellStatusWest = CellStatus.read(in);
        return new Input(lastActionResult, cellStatusCurrent,
                new Neighbours<CellStatus>(cellStatusNorth, cellStatusEast, cellStatusSouth, cellStatusWest));
    }
}

record InitialInput(int mazeSizeX, int mazeSizeY, int level, int playerId, Pos initialPos) {
    public static InitialInput read(Scanner in) {
        int sizeX = in.nextInt();
        int sizeY = in.nextInt();
        int level = in.nextInt();

        int playerId = in.nextInt();
        int x = in.nextInt();
        int y = in.nextInt();
        in.nextLine();

        return new InitialInput(sizeX, sizeY, level, playerId, new Pos(x, y));
    }
}

record Unknown() implements MazeCell {
}

sealed interface MazeCell permits Unknown, Floor, Wall, Finish {
}

record Pos(int x, int y) {
    public Pos addDirection(Direction dir) {
        return switch (dir) {
            case North() -> new Pos(x, y - 1);
            case East() -> new Pos(x + 1, y);
            case South() -> new Pos(x, y + 1);
            case West() -> new Pos(x - 1, y);
        };
    }
}

record North() implements Direction {
    public String toString() {
        return "North";
    }
}

record East() implements Direction {
    public String toString() {
        return "East";
    }
}

record South() implements Direction {
    public String toString() {
        return "South";
    }
}

record West() implements Direction {
    public String toString() {
        return "West";
    }
}

sealed interface Direction permits North, East, South, West {
    public static Direction North = new North();
    public static Direction East = new East();
    public static Direction South = new South();
    public static Direction West = new West();

    public static Direction[] all = new Direction[] {
            South, East, North, West,
    };
}

class Maze {
    MazeCell[][] cells;
    int width;
    int height;

    public Maze(int w, int h) {
        this.cells = new MazeCell[w][h];
        this.width = w;
        this.height = h;
        var empty = new Unknown();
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
                    case Unknown() -> {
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

    record Solution(boolean isFinish, Direction[] path) implements Comparable<Solution> {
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
                case Unknown() -> {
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
        if (cell instanceof Wall || cell instanceof Unknown)
            return new ArrayList<Solution>();

        var pathSearcher = new PathSearcher(player);
        if (pathSearcher.go(pos)) {
            return pathSearcher.solutions;
        }
        return pathSearcher.solutions;
    }
}

record FollowingPlan(ArrayList<Direction> plan) implements BotState {
    @Override
    public BotState step(Maze maze, Bot bot, Input input) {
        if (plan.isEmpty())
            return new VisitingNeighbours().step(maze, bot, input);

        var direction = plan.removeFirst();
        bot.go(direction);
        return plan.isEmpty() ? new VisitingNeighbours() : new FollowingPlan(plan);
    }
}

record VisitingNeighbours() implements BotState {
    @Override
    public BotState step(Maze maze, Bot bot, Input input) {
        switch (input.currentCell()) {
            case Finish(int id) -> {
                if (id == bot.playerId) {
                    System.out.println("finish");
                    return new FinishedState();
                }
            }
            default -> {
            }
        }
        var paths = maze.pathsToFinishOrUnknown(bot.playerId, bot.pos);
        if (!paths.isEmpty()) {
            var plan = new ArrayList<>(Arrays.asList(Collections.min(paths).path()));
            if (!plan.isEmpty())
                return new FollowingPlan(plan).step(maze, bot, input);
        }

        for (var dir : Direction.all) {
            if (maze.get(bot.pos.addDirection(dir)).equals(new Finish(bot.playerId))) {
                bot.go(dir);
                return new VisitingNeighbours();
            }
        }
        for (var dir : Direction.all) {
            if (maze.get(bot.pos.addDirection(dir)) instanceof Unknown) {
                bot.go(dir);
                return new VisitingNeighbours();
            }
        }
        System.err.println("Failed to find the finish.");
        return new FinishedState();
    }
}

record FinishedState() implements BotState {
    @Override
    public BotState step(Maze maze, Bot bot, Input input) {
        bot.finished();
        return this;
    }
}

sealed interface BotState permits FollowingPlan, VisitingNeighbours, FinishedState {
    BotState step(Maze maze, Bot bot, Input input);
}

class Bot {
    int playerId;
    Pos pos;

    public Bot(int playerId, Pos pos) {
        this.playerId = playerId;
        this.pos = pos;
    }

    void go(Direction dir) {
        var dirName = switch (dir) {
            case East() -> "east";
            case North() -> "north";
            case South() -> "south";
            case West() -> "west";
        };
        System.out.println("go " + dirName);
        this.pos = this.pos.addDirection(dir);
    }

    void finished() {
        System.out.println("finished");
    }
}

public class P1Bot {
    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            var init = InitialInput.read(in);

            var maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
            var bot = new Bot(init.playerId(), init.initialPos());
            BotState state = new VisitingNeighbours();
            while (true) {
                var input = Input.read(in);

                maze.set(bot.pos, input.currentCell());
                maze.set(bot.pos.addDirection(Direction.North), input.neighbourCells().north());
                maze.set(bot.pos.addDirection(Direction.East), input.neighbourCells().east());
                maze.set(bot.pos.addDirection(Direction.South), input.neighbourCells().south());
                maze.set(bot.pos.addDirection(Direction.West), input.neighbourCells().west());

                System.err.println(bot.pos);
                System.err.println(input);
                System.err.println(state);
                System.err.println(maze);
                state = state.step(maze, bot, input);
            }
        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
