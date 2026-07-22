package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.entry.domain.BudgetEnvelope;
import com.funjson.firesearch.entry.domain.RetrievalRun;
import com.funjson.firesearch.entry.domain.RetrievalStatus;
import com.funjson.firesearch.policy.EffectivePolicy;
import com.funjson.firesearch.policy.PolicyResolver;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Objects;
import java.util.UUID;

public final class RetrievalRunApplicationService {
    private static final String OPERATION = "search";

    private final PolicyResolver policyResolver;
    private final RetrievalRunStore runStore;
    private final SearchExecutionStore searchExecutionStore;
    private final RetrievalExecutor executor;
    private final Clock clock;

    public RetrievalRunApplicationService(
            PolicyResolver policyResolver,
            RetrievalRunStore runStore,
            SearchExecutionStore searchExecutionStore,
            RetrievalExecutor executor,
            Clock clock
    ) {
        this.policyResolver = Objects.requireNonNull(policyResolver);
        this.runStore = Objects.requireNonNull(runStore);
        this.searchExecutionStore = Objects.requireNonNull(searchExecutionStore);
        this.executor = Objects.requireNonNull(executor);
        this.clock = Objects.requireNonNull(clock);
    }

    public RetrievalSubmission submit(SubmitSearchCommand command) {
        String requestHash = fingerprint(command.query() + "|" + command.queryMode() + "|"
                + command.budget().maxDurationMs() + "|" + command.budget().maxProviderCalls()
                + "|" + Objects.toString(command.policyReference(), ""));

        if (command.idempotencyKey() != null && !command.idempotencyKey().isBlank()) {
            var existing = runStore.findByIdempotencyKey(
                    command.accessScope().projectId(), OPERATION, command.idempotencyKey());
            if (existing.isPresent()) {
                if (!Objects.equals(existing.get().requestHash(), requestHash)) {
                    throw new IdempotencyConflictException();
                }
                return submission(existing.get());
            }
        }

        EffectivePolicy policy = policyResolver.resolve(command.accessScope(), command.policyReference());
        BudgetEnvelope effectiveBudget = command.budget().restrictTo(
                policy.maxDurationMs(), policy.maxProviderCalls());
        Instant now = clock.instant();
        UUID runId = UUID.randomUUID();
        RetrievalRun accepted = new RetrievalRun(
                runId,
                command.accessScope().tenantId(),
                command.accessScope().projectId(),
                command.accessScope().principalId(),
                OPERATION,
                command.queryMode(),
                RetrievalStatus.ACCEPTED,
                policy.versionId(),
                null,
                effectiveBudget,
                blankToNull(command.idempotencyKey()),
                requestHash,
                now,
                now,
                0);
        RunRequestSnapshot snapshot = new RunRequestSnapshot(
                runId,
                command.query(),
                fingerprint(command.query()),
                command.queryMode().name(),
                effectiveBudget.maxDurationMs(),
                effectiveBudget.maxProviderCalls());
        runStore.create(accepted, snapshot,
                RunEvent.status(runId, "RetrievalRunAccepted", accepted.status().name(), null, now));

        if (!policy.externalAccessAllowed()) {
            return submission(transition(accepted, RetrievalStatus.REJECTED, policy.decisionReason()));
        }
        if (effectiveBudget.maxDurationMs() == 0 || effectiveBudget.maxProviderCalls() == 0) {
            return submission(transition(accepted, RetrievalStatus.PARTIAL, "budget_exhausted"));
        }

        RetrievalRun running = transition(accepted, RetrievalStatus.RUNNING, "execution_started");
        ExecutionOutcome outcome = executor.execute(running, snapshot);
        RetrievalRun completed = transition(running, outcome.status(), outcome.reason());
            return new RetrievalSubmission(completed, outcome.hits(), outcome.providerCallsConsumed());
    }

    public RetrievalSubmission get(UUID projectId, UUID runId) {
        RetrievalRun run = findRun(projectId, runId);
        return submission(run);
    }

    public RetrievalSubmission cancel(UUID projectId, UUID runId) {
        RetrievalRun run = findRun(projectId, runId);
        if (run.status().terminal()) {
            throw new IllegalStateException("Terminal run cannot be cancelled");
        }
        return submission(transition(run, RetrievalStatus.CANCELLED, "cancelled_by_client"));
    }

    private RetrievalRun findRun(UUID projectId, UUID runId) {
        return runStore.findById(projectId, runId).orElseThrow(RunNotFoundException::new);
    }

    private RetrievalSubmission submission(RetrievalRun run) {
        return new RetrievalSubmission(run, searchExecutionStore.findHits(run.id()),
                searchExecutionStore.providerCallsConsumed(run.id()));
    }

    private RetrievalRun transition(RetrievalRun run, RetrievalStatus target, String reason) {
        Instant now = clock.instant();
        RetrievalRun updated = run.transition(target, reason, now);
        String eventType = target.terminal() ? "RetrievalRunCompleted" : "RetrievalRun" + target.name();
        runStore.update(updated, RunEvent.status(updated.id(), eventType, target.name(), reason, now));
        return updated;
    }

    private static String fingerprint(String input) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value;
    }
}
