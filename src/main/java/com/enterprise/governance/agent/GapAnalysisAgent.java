package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models;
import com.enterprise.governance.model.Models.MatchStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GapAnalysisAgent implements GovernanceAgent<GapAnalysisAgent.Input, List<Models.ValidationGap>> {
    public record Input(Models.ValidationRequirement requirement, Models.SystemValidation collibra,
                        Models.SystemValidation databricks) {
    }

    public String name() {
        return "gap-analysis-agent";
    }

    public List<Models.ValidationGap> execute(Input i) {
        List<Models.ValidationGap> g = new ArrayList<>();
        boolean c = i.collibra().status() == MatchStatus.MATCHED, d = i.databricks().status() == MatchStatus.MATCHED;
        if (c && d)
            g.add(new Models.ValidationGap("REUSE", "Governance and physical assets match", "Approve mapping and reuse existing assets"));
        else if (c)
            g.add(new Models.ValidationGap("PHYSICAL_GAP", "Governed concept exists but no confirmed Databricks implementation", "Create or map Databricks table/column"));
        else if (d)
            g.add(new Models.ValidationGap("GOVERNANCE_GAP", "Physical data exists but no confirmed Collibra governance asset", "Register or relate asset in Collibra"));
        else
            g.add(new Models.ValidationGap("FULL_GAP", "Neither governed nor physical implementation was confirmed", "Create governance assets and Databricks implementation"));
        i.collibra().gaps().forEach(x -> g.add(new Models.ValidationGap("COLLIBRA", x, "Human review")));
        i.databricks().gaps().forEach(x -> g.add(new Models.ValidationGap("DATABRICKS", x, "Human review or target design change")));
        return g;
    }
}
