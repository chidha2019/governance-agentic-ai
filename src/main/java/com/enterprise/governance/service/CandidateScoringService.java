package com.enterprise.governance.service;


import com.enterprise.governance.model.Models;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CandidateScoringService {
    public Models.Candidate score(Models.ValidationRequirement r, Models.Candidate c) {
        double score = 0;
        String expected = normalize(r.attributeName() == null || r.attributeName().isBlank() ? r.entityName() : r.attributeName());
        String actual = normalize(c.name());
        if (expected.equals(actual)) score += 55;
        else if (actual.contains(expected) || expected.contains(actual)) score += 35;
        Set<String> expectedTokens = tokens(r.entityName() + " " + Objects.toString(r.attributeName(), ""));
        Set<String> actualTokens = tokens(c.name() + " " + Objects.toString(c.description(), ""));
        Set<String> intersection = new HashSet<>(expectedTokens);
        intersection.retainAll(actualTokens);
        if (!expectedTokens.isEmpty()) score += 20.0 * intersection.size() / expectedTokens.size();
        if (r.domain() != null && c.location() != null && normalize(c.location()).contains(normalize(r.domain())))
            score += 10;
        if (compatible(r.expectedDataType(), c.dataType())) score += 10;
        if (r.mandatory() != null && c.nullable() != null && r.mandatory().equals(!c.nullable())) score += 5;
        return new Models.Candidate(c.system(), c.id(), c.name(), c.type(), c.location(), c.description(), c.dataType(), c.nullable(), c.status(), Math.min(100, score), c.evidence());
    }

    public Models.MatchStatus classify(List<Models.Candidate> c) {
        if (c.isEmpty()) return Models.MatchStatus.NOT_FOUND;
        double first = c.getFirst().score();
        if (c.size() > 1 && Math.abs(first - c.get(1).score()) <= 5 && first >= 60) return Models.MatchStatus.AMBIGUOUS;
        if (first >= 85) return Models.MatchStatus.MATCHED;
        if (first >= 60) return Models.MatchStatus.PARTIAL_MATCH;
        return Models.MatchStatus.NOT_FOUND;
    }

    private boolean compatible(String e, String a) {
        if (e == null || e.isBlank() || a == null || a.isBlank()) return false;
        String x = normalize(e), y = normalize(a);
        if (x.equals(y)) return true;
        return switch (x) {
            case "string" -> Set.of("varchar", "char", "string").contains(y);
            case "integer", "int" -> Set.of("int", "integer", "bigint", "smallint").contains(y);
            case "decimal", "numeric" -> Set.of("decimal", "numeric", "double", "float").contains(y);
            case "date" -> Set.of("date", "timestamp").contains(y);
            default -> false;
        };
    }

    private static String normalize(String s) {
        return s == null ? "" : s.toLowerCase().replaceAll("[^a-z0-9]", "");
    }

    private static Set<String> tokens(String s) {
        return new HashSet<>(Arrays.asList((s == null ? "" : s.toLowerCase()).split("[^a-z0-9]+")));
    }
}
