package com.enterprise.governance.agent;

import com.enterprise.governance.model.Models.ExtractedRequirement;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class RequirementElaborationAgent implements GovernanceAgent<String, ExtractedRequirement> {
    private final ChatClient chatClient;

    public RequirementElaborationAgent(ChatClient governanceChatClient) {
        this.chatClient = governanceChatClient;
    }

    @Override
    public String name() {
        return "requirement-elaboration-agent";
    }

    @Override
    public ExtractedRequirement execute(String brdText) {
        return chatClient.prompt()
                .system("""
                        Extract a structured functional specification from the BRD.
                        Extract project, domain, objective, entities, attributes, data types, mandatory flags,
                        source hints, transformations, business rules, data-quality rules, outputs and open questions.
                        Do not invent physical tables, columns, Collibra assets, owners or lineage.
                        """)
                .user(u -> u.text("BRD CONTENT:\n{brd}").param("brd", brdText))
                .call().entity(ExtractedRequirement.class);
    }
}
