package com.ailayout.core_service.project.dto;

import jakarta.validation.constraints.NotBlank;

public record AutosaveProjectRequest(
        String name,
        @NotBlank String canvasJson) {
}
