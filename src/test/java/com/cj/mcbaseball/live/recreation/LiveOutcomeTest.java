package com.cj.mcbaseball.live.recreation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.cj.mcbaseball.live.Fixtures;
import com.cj.mcbaseball.live.mlb.MlbLiveFeedParser;
import com.cj.mcbaseball.live.model.LiveFeed;
import com.cj.mcbaseball.live.model.LivePlay;
import java.util.List;
import org.junit.jupiter.api.Test;

class LiveOutcomeTest {

    @Test
    void basicOutcomes() {
        assertEquals(1, LiveOutcome.of("walk").batterBase());
        assertEquals(1, LiveOutcome.of("hit_by_pitch").batterBase());
        assertTrue(LiveOutcome.of("strikeout").out());
        assertEquals(0, LiveOutcome.of("strikeout").batterBase());
        assertEquals(1, LiveOutcome.of("single").batterBase());
        assertEquals(2, LiveOutcome.of("double").batterBase());
        assertEquals(3, LiveOutcome.of("triple").batterBase());
        assertEquals(4, LiveOutcome.of("home_run").batterBase());
        assertTrue(LiveOutcome.of("field_out").out());
        assertEquals("Double play", LiveOutcome.of("grounded_into_double_play").call());
        assertEquals(LiveOutcome.Kind.OTHER, LiveOutcome.of("something_new").kind());
        assertEquals(-1, LiveOutcome.of(null).batterBase());
    }

    @Test
    void runnersFollowTheBasePaths() {
        assertEquals(List.of(1, 2), LiveOutcome.path(0, 2));                 // a double: first, then second
        assertEquals(List.of(1, 2, 3, 4), LiveOutcome.path(0, 4));           // home run trot
        assertEquals(List.of(3, 4), LiveOutcome.path(2, 4));                 // runner on second scores
        assertTrue(LiveOutcome.path(2, 2).isEmpty());
        assertTrue(LiveOutcome.path(3, 1).isEmpty());                        // never backwards
    }

    /** Every result in a real, complete game maps to a plan with a call; outs and bases agree. */
    @Test
    void everyResultOfARealGame() throws Exception {
        LiveFeed feed = MlbLiveFeedParser.parseFeed(Fixtures.mlbGz("feeds/feed_849829_final.json.gz"), 849829L);
        int n = 0;
        for (LivePlay play : feed.plays()) {
            if (!play.isComplete()) {
                continue;
            }
            LiveOutcome.Plan p = LiveOutcome.of(play.eventType());
            assertNotEquals(LiveOutcome.Kind.OTHER, p.kind(), "unmapped result: " + play.eventType());
            assertFalse(p.call().isEmpty());
            assertEquals(p.out(), p.batterBase() == 0, play.eventType());
            n++;
        }
        assertTrue(n > 50, "a full game has many plate appearances");
    }
}
