package com.funjson.firesearch.api.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.funjson.firesearch.entry.application.RetrievalExecutor;
import com.funjson.firesearch.entry.application.RetrievalRunApplicationService;
import com.funjson.firesearch.entry.application.MultiProviderRetrievalExecutor;
import com.funjson.firesearch.orchestration.DeterministicQueryPlanner;
import com.funjson.firesearch.persistence.JdbcRetrievalRunStore;
import com.funjson.firesearch.policy.EffectivePolicy;
import com.funjson.firesearch.policy.PolicyResolver;
import com.funjson.firesearch.provider.SearchProvider;
import com.funjson.firesearch.provider.fake.FakeSearchProvider;
import com.funjson.firesearch.provider.fake.SecondaryFakeSearchProvider;
import com.funjson.firesearch.ranking.ReciprocalRankFusion;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.simple.JdbcClient;

import java.time.Clock;

@Configuration
public class SliceOneConfiguration {
    @Bean
    Clock systemClock() {
        return Clock.systemUTC();
    }

    @Bean
    PolicyResolver policyResolver() {
        return (scope, reference) -> {
            if (reference == null || reference.isBlank() || reference.equals("standard-v1")) {
                return EffectivePolicy.standard();
            }
            if (reference.equals("deny-external-v1")) {
                return EffectivePolicy.denyExternal();
            }
            throw new IllegalArgumentException("Unknown policy reference: " + reference);
        };
    }

    @Bean
    SearchProvider primarySearchProvider() {
        return new FakeSearchProvider();
    }

    @Bean
    SearchProvider secondarySearchProvider() {
        return new SecondaryFakeSearchProvider();
    }

    @Bean
    JdbcRetrievalRunStore retrievalRunStore(JdbcClient jdbcClient, ObjectMapper objectMapper) {
        return new JdbcRetrievalRunStore(jdbcClient, objectMapper);
    }

    @Bean
    RetrievalExecutor multiProviderRetrievalExecutor(
            SearchProvider primarySearchProvider,
            SearchProvider secondarySearchProvider,
            JdbcRetrievalRunStore store,
            Clock clock
    ) {
        return new MultiProviderRetrievalExecutor(
                java.util.List.of(primarySearchProvider, secondarySearchProvider),
                new DeterministicQueryPlanner(),
                new ReciprocalRankFusion(),
                store,
                clock);
    }

    @Bean
    RetrievalRunApplicationService retrievalRunApplicationService(
            PolicyResolver policyResolver,
            JdbcRetrievalRunStore runStore,
            RetrievalExecutor executor,
            Clock clock
    ) {
        return new RetrievalRunApplicationService(policyResolver, runStore, runStore, executor, clock);
    }
}
