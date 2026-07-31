package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class SttmGenerationAgent implements GovernanceAgent<List<Models.RequirementValidation>, List<Models.SttmRow>> {
    public String name() {
        return "sttm-generation-agent";
    }

    public List<Models.SttmRow> execute(List<Models.RequirementValidation> inputs) {
        List<Models.SttmRow> rows = new ArrayList<>();
        for (var v : inputs) {
            var r = v.requirement();
            Models.Candidate db = v.databricks().candidates().isEmpty() ? null : v.databricks().candidates().getFirst();
            Models.Candidate col = v.collibra().candidates().isEmpty() ? null : v.collibra().candidates().getFirst();
            String[] loc = db == null ? new String[0] : db.location().split("\\.");
            rows.add(new Models.SttmRow(r.sourceSystem(), r.entityName(), r.attributeName(), loc.length > 0 ? loc[0] : "target_catalog", loc.length > 1 ? loc[1] : "target_schema", loc.length > 2 ? loc[2] : snake(r.entityName()), db == null ? snake(r.attributeName()) : db.name(), r.expectedDataType(), Objects.toString(r.businessRule(), r.attributeDescription()), r.dataQualityRule(), col == null ? null : col.id(), v.gaps().stream().anyMatch(g -> !g.type().equals("REUSE")) ? "CREATE_OR_REVIEW" : "REUSE"));
        }
        return rows;
    }

    private String snake(String s) {
        return s == null ? null : s.trim().replaceAll("([a-z])([A-Z])", "$1_$2").replaceAll("[^a-zA-Z0-9]+", "_").toLowerCase();
    }
}
