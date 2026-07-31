package com.enterprise.governance.agent;

import com.enterprise.governance.gateway.DatabricksGateway;
import com.enterprise.governance.model.Models;
import com.enterprise.governance.model.Models.MatchStatus;
import com.enterprise.governance.service.CandidateScoringService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class DatabricksValidationAgent implements GovernanceAgent<Models.ValidationRequirement, Models.SystemValidation> {
    private final DatabricksGateway gateway;
    private final CandidateScoringService scoring;

    public DatabricksValidationAgent(DatabricksGateway gateway, CandidateScoringService scoring) {
        this.gateway = gateway;
        this.scoring = scoring;
    }

    public String name() {
        return "databricks-validation-agent";
    }

    public Models.SystemValidation execute(Models.ValidationRequirement r) {
        List<Models.Candidate> cs = gateway.search(r.entityName(), r.attributeName()).stream().map(c -> scoring.score(r, c)).sorted(Comparator.comparingDouble(Models.Candidate::score).reversed()).toList();
        MatchStatus status = scoring.classify(cs);
        List<String> gaps = new ArrayList<>();
        if (status == MatchStatus.NOT_FOUND) gaps.add("No physical Databricks object found");
        if (!cs.isEmpty() && r.expectedDataType() != null && cs.getFirst().dataType() != null && cs.getFirst().score() < 85)
            gaps.add("Review data type and semantic compatibility");
        if (!cs.isEmpty() && Boolean.TRUE.equals(r.mandatory()) && Boolean.TRUE.equals(cs.getFirst().nullable()))
            gaps.add("Required attribute maps to a nullable column");
        return new Models.SystemValidation("DATABRICKS", status, cs, gaps);
    }
}
