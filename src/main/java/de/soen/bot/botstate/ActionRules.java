package de.soen.bot.botstate;

import java.util.List;

public final class ActionRules {
    private ActionRules() {}

    public static List<ActionRule> defaultRules(int level) {
        return List.of(
                new ReadingSensorRule(),
                new RememberFormCountRule(),
                new KickRule((level>=4)),
                new CollectOwnFormRule(),
                new TakeSheetRule(),
                new FinishRule(),
                new PathPlanningRule()
        );
    }
}
