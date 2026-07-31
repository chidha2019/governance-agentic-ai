package com.enterprise.governance.gateway;

import com.enterprise.governance.model.Models.Candidate;

import java.util.List;

public interface DatabricksGateway {
    List<Candidate> search(String entity, String attribute);

    String submitSql(String sql);

    String createPipeline(String name, String notebookPath);

    void publishLineage(String source, String target, String processName);
}
