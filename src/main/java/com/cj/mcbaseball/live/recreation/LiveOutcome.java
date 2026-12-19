package com.cj.mcbaseball.live.recreation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Live Mode Phase 5: what an official at-bat result looks like on the field.
 *
 * <p>Pure logic (no Minecraft types): maps an MLB {@code eventType} to where the batter ends up, whether the
 * play was an out, the call shown to players and how long the field pauses. {@link LiveRecreation} turns the
 * plan into movement: runners follow the base paths (never across the infield) and a home run is a trot
 * round every base. The official result (runners, outs, runs) still comes from the real game.
 */
public final class LiveOutcome {

    public enum Kind { WALK, HIT_BY_PITCH, STRIKEOUT, SINGLE, DOUBLE, TRIPLE, HOME_RUN, OUT_IN_PLAY, SACRIFICE,
        FIELDERS_CHOICE, REACHED_ON_ERROR, OTHER }

    /**
     * @param batterBase where the batter ends: 0 = out (to the dugout), 1-3 = that base, 4 = scored (home run)
     * @param out        the batter was put out
     */
    public record Plan(Kind kind, int batterBase, boolean out, String call, int pauseTicks) {
    }

    private LiveOutcome() {
    }

    public static Plan of(String eventType) {
        String t = eventType == null ? "" : eventType.toLowerCase(Locale.ROOT);
        return switch (t) {
            case "walk", "intent_walk" -> new Plan(Kind.WALK, 1, false, t.equals("intent_walk") ? "Intentional walk" : "Ball four: walk", 45);
            case "hit_by_pitch" -> new Plan(Kind.HIT_BY_PITCH, 1, false, "Hit by pitch", 45);
            case "catcher_interf" -> new Plan(Kind.OTHER, 1, false, "Catcher's interference", 45);
            case "strikeout", "strikeout_double_play", "strikeout_triple_play" ->
                new Plan(Kind.STRIKEOUT, 0, true, t.equals("strikeout") ? "Strikeout" : "Strikeout, double play", 50);
            case "single" -> new Plan(Kind.SINGLE, 1, false, "Single", 60);
            case "double", "ground_rule_double" -> new Plan(Kind.DOUBLE, 2, false, t.equals("double") ? "Double" : "Ground-rule double", 75);
            case "triple" -> new Plan(Kind.TRIPLE, 3, false, "Triple", 90);
            case "home_run" -> new Plan(Kind.HOME_RUN, 4, false, "Home run!", 140);
            case "sac_fly", "sac_bunt", "sac_fly_double_play", "sac_bunt_double_play" ->
                new Plan(Kind.SACRIFICE, 0, true, t.startsWith("sac_fly") ? "Sacrifice fly" : "Sacrifice bunt", 55);
            case "fielders_choice", "fielders_choice_out" -> new Plan(Kind.FIELDERS_CHOICE, 1, false, "Fielder's choice", 55);
            case "field_error" -> new Plan(Kind.REACHED_ON_ERROR, 1, false, "Reached on an error", 60);
            case "field_out", "force_out", "grounded_into_double_play", "double_play", "triple_play", "other_out" ->
                new Plan(Kind.OUT_IN_PLAY, 0, true, switch (t) {
                    case "grounded_into_double_play", "double_play" -> "Double play";
                    case "triple_play" -> "Triple play";
                    case "force_out" -> "Force out";
                    default -> "Out";
                }, 50);
            default -> new Plan(Kind.OTHER, -1, false, "", 45);   // -1: leave the batter to the official base state
        };
    }

    /**
     * Bases a runner touches going from {@code from} to {@code to} along the base paths, in order,
     * excluding the starting base. 0 and 4 are home. A runner never cuts across the diamond.
     */
    public static List<Integer> path(int from, int to) {
        List<Integer> out = new ArrayList<>();
        if (from < 0 || to <= from || to > 4) {
            return out;
        }
        for (int b = from + 1; b <= to; b++) {
            out.add(b);
        }
        return out;
    }
}
