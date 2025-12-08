package de.soen.bot.botstate;

import java.util.List;

public final class ActionRules {

    private ActionRules() {}

    public static List<ActionRule> defaultRules() {
        return List.of(
                new KickRule(),
                new CollectOwnFormRule(),
                new FinishRule(),
                new PathPlanningRule()
        );
    }
}
