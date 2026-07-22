package com.funjson.firesearch.api.retrieval;

import com.funjson.firesearch.entry.application.RetrievalRunApplicationService;
import com.funjson.firesearch.entry.application.RetrievalSubmission;
import com.funjson.firesearch.entry.application.SubmitSearchCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class RetrievalUseCaseFacade {
    private final RetrievalRunApplicationService applicationService;

    public RetrievalUseCaseFacade(RetrievalRunApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Transactional
    public RetrievalSubmission submit(SubmitSearchCommand command) {
        return applicationService.submit(command);
    }

    @Transactional(readOnly = true)
    public RetrievalSubmission get(UUID projectId, UUID runId) {
        return applicationService.get(projectId, runId);
    }

    @Transactional
    public RetrievalSubmission cancel(UUID projectId, UUID runId) {
        return applicationService.cancel(projectId, runId);
    }
}
