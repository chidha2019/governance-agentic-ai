CREATE TABLE IF NOT EXISTS governance_workflow (
  id VARCHAR(64) PRIMARY KEY,
  status VARCHAR(64) NOT NULL,
  payload JSONB NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX IF NOT EXISTS idx_governance_workflow_status ON governance_workflow(status);
