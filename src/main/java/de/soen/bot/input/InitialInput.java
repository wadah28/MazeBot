package de.soen.bot.input;

import java.util.Scanner;

import de.soen.bot.*;

public record InitialInput(int mazeSizeX, int mazeSizeY, int level, int playerId, Pos initialPos) {
    public static InitialInput read(Scanner in) {
        // INIT:
        //   <sizeX> <sizeY> <level>
        //   <id> <startX> <startY>

        int sizeX = in.nextInt();
        int sizeY = in.nextInt();
        int level = in.nextInt();

        int playerId = in.nextInt();
        int x = in.nextInt();
        int y = in.nextInt();
        in.nextLine();

        return new InitialInput(sizeX, sizeY, level, playerId, new Pos(x, y));
    }
}
