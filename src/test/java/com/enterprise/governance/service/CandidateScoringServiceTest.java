package com.enterprise.governance.service;

import com.enterprise.governance.model.Models.Candidate;
import com.enterprise.governance.model.Models.ValidationRequirement;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CandidateScoringServiceTest {
    private final CandidateScoringService service = new CandidateScoringService();

    @Test
    void exactAttributeAndTypeScoresHigh() {
        var r = new ValidationRequirement("R1", "Customer", "Customer", null, "customer_id", null, "STRING", true, null, null, null);
        var c = new Candidate("DATABRICKS", "1", "customer_id", "COLUMN", "main.customer.customer", null, "STRING", false, "ACTIVE", 0, Map.of());
        assertThat(service.score(r, c).score()).isGreaterThanOrEqualTo(70);
    }
}
