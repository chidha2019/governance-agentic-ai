# Governance Agentic AI — Spring Boot

A controlled multi-agent workflow for:

`BRD upload → requirement extraction → Collibra validation → Databricks validation → gap analysis → human approval → STTM → ontology/DQ/pipeline/test/lineage/QA/observability artifacts`.

## Design principle

The LLM extracts and generates. Collibra and Databricks existence checks are performed by deterministic gateways. Human
approval is mandatory before any generation/write stage.

## Agents included

1. Requirement Elaboration Agent
2. Collibra Validation Agent
3. Databricks Validation Agent
4. Gap Analysis Agent
5. STTM Generation Agent
6. Collibra Ontology Update Agent
7. Data Quality Rule Agent
8. Databricks Code Generation Agent
9. Unit Testing Agent
10. Data Lineage Agent
11. QA/Testing Agent
12. Data Observability Agent

## Run locally

```bash
docker compose up -d
cp .env.example .env
mvn spring-boot:run
```

The default is `INTEGRATIONS_MOCK=true`. A real chat model is still required for requirement extraction and generated
artifacts. Configure either OpenAI or a Databricks OpenAI-compatible serving endpoint.

### OpenAI example

```bash
export AI_CHAT_BASE_URL=https://api.openai.com
export AI_CHAT_COMPLETIONS_PATH=/v1/chat/completions
export AI_CHAT_MODEL=gpt-4o-mini
export DATABRICKS_TOKEN=<OPENAI_API_KEY_FOR_THIS_MODE>
```

### Databricks endpoint example

```bash
export AI_CHAT_BASE_URL=https://dbc-225db046-2c37.cloud.databricks.com
export AI_CHAT_COMPLETIONS_PATH=/serving-endpoints/mas-7caf9135-endpoint/invocations
export AI_CHAT_MODEL=mas-7caf9135-endpoint
export DATABRICKS_TOKEN=<workspace-token>
```

The endpoint must accept and return the OpenAI chat-completions schema for Spring AI's `OpenAiChatModel`. If it is a
Databricks Agent endpoint with a different contract, replace the chat adapter with a dedicated `ChatModel`
implementation.

## API

Analyze a BRD:

```bash
curl -F "file=@sample-brd.docx" http://localhost:8080/api/v1/workflows/analyze
```

Review the returned validation matrix. Approve and generate downstream artifacts:

```bash
curl -X POST http://localhost:8080/api/v1/workflows/<workflow-id>/approve-and-generate
```

Get workflow:

```bash
curl http://localhost:8080/api/v1/workflows/<workflow-id>
```

## Real integration setup

Set `INTEGRATIONS_MOCK=false` and provide:

- `COLLIBRA_BASE_URL`, `COLLIBRA_TOKEN`
- `DATABRICKS_HOST`, `DATABRICKS_TOKEN`
- `DATABRICKS_SQL_WAREHOUSE_ID` for information-schema search

### Important enterprise hardening

- Prefer Databricks OAuth M2M service-principal authentication over PATs.
- Replace static Collibra tokens with your tenant-approved OAuth/secret-management mechanism.
- Configure tenant-specific Collibra asset type, domain, relation and DQ rule IDs before enabling writes.
- Add RBAC and maker/checker authorization around approve-and-generate.
- Persist reviewer edits as immutable decision records.
- Add retry, timeout, circuit breaker and idempotency around external calls.
- Add pagination for all Collibra and Databricks list/search operations in production.
- Run generated code in an isolated validation environment before deployment.
- Never automatically execute generated DDL or pipeline code without approval.

## No embeddings required

This implementation intentionally disables embeddings and vector stores. The BRD is parsed into structured requirements,
then validated against authoritative Collibra and Databricks APIs. Embeddings can later be added only as a secondary
synonym/ranking signal.
