package com.ailayout.core_service.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(
    
    @NotBlank
    @Size(max = 255)
    String name,
    String canvasJson

){}
