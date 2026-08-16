CREATE SCHEMA IF NOT EXISTS core;

CREATE TABLE IF NOT EXISTS core.projects(
    id UUID PRIMARY KEY,
    owner_id UUID NOT NULL,
    name VARCHAR(255) NOT NULL,
    canvas_json JSONB NOT NULL DEFAULT '{}'::jsonb,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_projects_owner_id
  ON core.projects(owner_id);
  