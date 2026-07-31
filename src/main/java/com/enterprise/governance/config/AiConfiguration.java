package com.enterprise.governance.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class AiConfiguration {
    @Bean
    ChatClient governanceChatClient(ChatClient.Builder builder) {
        return builder.defaultSystem("""
                You are an enterprise data-governance implementation assistant.
                Never claim an asset exists unless a connected system returned it.
                Preserve requirement terminology and mark uncertainty explicitly.
                Return concise, implementation-ready output.
                """).build();
    }
}
