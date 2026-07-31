package com.enterprise.governance.gateway;

import com.enterprise.governance.model.Models.Candidate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "app.integrations.mock", havingValue = "false")
public class CollibraRestGateway implements CollibraGateway {
    private final RestClient client;

    public CollibraRestGateway(RestClient.Builder builder,
                               @Value("${collibra.base-url}") String baseUrl,
                               @Value("${collibra.token}") String token) {
        this.client = builder.baseUrl(baseUrl + "/rest/2.0")
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + token).build();
    }

    @Override
    public List<Candidate> search(String domain, String entity, String attribute) {
        String q = attribute == null || attribute.isBlank() ? entity : attribute;
        AssetPage page = client.get().uri(u -> u.path("/assets")
                        .queryParam("name", q).queryParam("limit", 50).build())
                .retrieve().body(AssetPage.class);
        if (page == null || page.results() == null) return List.of();
        return page.results().stream().map(a -> new Candidate("COLLIBRA", a.id(), a.name(),
                a.type() == null ? "Asset" : a.type().name(),
                a.domain() == null ? domain : a.domain().name(), a.description(), null, null,
                a.status() == null ? null : a.status().name(), 0, Map.of("raw", a))).toList();
    }

    @Override
    public String createOrUpdateBusinessTerm(String name, String description, String domain) {
        throw new UnsupportedOperationException("Configure tenant-specific Collibra asset type/domain IDs before enabling writes");
    }

    @Override
    public String createDataQualityRule(String name, String description, String assetId) {
        throw new UnsupportedOperationException("Configure Collibra DQ asset model before enabling writes");
    }

    @Override
    public void publishLineage(String source, String target, String description) {
        throw new UnsupportedOperationException("Configure Collibra relation type IDs before enabling writes");
    }

    record AssetPage(List<Asset> results) {
    }

    record Asset(String id, String name, NamedRef type, NamedRef domain, NamedRef status, String description) {
    }

    record NamedRef(String id, String name) {
    }
}
