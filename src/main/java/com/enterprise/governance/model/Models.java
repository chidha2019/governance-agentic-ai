package com.enterprise.governance.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class Models {
    private Models() {
    }

    public enum MatchStatus {MATCHED, PARTIAL_MATCH, AMBIGUOUS, CONFLICT, NOT_FOUND}

    public enum ReviewStatus {PENDING, APPROVED, REJECTED, CHANGES_REQUESTED}

    public enum WorkflowStatus {UPLOADED, EXTRACTED, VALIDATED, PENDING_REVIEW, APPROVED, GENERATED, FAILED}

    public record AttributeRequirement(String name, String description, String expectedDataType, Boolean mandatory,
                                       String sourceHint, String transformationRule) {
    }

    public record EntityRequirement(String name, String description, List<AttributeRequirement> attributes) {
    }

    public record BusinessRule(String name, String description, String expression) {
    }

    public record DataQualityRequirement(String entity, String attribute, String ruleType, String ruleDescription,
                                         String threshold) {
    }

    public record ExtractedRequirement(String projectName, String businessDomain, String objective,
                                       List<EntityRequirement> entities, List<BusinessRule> businessRules,
                                       List<DataQualityRequirement> dataQualityRules, List<String> sourceSystems,
                                       List<String> expectedOutputs, List<String> openQuestions) {
    }

    public record ValidationRequirement(String requirementId, String domain, String entityName,
                                        String entityDescription, String attributeName, String attributeDescription,
                                        String expectedDataType, Boolean mandatory, String sourceSystem,
                                        String businessRule, String dataQualityRule) {
    }

    public record Candidate(String system, String id, String name, String type, String location, String description,
                            String dataType, Boolean nullable, String status, double score,
                            Map<String, Object> evidence) {
    }

    public record SystemValidation(String system, MatchStatus status, List<Candidate> candidates, List<String> gaps) {
    }

    public record ValidationGap(String type, String description, String recommendedAction) {
    }

    public record RequirementValidation(ValidationRequirement requirement, SystemValidation collibra,
                                        SystemValidation databricks, List<ValidationGap> gaps) {
    }

    public record SttmRow(String sourceSystem, String sourceObject, String sourceColumn, String targetCatalog,
                          String targetSchema, String targetTable, String targetColumn, String targetDataType,
                          String transformation, String dqRule, String businessTermId, String decision) {
    }

    public record GeneratedArtifact(String type, String name, String content) {
    }

    public record AgentTrace(String agent, Instant startedAt, Instant completedAt, String status, String summary) {
    }

    public record WorkflowResult(String workflowId, WorkflowStatus status, ExtractedRequirement requirements,
                                 List<RequirementValidation> validations, List<SttmRow> sttm,
                                 List<GeneratedArtifact> artifacts, ReviewStatus reviewStatus, List<AgentTrace> trace) {
    }
}
