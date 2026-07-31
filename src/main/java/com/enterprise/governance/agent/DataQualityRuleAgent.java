package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DataQualityRuleAgent implements GovernanceAgent<List<Models.SttmRow>, List<Models.GeneratedArtifact>> {
    private final ChatClient chat;

    public DataQualityRuleAgent(ChatClient governanceChatClient) {
        this.chat = governanceChatClient;
    }

    public String name() {
        return "data-quality-rule-agent";
    }

    public List<Models.GeneratedArtifact> execute(List<Models.SttmRow> sttm) {
        if (sttm.isEmpty()) return List.of();
        String content = chat.prompt().system("Generate Databricks SQL data-quality checks. Use only supplied STTM fields. Return SQL only.").user("STTM: " + sttm).call().content();
        return List.of(new Models.GeneratedArtifact("SQL", "data_quality_rules.sql", content));
    }
}
