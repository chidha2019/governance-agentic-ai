package com.enterprise.governance.agent;

import com.enterprise.governance.gateway.CollibraGateway;
import com.enterprise.governance.gateway.DatabricksGateway;
import com.enterprise.governance.model.Models.GeneratedArtifact;
import com.enterprise.governance.model.Models.SttmRow;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataLineageAgent implements GovernanceAgent<List<SttmRow>, List<GeneratedArtifact>> {
    private final CollibraGateway collibra;
    private final DatabricksGateway databricks;

    public DataLineageAgent(CollibraGateway c, DatabricksGateway d) {
        collibra = c;
        databricks = d;
    }

    public String name() {
        return "data-lineage-agent";
    }

    public List<GeneratedArtifact> execute(List<SttmRow> rows) {
        for (var r : rows) {
            String s = r.sourceSystem() + "." + r.sourceObject() + "." + r.sourceColumn();
            String t = String.join(".", r.targetCatalog(), r.targetSchema(), r.targetTable(), r.targetColumn());
            collibra.publishLineage(s, t, "Generated STTM mapping");
            databricks.publishLineage(s, t, "governance-agent-generated-pipeline");
        }
        return List.of(new GeneratedArtifact("LINEAGE", "lineage-publication.json", "{\"mappings\":" + rows.size() + "}"));
    }
}
