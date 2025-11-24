package de.soen.bot.maze;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.Comparator;

import org.junit.jupiter.api.Test;

import de.soen.bot.Direction;
import de.soen.bot.Pos;

public class MazeTests {
    @Test
    void neighbourInDirectionWrapsAround() {
        var maze = new Maze(3, 3);
        
        assertEquals(new Pos(0, 1), maze.neighbourInDirection(new Pos(2, 1), Direction.East));
        assertEquals(new Pos(2, 1), maze.neighbourInDirection(new Pos(0, 1), Direction.West));

        assertEquals(new Pos(0, 0), maze.neighbourInDirection(new Pos(0, 2), Direction.South));
        assertEquals(new Pos(0, 2), maze.neighbourInDirection(new Pos(0, 0), Direction.North));
    }

    @Test
    void mazeIsInitializedWithUnknown() {
        var maze = new Maze(2, 2);
        for (int x = 0; x < 2; x++)
            for (int y = 0; y < 2; y++)
                assertEquals(new Unknown(), maze.get(x, y));
    }

    @Test
    void toStringOfMaze() {
        var maze = new Maze(3, 3);
        maze.set(new Pos(0, 0), new Floor());
        maze.set(new Pos(1, 0), new Form(0, 1));
        maze.set(new Pos(2, 0), new Unknown());
        
        maze.set(new Pos(0, 1), new Wall());
        maze.set(new Pos(1, 1), new Finish(0, 3));
        maze.set(new Pos(2, 1), new Form(0, 2));

        maze.set(new Pos(0, 2), new Form(0, 3));
        maze.set(new Pos(1, 2), new Floor());
        maze.set(new Pos(2, 2), new Wall());

        assertEquals("""
         A?
        #0B
        C #
        """, maze.toString());
    }

    @Test
    void pathEndCellIsLastCell() {
        var maze = new Maze(3, 3);
        maze.set(new Pos(1, 2), new Floor());

        var path = maze.new Path(new ArrayList<Pos>() {{
            add(new Pos(1, 0));
            add(new Pos(1, 1));
            add(new Pos(1, 2));
        }});

        assertEquals(new Floor(), path.endCell());
    }

    @Test
    void findShortestDistance_StraightPath() {
        var maze = parseMaze("""
        ##########
        #       0#
        ##########
        """);

        var paths = maze.findPaths(new Pos(1, 1), pos -> maze.get(pos) instanceof Finish, pos -> false);

        assertEquals(1, paths.size());

        var path = paths.get(0);
        assertEquals(7, path.size());
    }

    @Test
    void findShortestDistance_AroundBend() {
        var maze = parseMaze("""
        ##########
        #        #
        #### ## ##
        #### ##0##
        ##########
        """);

        var paths = maze.findPaths(new Pos(1, 1), pos -> maze.get(pos) instanceof Finish, pos -> false);

        assertEquals(1, paths.size());

        var path = paths.get(0);
        assertEquals(8, path.size());
    }

    @Test
    void findShortestDistance_MultiplePaths() {
        var maze = parseMaze("""
        ############
        #          #
        # # ###### #
              #  0  
        ############
        """);

        var paths = maze.findPaths(new Pos(1, 1), pos -> maze.get(pos) instanceof Finish, pos -> false);

        assertEquals(1, paths.size());

        var path = paths.get(0);
        assertEquals(new Pos(1, 2), path.get(0));
        assertEquals(new Pos(1, 3), path.get(1));
        assertEquals(new Pos(0, 3), path.get(2));
        assertEquals(new Pos(11, 3), path.get(3));
        assertEquals(new Pos(10, 3), path.get(4));
        assertEquals(new Pos(9, 3), path.get(5));
        assertEquals(6, path.size());
    }

    @Test
    void findShortestDistance_NoPaths() {
        var maze = parseMaze("""
        ############
        #    #     #
        # # ###### #
        #      # 0 #
        ############
        """);

        var paths = maze.findPaths(new Pos(1, 1), pos -> maze.get(pos) instanceof Finish, pos -> false);
        assertEquals(0, paths.size());
    }

    public static Maze parseMaze(String board) {
        int height = (int)board.lines().filter(line -> !line.isBlank()).count();
        int width = board.lines().map(line -> line.stripTrailing().length()).max(Comparator.naturalOrder()).get();

        var maze = new Maze(width, height);

        var boardReader = new BufferedReader(new StringReader(board));

        try {
            String line = null;
            int y = 0;
            while ((line = boardReader.readLine()) != null) {
                if (line.isBlank()) continue;
                for (int x = 0; x < width; x++) {
                    maze.set(new Pos(x, y), switch (x < line.length() ? line.charAt(x) : ' ') {
                        case '#' -> new Wall();
                        case '?' -> new Unknown();
                        case ' ' -> new Floor();
                        case 'A' -> new Form(0, 1);
                        case 'B' -> new Form(0, 2);
                        case 'C' -> new Form(0, 3);
                        case '0' -> new Finish(0, 0);
                        case '1' -> new Finish(1, 0);
                        default -> new Wall();
                    });
                }
                y++;
            }
        } catch (IOException e) {
        }
        return maze;
    }
}
