package com.enterprise.governance.service;

import com.enterprise.governance.agent.*;
import com.enterprise.governance.document.DocumentService.StoredDocument;
import com.enterprise.governance.model.Models.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class GovernanceWorkflowOrchestrator {
    private final RequirementElaborationAgent requirementAgent;
    private final CollibraValidationAgent collibraAgent;
    private final DatabricksValidationAgent databricksAgent;
    private final GapAnalysisAgent gapAgent;
    private final SttmGenerationAgent sttmAgent;
    private final CollibraOntologyUpdateAgent ontologyAgent;
    private final DataQualityRuleAgent dqAgent;
    private final DatabricksCodeGenerationAgent codeAgent;
    private final UnitTestingAgent unitAgent;
    private final DataLineageAgent lineageAgent;
    private final QaTestingAgent qaAgent;
    private final ObservabilityAgent obsAgent;
    private final WorkflowRepository repo;

    public GovernanceWorkflowOrchestrator(RequirementElaborationAgent a, CollibraValidationAgent b, DatabricksValidationAgent c, GapAnalysisAgent d, SttmGenerationAgent e, CollibraOntologyUpdateAgent f, DataQualityRuleAgent g, DatabricksCodeGenerationAgent h, UnitTestingAgent i, DataLineageAgent j, QaTestingAgent k, ObservabilityAgent l, WorkflowRepository r) {
        requirementAgent = a;
        collibraAgent = b;
        databricksAgent = c;
        gapAgent = d;
        sttmAgent = e;
        ontologyAgent = f;
        dqAgent = g;
        codeAgent = h;
        unitAgent = i;
        lineageAgent = j;
        qaAgent = k;
        obsAgent = l;
        repo = r;
    }

    public WorkflowResult analyze(StoredDocument doc) {
        String id = UUID.randomUUID().toString();
        List<AgentTrace> trace = new ArrayList<>();
        ExtractedRequirement req = run(requirementAgent, doc.text(), trace);
        List<ValidationRequirement> flat = flatten(req);
        List<RequirementValidation> validations = new ArrayList<>();
        for (var r : flat) {
            SystemValidation c = run(collibraAgent, r, trace);
            SystemValidation d = run(databricksAgent, r, trace);
            List<ValidationGap> g = run(gapAgent, new GapAnalysisAgent.Input(r, c, d), trace);
            validations.add(new RequirementValidation(r, c, d, g));
        }
        WorkflowResult result = new WorkflowResult(id, WorkflowStatus.PENDING_REVIEW, req, validations, List.of(), List.of(new GeneratedArtifact("SOURCE_DOCUMENT", doc.originalName(), doc.path())), ReviewStatus.PENDING, trace);
        repo.save(result);
        return result;
    }

    public WorkflowResult approveAndGenerate(String id) {
        WorkflowResult current = repo.find(id).orElseThrow();
        List<AgentTrace> trace = new ArrayList<>(current.trace());
        List<SttmRow> sttm = run(sttmAgent, current.validations(), trace);
        List<GeneratedArtifact> artifacts = new ArrayList<>(current.artifacts());
        artifacts.addAll(run(ontologyAgent, current.validations(), trace));
        artifacts.addAll(run(dqAgent, sttm, trace));
        List<GeneratedArtifact> code = run(codeAgent, sttm, trace);
        artifacts.addAll(code);
        artifacts.addAll(run(unitAgent, code, trace));
        artifacts.addAll(run(lineageAgent, sttm, trace));
        artifacts.addAll(run(qaAgent, sttm, trace));
        artifacts.addAll(run(obsAgent, sttm, trace));
        WorkflowResult result = new WorkflowResult(id, WorkflowStatus.GENERATED, current.requirements(), current.validations(), sttm, artifacts, ReviewStatus.APPROVED, trace);
        repo.save(result);
        return result;
    }

    public WorkflowResult reject(String id) {
        var c = repo.find(id).orElseThrow();
        var r = new WorkflowResult(id, WorkflowStatus.PENDING_REVIEW, c.requirements(), c.validations(), c.sttm(), c.artifacts(), ReviewStatus.REJECTED, c.trace());
        repo.save(r);
        return r;
    }

    public Optional<WorkflowResult> get(String id) {
        return repo.find(id);
    }

    private <I, O> O run(GovernanceAgent<I, O> a, I input, List<AgentTrace> trace) {
        Instant s = Instant.now();
        try {
            O out = a.execute(input);
            trace.add(new AgentTrace(a.name(), s, Instant.now(), "SUCCESS", summary(out)));
            return out;
        } catch (Exception e) {
            trace.add(new AgentTrace(a.name(), s, Instant.now(), "FAILED", e.getMessage()));
            throw e;
        }
    }

    private String summary(Object o) {
        return o == null ? "null" : o.getClass().getSimpleName();
    }

    private List<ValidationRequirement> flatten(ExtractedRequirement r) {
        List<ValidationRequirement> out = new ArrayList<>();
        int n = 1;
        for (var e : safe(r.entities())) {
            if (safe(e.attributes()).isEmpty())
                out.add(new ValidationRequirement("REQ-" + n++, r.businessDomain(), e.name(), e.description(), null, null, null, null, first(r.sourceSystems()), null, null));
            for (var a : safe(e.attributes()))
                out.add(new ValidationRequirement("REQ-" + n++, r.businessDomain(), e.name(), e.description(), a.name(), a.description(), a.expectedDataType(), a.mandatory(), a.sourceHint() == null ? first(r.sourceSystems()) : a.sourceHint(), a.transformationRule(), findDq(r, a.name())));
        }
        return out;
    }

    private String findDq(ExtractedRequirement r, String attr) {
        return safe(r.dataQualityRules()).stream().filter(x -> attr != null && attr.equalsIgnoreCase(x.attribute())).map(DataQualityRequirement::ruleDescription).findFirst().orElse(null);
    }

    private <T> List<T> safe(List<T> x) {
        return x == null ? List.of() : x;
    }

    private String first(List<String> x) {
        return x == null || x.isEmpty() ? null : x.getFirst();
    }
}
