package com.enterprise.governance.gateway;

import com.enterprise.governance.model.Models.Candidate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(name = "app.integrations.mock", havingValue = "true", matchIfMissing = true)
public class MockGateways {
    @Bean
    CollibraGateway mockCollibraGateway() {
        return new CollibraGateway() {
            public List<Candidate> search(String domain, String entity, String attribute) {
                String name = attribute == null || attribute.isBlank() ? entity : attribute;
                return name.toLowerCase().contains("customer") ? List.of(new Candidate("COLLIBRA", "COL-1001", name, "Business Term", domain, "Mock governed term", null, null, "Accepted", 0, Map.of("mock", true))) : List.of();
            }

            public String createOrUpdateBusinessTerm(String n, String d, String domain) {
                return "MOCK-COL-" + UUID.randomUUID();
            }

            public String createDataQualityRule(String n, String d, String id) {
                return "MOCK-DQ-" + UUID.randomUUID();
            }

            public void publishLineage(String s, String t, String d) {
            }
        };
    }

    @Bean
    DatabricksGateway mockDatabricksGateway() {
        return new DatabricksGateway() {
            public List<Candidate> search(String entity, String attribute) {
                if (entity.toLowerCase().contains("customer"))
                    return List.of(new Candidate("DATABRICKS", "main.curated.customer." + attribute, attribute, "COLUMN", "main.curated.customer", "Mock column", "STRING", true, "ACTIVE", 0, Map.of("mock", true)));
                return List.of();
            }

            public String submitSql(String sql) {
                return "MOCK-STMT-" + UUID.randomUUID();
            }

            public String createPipeline(String n, String p) {
                return "MOCK-PIPE-" + UUID.randomUUID();
            }

            public void publishLineage(String s, String t, String p) {
            }
        };
    }
}
