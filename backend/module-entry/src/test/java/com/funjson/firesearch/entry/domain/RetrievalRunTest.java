package com.funjson.firesearch.entry.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RetrievalRunTest {
    @Test
    void acceptedRunCanReachRunningAndSuccessButTerminalRunCannotTransition() {
        Instant start = Instant.parse("2026-07-22T00:00:00Z");
        RetrievalRun accepted = run(start);

        RetrievalRun running = accepted.transition(RetrievalStatus.RUNNING, "execution_started", start.plusSeconds(1));
        RetrievalRun success = running.transition(RetrievalStatus.SUCCESS, "completed", start.plusSeconds(2));

        assertEquals(2, success.version());
        assertEquals(RetrievalStatus.SUCCESS, success.status());
        assertThrows(IllegalStateException.class,
                () -> success.transition(RetrievalStatus.RUNNING, "invalid", start.plusSeconds(3)));
    }

    @Test
    void budgetCannotContainNegativeValues() {
        assertThrows(IllegalArgumentException.class, () -> new BudgetEnvelope(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> new BudgetEnvelope(1, -1));
    }

    private RetrievalRun run(Instant now) {
        return new RetrievalRun(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "search", QueryMode.EXACT, RetrievalStatus.ACCEPTED, "standard-v1", null,
                new BudgetEnvelope(1_000, 1), "key", "hash", now, now, 0);
    }
}
