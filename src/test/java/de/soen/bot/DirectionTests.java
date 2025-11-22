package de.soen.bot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class DirectionTests {
    @Test
    void directionToStringIsCorrect() {
        assertEquals("North", Direction.North.toString());
        assertEquals("South", Direction.South.toString());
        assertEquals("West", Direction.West.toString());
        assertEquals("East", Direction.East.toString());
    }
}
