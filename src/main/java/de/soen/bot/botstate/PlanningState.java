package de.soen.bot.botstate;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import de.soen.bot.BotController;
import de.soen.bot.CollectedForms;
import de.soen.bot.Direction;
import de.soen.bot.Pos;
import de.soen.bot.input.InputModels.RoundInput;
import de.soen.bot.maze.Cell;
import de.soen.bot.maze.Finish;
import de.soen.bot.maze.Floor;
import de.soen.bot.maze.Form;
import de.soen.bot.maze.Maze;
import de.soen.bot.maze.Unknown;
import de.soen.bot.maze.WalkableCell;
import de.soen.bot.maze.Wall;

public record PlanningState(Maze maze, BotController bot, CollectedForms forms) implements BotState {

    @Override
    public final String toString() {
        return this.getClass().getSimpleName();
    }

    @Override
    public BotState step(Maze maze, BotController bot, RoundInput input) {

        if (input.currentCell() instanceof Form form
                && form.playerId() == bot.getPlayerId()
                && forms.canCollectForm(form.formId())) {

            bot.takeForm(form.formId());
            forms.addCollectedForm(form.formId());

            return this;
        }

        if (input.currentCell() instanceof Finish finish && finish.playerId() == bot.getPlayerId()) {
            if (forms.allFormsHaveBeenCollected()) {
                bot.finish();
                return new FinishedState();
            }
        }


        List<Maze.Path> allPaths = maze.findPaths(
            bot.getCurrentPos(),
            this::isCellInteresting,
            pos -> shouldAvoidCell(pos, input)
        );

        if (!allPaths.isEmpty()) {
            var bestPath = chooseBestPath(allPaths, input);

            assert(!bestPath.isEmpty()); //darf nicht passieren

            // follow the plan.
            return new FollowingPlan(bestPath, this).step(maze, bot, input);
        }

        System.err.println("Failed to make progress.");
        return new FinishedState();
    }

    private boolean finishIsUsable(Finish finish) {
        return finish.playerId() == bot.getPlayerId() && forms.allFormsHaveBeenCollected();
    }

    /**
     * Wählt aus allen Pfaden den sinnvollsten:
     * - Wenn noch nicht alle Formen da:
     *   - bevorzugt eigene, noch nicht gesammelte Formen
     *   - sonst Frontiers (Floor neben Unknown)
     *   - Finish wird ignoriert, solange noch Formen fehlen
     * - Wenn alle Formen da:
     *   - nimmt den kürzesten Pfad zum eigenen Finish
     */
    private Maze.Path chooseBestPath(List<Maze.Path> paths, RoundInput roundInput) {

        // Dieser Comparator vergleicht Pfade anhand ihrer Endpunkte.
        Comparator<Cell> cellComparator = new Comparator<Cell>() {
            @Override
            public int compare(Cell a, Cell b) {
                boolean aIsFinish = a instanceof Finish finish && finishIsUsable(finish);
                boolean bIsFinish = b instanceof Finish finish && finishIsUsable(finish);

                // Führen beide Pfade zum Ziel, sind sie gleich gut.
                if (aIsFinish && bIsFinish) return 0;

                // a führt zum Ziel, b nicht, also ist a besser.
                if (aIsFinish) return -1;

                // b führt zum Ziel, a nicht, also ist a schlechter.
                if (bIsFinish) return 1;

                // Weder a noch b führen direkt zum Ziel.
                // Vergleiche sie stattdessen daran, ob sie zu dem als nächstes gebrauchten Form führen.
                boolean aIsCollectableForm = a instanceof Form form && form.playerId() == bot.getPlayerId() && forms.canCollectForm(form.formId());
                boolean bIsCollectableForm = b instanceof Form form && form.playerId() == bot.getPlayerId() && forms.canCollectForm(form.formId());

                // a und b führen beide zum nächsten gebrauchten Form, sie sind gleich gut.
                if (aIsCollectableForm && bIsCollectableForm) return 0;

                // a führt zum Form, b nicht, also ist a besser.
                if (aIsCollectableForm) return -1;

                // b führt zum Form, a nicht, also ich a schlechter.
                if (bIsCollectableForm) return 1;
                
                // Die Pfade führen weder zum Ziel noch zu einem Form, also sind sie gleichermaßen schlecht.
                return 0;
            }
        };

        Comparator<Maze.Path> pathComparator = Comparator
            // Vergleiche die Pfade nach den Cells an ihren Endpunkten.
            .comparing((Maze.Path path) -> path.endCell(), cellComparator)
            .thenComparing(Comparator.comparingInt(path -> pathCost(path, roundInput)))
            // Falls zwei Pfade gleich gute Endpunkte haben, wähle den kürzeren Pfad.
            .thenComparing(Comparator.comparingInt(path -> path.size()));

        // Wähle den besten plan, mit Hilfe des Comparators.
        return Collections.min(paths, pathComparator);
    }

    private int pathCost(Maze.Path path, RoundInput roundInput) {
        int cost = 0;
        for (var p : path) {
            cost += shouldAvoidCell(p, roundInput) ? 50 : 1;
        }
        return cost;
    }

    private boolean isCellInteresting(Pos pos) {
        // Any known cell which is next to an Unknown cell, is interesting.
        if (!(maze.get(pos) instanceof Unknown) && isNextToUnknownCell(pos)) return true;

        if (maze.get(pos) instanceof WalkableCell walkableCell && walkableCell.mightBeKickedForm()) return true;

        return switch (maze.get(pos)) {
            // The finish is certainly interesting,
            case Finish finish -> {
                // if it is usable yet.
                yield finishIsUsable(finish);
            }

            // Uninteresting:
            case Unknown unknown -> {
                yield false;
            }
            case Wall wall -> {
                yield false;
            }
            case Floor floor -> {
                yield false;
            }
            case Form form -> {
                yield form.playerId() == bot.getPlayerId() && forms.canCollectForm(form.formId());
            }
        };
    }

    private boolean isNextToUnknownCell(Pos pos) {
        for (var dir : Direction.all) {
            var neighbour = maze.neighbourInDirection(pos, dir);
            if (maze.get(neighbour) instanceof Unknown)
                return true;
        }
        return false;
    }

    private boolean shouldAvoidCell(Pos pos, RoundInput input) {
        var botPos = bot.getCurrentPos();

        if (botPos.x() != pos.x() && botPos.y() != pos.y()) {
            // The bot and this pos are not in the same row or column.
            return false;
        }

        if (botPos.x() == pos.x()) {
            // The bot is in the same column as `pos`.

            if (botPos.y() > pos.y() && input.northCell().enemyInfo().hasEnemy()) {
                // The bot is south of `pos` and there is an enemy to the north.
                // Avoid going north!
                return true;
            }
            if (botPos.y() < pos.y() && input.southCell().enemyInfo().hasEnemy()) {
                // The bot is north of `pos` and there is an enemy to the south.
                // Avoid going south!
                return true;
            }
        }

        if (botPos.y() == pos.y()) {
            // The bot is in the same row as `pos`.

            if (botPos.x() > pos.x() && input.westCell().enemyInfo().hasEnemy()) {
                // The bot is east of `pos` and there is an enemy to the west.
                // Avoid going west!
                return true;
            }
            if (botPos.x() < pos.x() && input.eastCell().enemyInfo().hasEnemy()) {
                // The bot is west of `pos` and there is an enemy to the east.
                // Avoid going east!
                return true;
            }
        }

        return false;
    }
}
