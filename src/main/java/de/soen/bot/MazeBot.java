package de.soen.bot;

import de.soen.bot.botstate.*;

import de.soen.bot.input.InputModels.InitialInput;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;

import de.soen.bot.maze.Maze;

import java.text.ParseException;
import java.util.List;
import java.util.Scanner;

public class MazeBot {

    private final Maze maze;
    private final BotController botController;
    private BotState state;
    private final CollectedForms forms;
    private final List<ActionRule> actionRules;

    public MazeBot(InitialInput init) {

        this.maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
        this.botController = new StdoutBotController(System.out, maze, init.playerId(), init.initialPos());
        this.forms = new CollectedForms();

        this.actionRules = ActionRules.defaultRules(init.level());
        state = new PlanningState(maze, botController, forms);
    }

    public static void main(String[] args) {
        try (var in = new Scanner(System.in)) {
            var init = InitialInput.readInit(in);
            var bot = new MazeBot(init);

            boolean finished = false;
            while (!finished) {
                var input = RoundInput.readRoundInput(in);

                System.err.println(input);
                System.err.println(bot.maze.toString(bot.botController.getPlayerId()));
                finished = bot.processRoundInput(input);
                System.err.println("Position of bot: " + bot.botController.getCurrentPos());
                System.err.println("BotState: " + bot.state);
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    public boolean processRoundInput(RoundInput input) {

        var last = input.lastActionResult();

        // Wenn Formular erfolgreich eingesammelt → committen
        if (last == ActionResult.OkForm) {
            forms.commitForms();
        }

        if (last == ActionResult.OkSheet) {
            botController.stall();
            return false;
        }

        // Wenn Go fehlgeschlagen → Position zurücksetzen
        if (last == ActionResult.Blocked || last == ActionResult.Talking || last == ActionResult.Taking) {
            botController.goBack();
        }

        for (var rule : this.actionRules) {
            BotState next = rule.apply(maze, botController, forms, input, state);
            if (next != null) {
                state = next;
                return state instanceof FinishedState;
            }
        }

        state = state.step(maze, botController, input);

        return state instanceof FinishedState;
    }
}
