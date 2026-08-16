package com.ailayout.core_service.project.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

import com.ailayout.core_service.project.Project;

public record ProjectResponse(
    UUID id,
    UUID ownerId,
    String name,
    String canvasJson,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
    public static ProjectResponse from(Project project) {
        return new ProjectResponse(
            project.getId(),
            project.getOwnerId(),
            project.getName(),
            project.getCanvasJson(),
            project.getCreatedAt(),
            project.getUpdatedAt()
        );
    }
}