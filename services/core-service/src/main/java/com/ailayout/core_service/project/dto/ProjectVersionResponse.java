package com.ailayout.core_service.project.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ailayout.core_service.project.ProjectVersion;

public record ProjectVersionResponse(
        UUID id,
        int version,
        String name,
        String canvasJson,
        OffsetDateTime createdAt) {

    public static ProjectVersionResponse from(ProjectVersion version) {
        return new ProjectVersionResponse(version.getId(), version.getVersion(), version.getName(),
                version.getCanvasJson(), version.getCreatedAt());
    }
}
