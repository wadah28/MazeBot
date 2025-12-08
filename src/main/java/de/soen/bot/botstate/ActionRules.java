package de.soen.bot.botstate;
import de.soen.bot.input.InputModels.InitialInput;

import java.util.List;

public final class ActionRules {
    static InitialInput init ;
    private ActionRules() {}

    public static List<ActionRule> defaultRules(int level) {
        return List.of(
                new KickRule((level>=4)),
                new CollectOwnFormRule(),
                new FinishRule(),
                new PathPlanningRule()
        );
    }
}
