package com.funjson.firesearch.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RetrievalApiIntegrationTest {
    private static final String AUTH = "Bearer test-api-key";

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired JdbcClient jdbcClient;

    @Test
    void searchCreatesTerminalRunAndOutboxEvents() throws Exception {
        String body = searchBody("agent web search", "standard-v1", 1_000, 1);
        String response = mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "search-success-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.stop_reason").value("search_completed"))
                .andExpect(jsonPath("$.results.length()").value(2))
                .andExpect(jsonPath("$.results[0].url").value("https://docs.example.com/fire-search/provider"))
                .andExpect(jsonPath("$.results[0].source_providers.length()").value(2))
                .andReturn().getResponse().getContentAsString();

        JsonNode json = objectMapper.readTree(response);
        String runId = json.get("run_id").asText();
        Integer eventCount = jdbcClient.sql("select count(*) from outbox_event where aggregate_id = cast(:id as uuid)")
                .param("id", runId)
                .query(Integer.class)
                .single();
        assertThat(eventCount).isEqualTo(3);
        assertThat(count("derived_query", runId)).isEqualTo(1);
        assertThat(count("provider_invocation", runId)).isEqualTo(1);
        assertThat(count("search_hit", runId)).isEqualTo(2);
        Integer sourceCount = jdbcClient.sql("""
                        select count(*) from search_hit_source s
                        join search_hit h on h.id = s.hit_id
                        where h.run_id = cast(:id as uuid)
                        """)
                .param("id", runId).query(Integer.class).single();
        assertThat(sourceCount).isEqualTo(3);
        String storedQuery = jdbcClient.sql("""
                        select query_ciphertext from retrieval_request_snapshot
                        where run_id = cast(:id as uuid)
                        """)
                .param("id", runId).query(String.class).optional().orElse(null);
        assertThat(storedQuery).isNull();

        mockMvc.perform(get("/v1/retrieval-runs/{runId}", runId).header("Authorization", AUTH))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.run_id").value(runId))
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    void sameIdempotencyKeyReturnsSameRunAndDifferentPayloadConflicts() throws Exception {
        String first = mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "idempotency-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("same", "standard-v1", 1_000, 1)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String second = mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "idempotency-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("same", "standard-v1", 1_000, 1)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertThat(objectMapper.readTree(first).get("run_id").asText())
                .isEqualTo(objectMapper.readTree(second).get("run_id").asText());
        assertThat(objectMapper.readTree(second).get("results").size()).isEqualTo(2);

        mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "idempotency-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("different", "standard-v1", 1_000, 1)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("idempotency_conflict"));
    }

    @Test
    void policyDenialAndZeroBudgetProduceTruthfulTerminalStates() throws Exception {
        mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "deny-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("denied", "deny-external-v1", 1_000, 1)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("rejected"))
                .andExpect(jsonPath("$.stop_reason").value("external_access_denied"));

        mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "budget-0")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("budget", "standard-v1", 0, 0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("partial"))
                .andExpect(jsonPath("$.stop_reason").value("budget_exhausted"));
    }

    @Test
    void invalidOrMissingApiKeyIsRejected() throws Exception {
        mockMvc.perform(post("/v1/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("unauthorized", "standard-v1", 1_000, 1)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("unauthorized"));
    }

    @Test
    void twoProvidersUseRrfAndPrimaryFailureProducesDegradedFallback() throws Exception {
        mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "multi-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("multi provider", "standard-v1", 2_000, 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.usage.provider_calls_consumed").value(2))
                .andExpect(jsonPath("$.results.length()").value(3))
                .andExpect(jsonPath("$.results[0].url").value("https://example.com/research/evidence-first"))
                .andExpect(jsonPath("$.results[0].ranking_reasons[1]").value("multi_source_match"));

        mockMvc.perform(post("/v1/search")
                        .header("Authorization", AUTH)
                        .header("Idempotency-Key", "fallback-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(searchBody("primary failure", "standard-v1", 2_000, 2)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("degraded"))
                .andExpect(jsonPath("$.stop_reason").value("provider_fallback_completed"))
                .andExpect(jsonPath("$.usage.provider_calls_consumed").value(2))
                .andExpect(jsonPath("$.results.length()").value(2));
    }

    private String searchBody(String query, String policy, long duration, int calls) {
        return """
                {
                  "query": "%s",
                  "query_mode": "exact",
                  "policy_ref": "%s",
                  "budget": {"max_duration_ms": %d, "max_provider_calls": %d}
                }
                """.formatted(query, policy, duration, calls);
    }

    private int count(String table, String runId) {
        return jdbcClient.sql("select count(*) from " + table + " where run_id = cast(:id as uuid)")
                .param("id", runId)
                .query(Integer.class)
                .single();
    }
}
