package com.enterprise.governance.gateway;

import com.enterprise.governance.model.Models.Candidate;

import java.util.List;

public interface CollibraGateway {

    List<Candidate> search(String domain, String entity, String attribute);

    String createOrUpdateBusinessTerm(String name, String description, String domain);

    String createDataQualityRule(String name, String description, String assetId);

    void publishLineage(String source, String target, String description);
}
