package com.funjson.firesearch.entry.application;

import com.funjson.firesearch.orchestration.DerivedQuery;

public record QueryExecutionRecord(DerivedQuery derivedQuery, ProviderInvocationRecord invocation) {
}
