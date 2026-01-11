package de.soen.bot;

public interface BotController {
    public void go(Direction dir);

    public void goBack();

    public void finish();

    public void take();

    public Pos getCurrentPos();

    public int getPlayerId();

    public void kick(Direction dir);

    public void stall();
}
