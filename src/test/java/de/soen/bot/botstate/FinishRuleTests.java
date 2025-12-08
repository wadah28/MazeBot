package de.soen.bot.botstate;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.Pos;
import de.soen.bot.StdoutBotController;
import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Floor;
import de.soen.bot.maze.Maze;

public class FinishRuleTests {

    Maze maze;
    ByteArrayOutputStream output;
    BotController bot;
    CollectedForms forms;
    FinishRule rule;
    BotState planningState;

    @BeforeEach
    void setup() {
        output = new ByteArrayOutputStream();
        forms = new CollectedForms();
        maze = new Maze(3, 3);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));
        rule = new FinishRule();

        planningState = new PlanningState(maze, bot, forms, List.of());
    }

    @Test
    void finishesIfAllFormsCollectedAndOnOwnFinish() {
        forms.setTotalForms(0); // nichts zu sammeln

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(0, 0),  // Finish für Spieler 0
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        assertInstanceOf(FinishedState.class, result);
        assertEquals("finish\n", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void doesNotFinishIfNotAllFormsCollected() {
        forms.setTotalForms(1); // mindestens 1 Form erwartet, aber noch nichts eingesammelt

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(0, 1),  // eigenes Finish
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        assertNull(result);                // FinishRule macht nichts → andere Rules (z. B. PathPlanning) übernehmen
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }

    @Test
    void doesNotUseStrangersFinish() {
        forms.setTotalForms(0);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Finish(1, 0),  // Finish eines anderen Spielers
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
