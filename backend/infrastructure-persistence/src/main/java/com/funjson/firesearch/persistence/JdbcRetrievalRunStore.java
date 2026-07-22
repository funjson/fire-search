package com.funjson.firesearch.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.funjson.firesearch.entry.application.RetrievalRunStore;
import com.funjson.firesearch.entry.application.SearchExecutionRecord;
import com.funjson.firesearch.entry.application.SearchExecutionStore;
import com.funjson.firesearch.entry.application.RunEvent;
import com.funjson.firesearch.entry.application.RunRequestSnapshot;
import com.funjson.firesearch.entry.domain.BudgetEnvelope;
import com.funjson.firesearch.entry.domain.QueryMode;
import com.funjson.firesearch.entry.domain.RetrievalRun;
import com.funjson.firesearch.entry.domain.RetrievalStatus;
import com.funjson.firesearch.ranking.SearchHitSource;
import com.funjson.firesearch.ranking.StandardSearchHit;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public final class JdbcRetrievalRunStore implements RetrievalRunStore, SearchExecutionStore {
    private final JdbcClient jdbc;
    private final ObjectMapper objectMapper;

    public JdbcRetrievalRunStore(JdbcClient jdbc, ObjectMapper objectMapper) {
        this.jdbc = jdbc;
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<RetrievalRun> findById(UUID projectId, UUID runId) {
        return jdbc.sql("""
                select r.*, coalesce(bd.limit_value, 0) as max_duration_ms,
                       coalesce(bp.limit_value, 0) as max_provider_calls
                from retrieval_run r
                left join budget_ledger bd on bd.run_id = r.id and bd.dimension = 'duration_ms'
                left join budget_ledger bp on bp.run_id = r.id and bp.dimension = 'provider_calls'
                where r.project_id = :projectId and r.id = :runId
                """)
                .param("projectId", projectId)
                .param("runId", runId)
                .query(this::mapRun)
                .optional();
    }

    @Override
    public Optional<RetrievalRun> findByIdempotencyKey(UUID projectId, String operation, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            return Optional.empty();
        }
        return jdbc.sql("""
                select r.*, coalesce(bd.limit_value, 0) as max_duration_ms,
                       coalesce(bp.limit_value, 0) as max_provider_calls
                from retrieval_run r
                left join budget_ledger bd on bd.run_id = r.id and bd.dimension = 'duration_ms'
                left join budget_ledger bp on bp.run_id = r.id and bp.dimension = 'provider_calls'
                where r.project_id = :projectId and r.operation = :operation
                  and r.idempotency_key = :idempotencyKey
                """)
                .param("projectId", projectId)
                .param("operation", operation)
                .param("idempotencyKey", idempotencyKey)
                .query(this::mapRun)
                .optional();
    }

    @Override
    public void create(RetrievalRun run, RunRequestSnapshot request, RunEvent event) {
        jdbc.sql("""
                insert into retrieval_run(
                    id, tenant_id, project_id, principal_id, operation, query_mode, status,
                    policy_version_id, stop_reason, idempotency_key, request_hash,
                    created_at, updated_at, version)
                values (:id, :tenantId, :projectId, :principalId, :operation, :queryMode, :status,
                    :policyVersion, :stopReason, :idempotencyKey, :requestHash,
                    :createdAt, :updatedAt, :version)
                """)
                .param("id", run.id())
                .param("tenantId", run.tenantId())
                .param("projectId", run.projectId())
                .param("principalId", run.principalId())
                .param("operation", run.operation())
                .param("queryMode", run.queryMode().name())
                .param("status", run.status().name())
                .param("policyVersion", run.policyVersion())
                .param("stopReason", run.stopReason())
                .param("idempotencyKey", run.idempotencyKey())
                .param("requestHash", run.requestHash())
                .param("createdAt", run.createdAt())
                .param("updatedAt", run.updatedAt())
                .param("version", run.version())
                .update();

        jdbc.sql("""
                insert into retrieval_request_snapshot(
                    run_id, query_ciphertext, query_fingerprint, query_mode, max_duration_ms, max_provider_calls)
                values (:runId, null, :queryFingerprint, :queryMode, :maxDurationMs, :maxProviderCalls)
                """)
                .param("runId", request.runId())
                .param("queryFingerprint", request.queryFingerprint())
                .param("queryMode", request.queryMode())
                .param("maxDurationMs", request.maxDurationMs())
                .param("maxProviderCalls", request.maxProviderCalls())
                .update();

        insertBudget(run.id(), "duration_ms", run.budget().maxDurationMs());
        insertBudget(run.id(), "provider_calls", run.budget().maxProviderCalls());
        append(event);
    }

    @Override
    public void update(RetrievalRun run, RunEvent event) {
        int updated = jdbc.sql("""
                update retrieval_run
                   set status = :status, stop_reason = :stopReason,
                       updated_at = :updatedAt, version = :version
                 where id = :id and version = :expectedVersion
                """)
                .param("status", run.status().name())
                .param("stopReason", run.stopReason())
                .param("updatedAt", run.updatedAt())
                .param("version", run.version())
                .param("id", run.id())
                .param("expectedVersion", run.version() - 1)
                .update();
        if (updated != 1) {
            throw new OptimisticLockingFailureException("Retrieval run version conflict: " + run.id());
        }
        append(event);
    }

    @Override
    public void save(SearchExecutionRecord record) {
        Map<String, UUID> invocationByProvider = new LinkedHashMap<>();
        for (var execution : record.queryExecutions()) {
        var query = execution.derivedQuery();
        var invocation = execution.invocation();
        jdbc.sql("""
                insert into derived_query(id, run_id, text_ciphertext, text_fingerprint, rewrite_type,
                    purpose, target_provider, round_no, ordinal_no)
                values (:id, :runId, null, :fingerprint, :rewriteType, :purpose, :targetProvider, :roundNo, :ordinal)
                """)
                .param("id", query.id())
                .param("runId", query.runId())
                .param("fingerprint", query.textFingerprint())
                .param("rewriteType", query.rewriteType())
                .param("purpose", query.purpose())
                .param("targetProvider", query.targetProvider())
                .param("roundNo", query.roundNo())
                .param("ordinal", query.ordinal())
                .update();

        jdbc.sql("""
                insert into provider_invocation(id, run_id, derived_query_id, provider_key, provider_version,
                    attempt_no, operation, status, started_at, ended_at, result_count, error_code)
                values (:id, :runId, :derivedQueryId, :providerKey, :providerVersion,
                    1, 'search', :status, :startedAt, :endedAt, :resultCount, :errorCode)
                """)
                .param("id", invocation.id())
                .param("runId", invocation.runId())
                .param("derivedQueryId", invocation.derivedQueryId())
                .param("providerKey", invocation.providerKey())
                .param("providerVersion", invocation.providerVersion())
                .param("status", invocation.status())
                .param("startedAt", invocation.startedAt())
                .param("endedAt", invocation.endedAt())
                .param("resultCount", invocation.resultCount())
                .param("errorCode", invocation.errorCode())
                .update();
        invocationByProvider.put(invocation.providerKey() + "@" + invocation.providerVersion(), invocation.id());
        }

        for (StandardSearchHit hit : record.hits()) {
            jdbc.sql("""
                    insert into search_hit(id, run_id, canonical_url, title, snippet, published_at,
                        language, fusion_rank, ranking_reasons)
                    values (:id, :runId, :url, :title, :snippet, :publishedAt,
                        :language, :rank, :rankingReasons)
                    """)
                    .param("id", hit.id())
                    .param("runId", hit.runId())
                    .param("url", hit.url())
                    .param("title", hit.title())
                    .param("snippet", hit.snippet())
                    .param("publishedAt", hit.publishedAt())
                    .param("language", hit.language())
                    .param("rank", hit.rank())
                    .param("rankingReasons", json(hit.rankingReasons()))
                    .update();
            for (SearchHitSource source : hit.sources()) {
                UUID invocationId = invocationByProvider.get(source.providerKey() + "@" + source.providerVersion());
                if (invocationId == null) {
                    throw new IllegalStateException("Missing invocation for hit source: " + source.providerKey());
                }
                jdbc.sql("""
                        insert into search_hit_source(hit_id, invocation_id, provider_key, provider_version,
                            provider_rank, provider_score_raw)
                        values (:hitId, :invocationId, :providerKey, :providerVersion, :providerRank, :providerScore)
                        """)
                        .param("hitId", hit.id())
                        .param("invocationId", invocationId)
                        .param("providerKey", source.providerKey())
                        .param("providerVersion", source.providerVersion())
                        .param("providerRank", source.providerRank())
                        .param("providerScore", source.providerScoreRaw())
                        .update();
            }
        }
        jdbc.sql("""
                update budget_ledger set consumed_value = :consumed
                where run_id = :runId and dimension = 'provider_calls'
                """)
                .param("consumed", record.providerCallsConsumed())
                .param("runId", record.queryExecutions().getFirst().derivedQuery().runId())
                .update();
    }

    @Override
    public List<StandardSearchHit> findHits(UUID runId) {
        Map<UUID, MutableSearchHit> hits = new LinkedHashMap<>();
        jdbc.sql("""
                select h.id, h.run_id, h.title, h.canonical_url, h.snippet, h.published_at,
                       h.language, h.fusion_rank,
                       s.provider_key, s.provider_version, s.provider_rank, s.provider_score_raw
                  from search_hit h
                  left join search_hit_source s on s.hit_id = h.id
                 where h.run_id = :runId
                 order by h.fusion_rank, s.provider_rank
                """)
                .param("runId", runId)
                .query(rs -> {
                    while (rs.next()) {
                        UUID hitId = rs.getObject("id", UUID.class);
                        MutableSearchHit hit = hits.get(hitId);
                        if (hit == null) {
                            var published = rs.getTimestamp("published_at");
                            hit = new MutableSearchHit(
                                    hitId,
                                    rsUuid(rs, "run_id"),
                                    rsString(rs, "title"),
                                    rsString(rs, "canonical_url"),
                                    rsString(rs, "snippet"),
                                    published == null ? null : published.toInstant(),
                                    rsString(rs, "language"),
                                    rs.getInt("fusion_rank"));
                            hits.put(hitId, hit);
                        }
                        if (rs.getString("provider_key") != null) {
                            Double rawScore = rs.getObject("provider_score_raw") == null
                                    ? null : rs.getDouble("provider_score_raw");
                            hit.sources.add(new SearchHitSource(rs.getString("provider_key"),
                                    rs.getString("provider_version"), rs.getInt("provider_rank"), rawScore));
                        }
                    }
                    return hits;
                });
        return hits.values().stream().map(MutableSearchHit::immutable).toList();
    }

    @Override
    public int providerCallsConsumed(UUID runId) {
        return jdbc.sql("""
                select consumed_value from budget_ledger
                where run_id = :runId and dimension = 'provider_calls'
                """)
                .param("runId", runId)
                .query(Integer.class)
                .optional()
                .orElse(0);
    }

    private void insertBudget(UUID runId, String dimension, long limit) {
        jdbc.sql("""
                insert into budget_ledger(id, run_id, dimension, limit_value, reserved_value, consumed_value, unit)
                values (:id, :runId, :dimension, :limit, 0, 0, :unit)
                """)
                .param("id", UUID.randomUUID())
                .param("runId", runId)
                .param("dimension", dimension)
                .param("limit", limit)
                .param("unit", dimension)
                .update();
    }

    private void append(RunEvent event) {
        String payload = json(event.redactedPayload());
        jdbc.sql("""
                insert into run_event(id, run_id, event_type, occurred_at, payload_redacted)
                values (:id, :runId, :eventType, :occurredAt, :payload)
                """)
                .param("id", event.eventId())
                .param("runId", event.runId())
                .param("eventType", event.eventType())
                .param("occurredAt", event.occurredAt())
                .param("payload", payload)
                .update();
        jdbc.sql("""
                insert into outbox_event(id, aggregate_type, aggregate_id, event_type, payload, created_at, attempts)
                values (:id, 'RetrievalRun', :runId, :eventType, :payload, :createdAt, 0)
                """)
                .param("id", event.eventId())
                .param("runId", event.runId())
                .param("eventType", event.eventType())
                .param("payload", payload)
                .param("createdAt", event.occurredAt())
                .update();
    }

    private RetrievalRun mapRun(ResultSet rs, int rowNum) throws SQLException {
        return new RetrievalRun(
                rs.getObject("id", UUID.class),
                rs.getObject("tenant_id", UUID.class),
                rs.getObject("project_id", UUID.class),
                rs.getObject("principal_id", UUID.class),
                rs.getString("operation"),
                QueryMode.valueOf(rs.getString("query_mode")),
                RetrievalStatus.valueOf(rs.getString("status")),
                rs.getString("policy_version_id"),
                rs.getString("stop_reason"),
                new BudgetEnvelope(rs.getLong("max_duration_ms"), rs.getInt("max_provider_calls")),
                rs.getString("idempotency_key"),
                rs.getString("request_hash"),
                rs.getTimestamp("created_at").toInstant(),
                rs.getTimestamp("updated_at").toInstant(),
                rs.getLong("version"));
    }

    private String json(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException failure) {
            throw new IllegalArgumentException("Cannot serialize event payload", failure);
        }
    }

    private static UUID rsUuid(ResultSet rs, String column) {
        try {
            return rs.getObject(column, UUID.class);
        } catch (SQLException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static String rsString(ResultSet rs, String column) {
        try {
            return rs.getString(column);
        } catch (SQLException failure) {
            throw new IllegalStateException(failure);
        }
    }

    private static final class MutableSearchHit {
        private final UUID id;
        private final UUID runId;
        private final String title;
        private final String url;
        private final String snippet;
        private final java.time.Instant publishedAt;
        private final String language;
        private final int rank;
        private final List<SearchHitSource> sources = new ArrayList<>();

        private MutableSearchHit(UUID id, UUID runId, String title, String url, String snippet,
                                 java.time.Instant publishedAt, String language, int rank) {
            this.id = id;
            this.runId = runId;
            this.title = title;
            this.url = url;
            this.snippet = snippet;
            this.publishedAt = publishedAt;
            this.language = language;
            this.rank = rank;
        }

        private StandardSearchHit immutable() {
            return new StandardSearchHit(id, runId, title, url, snippet, publishedAt, language, rank,
                    sources, sources.size() > 1
                            ? List.of("provider_rank", "canonical_url_deduplicated")
                            : List.of("provider_rank"));
        }
    }
}
