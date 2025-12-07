package de.soen.bot;

public interface BotController {
    public void go(Direction dir);

    public void goBack();

    public void finish();

    public void takeForm(int formId);

    public Pos getCurrentPos();

    public int getPlayerId();
    void kick(Direction dir);

}
