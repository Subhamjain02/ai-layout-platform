CREATE TABLE core.project_versions (
    id UUID PRIMARY KEY,
    project_id UUID NOT NULL REFERENCES core.projects(id) ON DELETE CASCADE,
    version INTEGER NOT NULL,
    name VARCHAR(255) NOT NULL,
    canvas_json JSONB NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_project_versions_project_version UNIQUE (project_id, version)
);

CREATE INDEX idx_project_versions_project_id_version
    ON core.project_versions(project_id, version DESC);