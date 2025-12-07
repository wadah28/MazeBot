package de.soen.bot;

import de.soen.bot.botstate.*;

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
import java.util.List;
import java.util.Scanner;

public class MazeBot {

    private final Maze maze;
    private final BotController botController;
    private BotState state;
    private final CollectedForms forms;

    public MazeBot(InitialInput init) {

        this.maze = new Maze(init.mazeSizeX(), init.mazeSizeY());
        this.botController = new StdoutBotController(System.out, maze, init.playerId(), init.initialPos());
        this.forms = new CollectedForms();

        List<ActionRule> rules = List.of(
                new KickRule(),
                new CollectOwnFormRule(),
                new FinishRule(),
                new PathPlanningRule()
        );
        //  PlanningState erhält nun die Rules-Liste
        this.state = new PlanningState(maze, botController, forms, rules);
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

        var last = input.lastActionResult();

        // Wenn Formular erfolgreich eingesammelt → committen
        if (last == ActionResult.OkForm) {
            forms.commitForms();
        }

        // Wenn Go fehlgeschlagen → Position zurücksetzen
        if (last == ActionResult.Blocked || last == ActionResult.Talking) {
            botController.goBack();
        }

        var pos = botController.getCurrentPos();

        maze.set(pos, input.currentCell());
        insertSensorReadingIntoMaze(pos, input.currentCell());
        for (var dir : Direction.all) {
            var neighbour = maze.neighbourInDirection(pos, dir);
            insertSensorReadingIntoMaze(neighbour, input.neighbouringCell(dir));
        }

        for (Cell cell : new Cell[]{
                input.currentCell(),
                input.northCell(),
                input.southCell(),
                input.westCell(),
                input.eastCell()
        }) {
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

        // haben wir früher unser Formular hier gesehen?
        if (previous instanceof Form prevForm
                && prevForm.playerId() == botController.getPlayerId()) {

            // und ist es jetzt weg → vermutlich gekickt
            if (!prevForm.equals(cell)) {
                walkableCellsMightBeKickedForm();
            }
        }
    }

    private void walkableCellsMightBeKickedForm() {
        for (int x = 0; x < maze.getWidth(); x++) {
            for (int y = 0; y < maze.getHeight(); y++) {
                var cell = maze.get(x, y);
                if (cell instanceof WalkableCell walkable) {
                    walkable.setMightBeKickedForm();
                }
            }
        }
    }
}
