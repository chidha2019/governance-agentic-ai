package com.enterprise.governance.controller;

import com.enterprise.governance.document.DocumentService;
import com.enterprise.governance.model.Models.WorkflowResult;
import com.enterprise.governance.service.GovernanceWorkflowOrchestrator;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/workflows")
public class WorkflowController {

    private final DocumentService documents;
    private final GovernanceWorkflowOrchestrator orchestrator;

    public WorkflowController(DocumentService d, GovernanceWorkflowOrchestrator o) {
        documents = d;
        orchestrator = o;
    }

    @PostMapping(value = "/analyze", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public WorkflowResult analyze(@RequestPart("file") @NotNull MultipartFile file) {
        return orchestrator.analyze(documents.storeAndExtract(file));
    }

    @GetMapping("/{id}")
    public WorkflowResult get(@PathVariable String id) {
        return orchestrator.get(id).orElseThrow();
    }

    @PostMapping("/{id}/approve-and-generate")
    public WorkflowResult approve(@PathVariable String id) {
        return orchestrator.approveAndGenerate(id);
    }

    @PostMapping("/{id}/reject")
    public WorkflowResult reject(@PathVariable String id) {
        return orchestrator.reject(id);
    }
}
