package de.soen.bot;

import de.soen.bot.botstate.BotState;
import de.soen.bot.botstate.FinishedState;
import de.soen.bot.botstate.PlanningState;
import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Maze;
import java.text.ParseException;
import java.util.Scanner;

public class MazeBot {
    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            var init = InputModels.InitialInput.readInit(in);
            var maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
            BotController bot = new StdoutBotController(System.out, maze, init.playerId(), init.initialPos());
            var forms = new CollectedForms();
            BotState state = new PlanningState(maze, bot, forms);

            while (true) {
                var input = InputModels.RoundInput.readRoundInput(in);

                var lastActionResult = input.lastActionResult();
                if (lastActionResult == ActionResult.Blocked || lastActionResult == ActionResult.Talking) {
                    bot.goBack();
                }
                var pos = bot.getCurrentPos();

                maze.set(pos, input.currentCell());
                for (var dir : Direction.all) {
                    var neighbour = maze.neighbourInDirection(pos, dir);
                    maze.set(neighbour, input.neighbouringCell(dir));
                }

                for (Cell cell : new Cell[] { input.currentCell(), input.northCell(), input.southCell(), input.westCell(), input.eastCell() }) {
                    if (cell instanceof Finish finish) {
                        forms.setTotalForms(finish.formCount());
                    }
                }

                System.err.println(input);
                System.err.println(maze);

                state = state.step(maze, bot, input);

                System.err.println("Position of bot: " + bot.getCurrentPos());
                System.err.println("BotState: " + state);

                if (state instanceof FinishedState) break;
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }
}
