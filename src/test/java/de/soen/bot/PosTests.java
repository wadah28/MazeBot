package de.soen.bot;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class PosTests {
    @Test
    void addDirectionWestIsCorrect() {
        assertEquals(new Pos(2, 10), new Pos(3, 10).addDirection(Direction.West));
    }

    @Test
    void addDirectionEastIsCorrect() {
        assertEquals(new Pos(4, 10), new Pos(3, 10).addDirection(Direction.East));
    }

    @Test
    void addDirectionNorthIsCorrect() {
        assertEquals(new Pos(3, 9), new Pos(3, 10).addDirection(Direction.North));
    }

    @Test
    void addDirectionSouthIsCorrect() {
        assertEquals(new Pos(3, 11), new Pos(3, 10).addDirection(Direction.South));
    }
}
