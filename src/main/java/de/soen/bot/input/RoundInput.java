package de.soen.bot.input;

import java.util.Scanner;
import java.text.ParseException;

import de.soen.bot.maze.*;

public record RoundInput(String lastActionResult, CellStatus currentCell, Neighbours<CellStatus> neighbourCells) {
    public static RoundInput read(Scanner in) throws ParseException {
        var lastActionResult = in.nextLine();
        var cellStatusCurrent = CellStatus.read(in);
        var cellStatusNorth = CellStatus.read(in);
        var cellStatusEast = CellStatus.read(in);
        var cellStatusSouth = CellStatus.read(in);
        var cellStatusWest = CellStatus.read(in);
        return new RoundInput(lastActionResult, cellStatusCurrent,
                new Neighbours<CellStatus>(cellStatusNorth, cellStatusEast, cellStatusSouth, cellStatusWest));
    }
}
