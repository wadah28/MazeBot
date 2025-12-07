package de.soen.bot.maze;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class CellTests {
    @Test
    public void wallToString() {
        assertEquals("Wall", new Wall().toString());
    }

    @Test
    public void floorToString() {
        assertEquals("Floor[false, NoEnemy]", new Floor().toString());
    }

    @Test
    public void unknownToString() {
        assertEquals("Unknown", new Unknown().toString());
    }

    @Test
    public void canTraverseIsCorrect() {
        assertFalse(((Cell)(new Wall())).canTraverse());
        assertFalse(((Cell)(new Unknown())).canTraverse());

        assertTrue(((Cell)(new Floor())).canTraverse());
        assertTrue(((Cell)(new Finish(3, 10))).canTraverse());
        assertTrue(((Cell)(new Form(0, 10))).canTraverse());
    }
}
