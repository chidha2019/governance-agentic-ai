package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models.GeneratedArtifact;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UnitTestingAgent implements GovernanceAgent<List<GeneratedArtifact>, List<GeneratedArtifact>> {
    private final ChatClient chat;

    public UnitTestingAgent(ChatClient governanceChatClient) {
        this.chat = governanceChatClient;
    }

    public String name() {
        return "unit-testing-agent";
    }

    public List<GeneratedArtifact> execute(List<GeneratedArtifact> code) {
        String tests = chat.prompt().system("Create pytest tests for the supplied Databricks pipeline code. Include happy path, null, duplicate and transformation tests. Return code only.").user("CODE:\n" + code).call().content();
        return List.of(new GeneratedArtifact("PYTEST", "test_generated_pipeline.py", tests));
    }
}
