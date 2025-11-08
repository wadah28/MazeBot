package de.soen.bot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import de.soen.bot.input.RoundInput;
import de.soen.bot.maze.Maze;

public class BotController {

    public enum LastAction {
        None,
        Move,
        TakeForm,
        Finish
    }

    private final Maze maze;
    private final int playerId;
    private Pos pos;
    private final ArrayList<Pos> path = new ArrayList<>();
    private final Set<Integer> collectedForms = new HashSet<>();
    private Integer requiredForms = null;   // vom Finish (formCount)
    private int nextFormId = 1;             // erwartete nächste Form (1,2,3,…)
    private Integer pendingTakenFormId = null;

    private LastAction lastAction = LastAction.None;

    public BotController(Maze maze, int playerId, Pos pos) {
        this.maze = maze;
        this.playerId = playerId;
        this.pos = pos;
    }

    public void go(Direction dir) {
        var dirName = switch (dir) {
            case East  -> "east";
            case North -> "north";
            case South -> "south";
            case West  -> "west";
        };
        System.out.println("go " + dirName);
        this.path.add(this.pos);
        this.pos = this.maze.neighbourInDirection(this.pos, dir);
        this.lastAction = LastAction.Move;
    }

    public void goBack() {
        this.pos = this.path.removeLast();
    }

    public void finish() {
        System.out.println("finish");
        this.lastAction = LastAction.Finish;
    }

    public void takeForm(int formId) {
        this.pendingTakenFormId = formId;
        System.out.println("take");
        this.lastAction = LastAction.TakeForm;
    }

    public Pos getCurrentPos() {
        return this.pos;
    }

    public int getPlayerId() {
        return this.playerId;
    }

    public boolean hasAllForms() {
        return requiredForms != null && collectedForms.size() >= requiredForms;
    }

    public boolean hasCollectedForm(int formId) {
        return collectedForms.contains(formId);
    }

    public void ensureRequiredFormsFromFinish(int formCount) {
        if (this.requiredForms == null) {
            this.requiredForms = Math.max(0, formCount);
        }
    }

    public Integer getRequiredForms() {
        return requiredForms;
    }

    public int getNextFormId() {
        return nextFormId;
    }

    private void advanceNextFormId() {
        nextFormId++;
    }

    public LastAction getLastAction() {
        return lastAction;
    }

    public void updateAfterLastAction(RoundInput input) {
        if (lastAction == LastAction.TakeForm) {
            handleTakeFormResult(input);
        }
    }

    private void handleTakeFormResult(RoundInput input) {
        switch (input.lastActionResult()) {
            case Ok -> {
                if (pendingTakenFormId != null) {
                    collectedForms.add(pendingTakenFormId);
                    if (pendingTakenFormId == nextFormId) {
                        advanceNextFormId();
                    }
                }
                pendingTakenFormId = null;
            }
            case WrongOrder, NotYours, Empty, Blocked -> {
                pendingTakenFormId = null;
            }
        }
    }
}
