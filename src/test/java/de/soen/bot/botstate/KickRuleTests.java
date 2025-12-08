package de.soen.bot.botstate;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.Pos;
import de.soen.bot.StdoutBotController;
import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Floor;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.Wall;

public class KickRuleTests {

    Maze maze;
    ByteArrayOutputStream output;
    BotController bot;
    CollectedForms forms;
    KickRule rule;
    BotState planningState; // dummy aktueller State

    @BeforeEach
    void setup() {
        output = new ByteArrayOutputStream();
        forms = new CollectedForms();
        maze = new Maze(3, 3);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));
        rule = new KickRule(true);

        // einfacher Dummy-PlanningState (ohne Rules – werden hier nicht gebraucht)
        planningState = new PlanningState(maze, bot, forms, java.util.List.of());
    }

    @Test
    void kicksEnemiesFormIfFreeFloorAround() {
        // Bot steht auf einem Formular von Spieler 1 (Gegner)
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(1, 1),       // currentCell: gegnerisches Form
                new Floor(),          // north
                new Floor(),          // east
                new Floor(),          // south
                new Floor()           // west
        );

        // Ziel: east soll frei sein
        maze.set(new Pos(2, 1), new Floor());
        maze.set(new Pos(0, 1), new Wall());
        maze.set(new Pos(1, 0), new Wall());
        maze.set(new Pos(1, 2), new Wall());

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        // Rule hat gehandelt → bleibt im aktuellen State
        assertSame(planningState, result);
        assertEquals("kick east\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void doesNotKickOwnForm() {
        // Bot steht auf seinem eigenen Formular
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(0, 1),   // playerId == bot.getPlayerId()
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        maze.set(new Pos(2, 1), new Floor());

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        // Keine Aktion → null
        assertNull(result);
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void doesNothingIfNotStandingOnForm() {
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Floor(),   // currentCell: kein Form
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        assertNull(result);
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }
}
