package de.soen.bot.botstate;

import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayOutputStream;

import de.soen.bot.*;
import de.soen.bot.maze.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import de.soen.bot.input.InputModels;
import de.soen.bot.input.InputModels.RoundInput.ActionResult;

public class RememberFormCountRuleTests {

    Maze maze;
    ByteArrayOutputStream output;
    BotController bot;
    CollectedForms forms;
    RememberFormCountRule rule;

    @BeforeEach
    void setup() {
        output = new ByteArrayOutputStream();
        forms = new CollectedForms();
        maze = new Maze(3, 3);
        bot = new StdoutBotController(output, maze, 0, new Pos(1, 1));
        rule = new RememberFormCountRule();
    }

    @Test
    void rememberTotalFormsOfEastFinish() {
        assertFalse(forms.allFormsHaveBeenCollected());

        var input = new InputModels.RoundInput(ActionResult.Ok,
            new Floor(),
            new Floor(),
            new Finish(0, 0),
            new Floor(),
            new Floor()
        );
        assertNull(rule.apply(maze, bot, forms, input, null));

        assertTrue(forms.allFormsHaveBeenCollected());
    }

    @Test
    void rememberTotalFormsOfCurrentFinish() {
        assertFalse(forms.allFormsHaveBeenCollected());

        var input = new InputModels.RoundInput(ActionResult.Ok,
            new Finish(0, 0),
            new Floor(),
            new Floor(),
            new Floor(),
            new Floor()
        );
        assertNull(rule.apply(maze, bot, forms, input, null));

        assertTrue(forms.allFormsHaveBeenCollected());
    }

    @Test
    void doNothingIfThereIsNoFinish() {
        assertFalse(forms.allFormsHaveBeenCollected());

        var input = new InputModels.RoundInput(ActionResult.Ok,
            new Wall(),
            new Floor(),
            new Floor(),
            new Floor(),
            new Floor()
        );
        assertNull(rule.apply(maze, bot, forms, input, null));

        assertFalse(forms.allFormsHaveBeenCollected());
    }
}
