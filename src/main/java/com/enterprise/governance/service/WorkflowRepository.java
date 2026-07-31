package com.enterprise.governance.service;

import com.enterprise.governance.model.Models.WorkflowResult;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public class WorkflowRepository {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public WorkflowRepository(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    public void save(WorkflowResult r) {
        try {
            String json = mapper.writeValueAsString(r);
            jdbc.update("INSERT INTO governance_workflow(id,status,payload,updated_at) VALUES (?,?,?::jsonb,?) ON CONFLICT(id) DO UPDATE SET status=excluded.status,payload=excluded.payload,updated_at=excluded.updated_at", r.workflowId(), r.status().name(), json, Instant.now());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to persist workflow", e);
        }
    }

    public Optional<WorkflowResult> find(String id) {
        return jdbc.query("SELECT payload::text FROM governance_workflow WHERE id=?", rs -> {
            if (!rs.next()) return Optional.empty();
            try {
                return Optional.of(mapper.readValue(rs.getString(1), WorkflowResult.class));
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }, id);
    }
}
