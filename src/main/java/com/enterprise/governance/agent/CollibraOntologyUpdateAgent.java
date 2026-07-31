package com.enterprise.governance.agent;

import com.enterprise.governance.gateway.CollibraGateway;
import com.enterprise.governance.model.Models.GeneratedArtifact;
import com.enterprise.governance.model.Models.MatchStatus;
import com.enterprise.governance.model.Models.RequirementValidation;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CollibraOntologyUpdateAgent implements GovernanceAgent<List<RequirementValidation>, List<GeneratedArtifact>> {
    private final CollibraGateway gateway;

    public CollibraOntologyUpdateAgent(CollibraGateway gateway) {
        this.gateway = gateway;
    }

    public String name() {
        return "collibra-ontology-update-agent";
    }

    public List<GeneratedArtifact> execute(List<RequirementValidation> vals) {
        List<GeneratedArtifact> out = new ArrayList<>();
        for (var v : vals)
            if (v.collibra().status() == MatchStatus.NOT_FOUND) {
                var r = v.requirement();
                String id = gateway.createOrUpdateBusinessTerm(r.attributeName() == null ? r.entityName() : r.attributeName(), r.attributeDescription(), r.domain());
                out.add(new GeneratedArtifact("COLLIBRA_TERM", id, "Created/updated governed term"));
            }
        return out;
    }
}
