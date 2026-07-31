package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models.GeneratedArtifact;
import com.enterprise.governance.model.Models.SttmRow;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DatabricksCodeGenerationAgent implements GovernanceAgent<List<SttmRow>, List<GeneratedArtifact>> {
    private final ChatClient chat;

    public DatabricksCodeGenerationAgent(ChatClient governanceChatClient) {
        this.chat = governanceChatClient;
    }

    public String name() {
        return "databricks-code-generation-agent";
    }

    public List<GeneratedArtifact> execute(List<SttmRow> sttm) {
        String prompt = """
                Generate production-oriented Databricks artifacts from the STTM:
                1. Delta target DDL
                2. Lakeflow Declarative Pipelines Python code using @dp.table and expectations where appropriate
                3. Databricks Asset Bundle databricks.yml
                Do not invent source columns absent from STTM. Separate files using headings: FILE: <name>.
                STTM: %s
                """.formatted(sttm);
        String text = chat.prompt().user(prompt).call().content();
        return List.of(new GeneratedArtifact("DATABRICKS_PIPELINE", "generated_pipeline_bundle.txt", text));
    }
}
