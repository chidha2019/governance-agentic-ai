package com.enterprise.governance.agent;

import com.enterprise.governance.gateway.CollibraGateway;
import com.enterprise.governance.model.Models;
import com.enterprise.governance.model.Models.MatchStatus;
import com.enterprise.governance.service.CandidateScoringService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
public class CollibraValidationAgent implements GovernanceAgent<Models.ValidationRequirement, Models.SystemValidation> {
    private final CollibraGateway gateway;
    private final CandidateScoringService scoring;

    public CollibraValidationAgent(CollibraGateway gateway, CandidateScoringService scoring) {
        this.gateway = gateway;
        this.scoring = scoring;
    }

    public String name() {
        return "collibra-validation-agent";
    }

    public Models.SystemValidation execute(Models.ValidationRequirement r) {
        List<Models.Candidate> cs = gateway.search(r.domain(), r.entityName(), r.attributeName()).stream().map(c -> scoring.score(r, c)).sorted(Comparator.comparingDouble(Models.Candidate::score).reversed()).toList();
        MatchStatus status = scoring.classify(cs);
        List<String> gaps = new ArrayList<>();
        if (status == MatchStatus.NOT_FOUND) gaps.add("No governed Collibra asset found");
        if (!cs.isEmpty() && (cs.getFirst().status() == null || !Set.of("Accepted", "Approved", "ACTIVE").contains(cs.getFirst().status())))
            gaps.add("Best asset is not in an approved lifecycle state");
        return new Models.SystemValidation("COLLIBRA", status, cs, gaps);
    }
}
