package com.funjson.firesearch.api.retrieval;

import com.funjson.firesearch.api.security.AccessScopeResolver;
import com.funjson.firesearch.entry.application.SubmitSearchCommand;
import com.funjson.firesearch.entry.domain.BudgetEnvelope;
import com.funjson.firesearch.policy.AccessScope;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/v1")
public class RetrievalController {
    private final AccessScopeResolver accessScopeResolver;
    private final RetrievalUseCaseFacade facade;

    public RetrievalController(AccessScopeResolver accessScopeResolver, RetrievalUseCaseFacade facade) {
        this.accessScopeResolver = accessScopeResolver;
        this.facade = facade;
    }

    @PostMapping("/search")
    public ResponseEntity<RetrievalRunResponse> search(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody SearchRequest request
    ) {
        AccessScope scope = accessScopeResolver.resolve(authorization);
        SearchRequest.BudgetRequest budget = request.effectiveBudget();
        var command = new SubmitSearchCommand(
                scope,
                request.query(),
                request.queryMode(),
                new BudgetEnvelope(budget.maxDurationMs(), budget.maxProviderCalls()),
                request.policyRef(),
                idempotencyKey);
        return ResponseEntity.ok(RetrievalRunResponse.from(facade.submit(command)));
    }

    @GetMapping("/retrieval-runs/{runId}")
    public RetrievalRunResponse get(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID runId
    ) {
        AccessScope scope = accessScopeResolver.resolve(authorization);
        return RetrievalRunResponse.from(facade.get(scope.projectId(), runId));
    }

    @PostMapping("/retrieval-runs/{runId}:cancel")
    public RetrievalRunResponse cancel(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @PathVariable UUID runId
    ) {
        AccessScope scope = accessScopeResolver.resolve(authorization);
        return RetrievalRunResponse.from(facade.cancel(scope.projectId(), runId));
    }
}
