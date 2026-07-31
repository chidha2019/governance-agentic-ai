# Implementation Notes

## Workflow states

- `PENDING_REVIEW`: BRD extraction and read-only validation are complete.
- `GENERATED`: reviewer approved and downstream generation agents ran.

## Safety boundary

The generated project does not automatically execute generated Databricks code. The Databricks REST gateway supports
read-only metadata discovery and an explicit SQL submission method, but the orchestration path only generates artifacts.
Enable execution only behind a separate deployment approval workflow.

## Tenant-specific work required

Collibra installations differ in community/domain/asset-type/relation identifiers. Read-only search is implemented.
Write methods deliberately fail until tenant identifiers and governance policies are configured.

## Authentication

The sample accepts bearer tokens for easy startup. Production deployments should use secret management and short-lived
service-principal OAuth tokens.
