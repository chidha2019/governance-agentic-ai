package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models.GeneratedArtifact;
import com.enterprise.governance.model.Models.SttmRow;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QaTestingAgent implements GovernanceAgent<List<SttmRow>, List<GeneratedArtifact>> {
    private final ChatClient chat;

    public QaTestingAgent(ChatClient governanceChatClient) {
        this.chat = governanceChatClient;
    }

    public String name() {
        return "qa-testing-agent";
    }

    public List<GeneratedArtifact> execute(List<SttmRow> rows) {
        String md = chat.prompt().system("Generate traceable functional, regression and reconciliation test cases from STTM. Return Markdown table.").user("STTM: " + rows).call().content();
        return List.of(new GeneratedArtifact("QA_TEST_PLAN", "qa_test_plan.md", md));
    }
}
