package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models.GeneratedArtifact;
import com.enterprise.governance.model.Models.SttmRow;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ObservabilityAgent implements GovernanceAgent<List<SttmRow>, List<GeneratedArtifact>> {
    public String name() {
        return "data-observability-agent";
    }

    public List<GeneratedArtifact> execute(List<SttmRow> rows) {
        String yaml = """
                metrics:
                  - pipeline_run_status
                  - input_row_count
                  - output_row_count
                  - rejected_row_count
                  - data_quality_pass_rate
                  - freshness_lag_seconds
                alerts:
                  - name: pipeline_failure
                    condition: pipeline_run_status == 0
                  - name: dq_breach
                    condition: data_quality_pass_rate < 0.99
                """;
        return List.of(new GeneratedArtifact("OBSERVABILITY", "observability-contract.yml", yaml));
    }
}
