package de.soen.bot.botstate;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.Direction;
import de.soen.bot.Pos;
import de.soen.bot.input.InputModels;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.Unknown;
import de.soen.bot.maze.UnknownWalkableCell;
import de.soen.bot.maze.WalkableCell;

public class ReadingSensorRule implements ActionRule {
    public BotState apply(Maze maze,
                   BotController bot,
                   CollectedForms forms,
                   InputModels.RoundInput input,
                   BotState currentState) {
        var pos = bot.getCurrentPos();
        insertSensorReadingIntoMaze(maze, bot, pos, input.currentCell());
        for (var dir : Direction.all) {
            var neighbour = maze.neighbourInDirection(pos, dir);
            insertSensorReadingIntoMaze(maze, bot, neighbour, input.neighbouringCell(dir));
        }
        return null;
    }

    private void insertSensorReadingIntoMaze(Maze maze, BotController bot, Pos pos, Cell cell) {
        var previous = maze.get(pos);
        maze.set(pos, cell);
        if (previous instanceof Unknown)
            return;

        // haben wir früher unser Formular hier gesehen?
        if (previous instanceof Form prevForm
                && prevForm.playerId() == bot.getPlayerId()) {

            // und ist es jetzt weg → vermutlich gekickt
            if (!prevForm.equals(cell)) {
                walkableCellsMightBeKickedForm(maze);
            }
        }
    }

    private void walkableCellsMightBeKickedForm(Maze maze) {
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                var pos = new Pos(x, y);
                var cell = maze.get(pos);
                
                if (cell instanceof WalkableCell) {
                    maze.set(pos, new UnknownWalkableCell());
                }
            }
        }
    }
}