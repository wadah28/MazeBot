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
import de.soen.bot.maze.Floor;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;

public class CollectOwnFormRuleTests {

    Maze maze;
    ByteArrayOutputStream output;
    BotController bot;
    CollectedForms forms;
    CollectOwnFormRule rule;
    BotState planningState;

    @BeforeEach
    void setup() {
        output = new ByteArrayOutputStream();
        forms = new CollectedForms();
        maze = new Maze(3, 3);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));
        rule = new CollectOwnFormRule();

        planningState = new PlanningState(maze, bot, forms, List.of());
    }

    @Test
    void collectsOwnFormIfOrderIsCorrect() {
        // Wir brauchen insgesamt 2 Formulare
        forms.setTotalForms(2);
        // Als erstes kommt Form 1
        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(0, 1),   // eigenes Form, Id 1
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        // im aktuellen State bleiben
        assertSame(planningState, result);

        // Bot hat "take" ausgegeben
        assertEquals("take\n", output.toString(StandardCharsets.UTF_8));

        // uncommitted Forms nachträglich committen (normalerweise bei OK FORM)
        forms.commitForms();
        assertTrue(forms.formHasBeenCollected(1));
    }

    @Test
    void wrongOrderOnOwnFormFinishes() {
        // Es gibt 2 Formulare, aber wir stehen direkt auf Form 2, ohne 1 gehabt zu haben
        forms.setTotalForms(2);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(0, 2),   // eigenes Form, Id 2, aber 1 fehlt
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        forms.commitForms();
        assertFalse(forms.formHasBeenCollected(2));
        assertEquals("", output.toString(StandardCharsets.UTF_8)); // kein "take"
    }

    @Test
    void steppingOnEnemiesFormFinishes() {
        forms.setTotalForms(1);

        var roundInput = new InputModels.RoundInput(
                ActionResult.Ok,
                new Form(1, 1),   // Formular eines anderen Spielers
                new Floor(),
                new Floor(),
                new Floor(),
                new Floor()
        );

        BotState result = rule.apply(maze, bot, forms, roundInput, planningState);

        forms.commitForms();
        assertFalse(forms.formHasBeenCollected(1));
        assertEquals("", output.toString(StandardCharsets.UTF_8));
    }
}
