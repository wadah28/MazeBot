package de.soen.bot;

import de.soen.bot.botstate.BotState;
import de.soen.bot.botstate.FinishedState;
import de.soen.bot.botstate.PlanningState;
import de.soen.bot.input.InputModels.InitialInput;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.Unknown;
import de.soen.bot.maze.WalkableCell;

import java.text.ParseException;
import java.util.Scanner;

public class MazeBot {
    Maze maze;
    BotController botController;
    BotState state;
    CollectedForms forms;

    public MazeBot(InitialInput init) {
        maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
        botController = new StdoutBotController(System.out, maze, init.playerId(), init.initialPos());
        forms = new CollectedForms();
        state = new PlanningState(maze, botController, forms);
    }

    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            var init = InitialInput.readInit(in);
            var bot = new MazeBot(init);

            boolean finished = false;
            while (!finished) {
                var input = RoundInput.readRoundInput(in);
                finished = bot.processRoundInput(input);
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public boolean processRoundInput(RoundInput input) {
        var lastActionResult = input.lastActionResult();

        if (input.lastActionResult() == RoundInput.ActionResult.OkForm) {
            forms.commitForms();
        }
        
        if (lastActionResult == ActionResult.Blocked || lastActionResult == ActionResult.Talking) {
            botController.goBack();
        }

        var pos = botController.getCurrentPos();

        maze.set(pos, input.currentCell());
        insertSensorReadingIntoMaze(pos, input.currentCell());
        for (var dir : Direction.all) {
            var neighbour = maze.neighbourInDirection(pos, dir);
            insertSensorReadingIntoMaze(neighbour, input.neighbouringCell(dir));
        }

        for (Cell cell : new Cell[] { input.currentCell(), input.northCell(), input.southCell(), input.westCell(), input.eastCell() }) {
            if (cell instanceof Finish finish) {
                forms.setTotalForms(finish.formCount());
            }
        }

        System.err.println(input);
        System.err.println(maze.toString(botController.getPlayerId()));

        state = state.step(maze, botController, input);

        System.err.println("Position of bot: " + botController.getCurrentPos());
        System.err.println("BotState: " + state);

        return state instanceof FinishedState;
    }

    private void insertSensorReadingIntoMaze(Pos pos, Cell cell) {
        var previous = maze.get(pos);
        maze.set(pos, cell);

        if (previous instanceof Unknown)
            return;

        if (previous instanceof Form previousForm && previousForm.playerId() == botController.getPlayerId()) {
            // We previously saw a Form for us here.

            // If the form is no longer there,
            if (!previousForm.equals(cell)) {
                // then the form has moved to some other position.

                walkableCellsMightBeKickedForm();
            }
        }
    }

    private void walkableCellsMightBeKickedForm() {
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                var cell = maze.get(x, y);
                if (cell instanceof WalkableCell walkableCell) {
                    walkableCell.setMightBeKickedForm();
                }
            }
        }
    }
}
