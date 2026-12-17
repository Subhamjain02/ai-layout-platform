package com.ailayout.core_service.project;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import com.ailayout.core_service.project.dto.AutosaveProjectRequest;
import com.ailayout.core_service.project.dto.CreateProjectRequest;
import com.ailayout.core_service.project.dto.ProjectResponse;
import com.ailayout.core_service.project.dto.ProjectVersionResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;
   
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    private UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request, @AuthenticationPrincipal Jwt jwt) {
        return projectService.createProject(request, ownerId(jwt));
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProjectResponse> getAllProjects(@AuthenticationPrincipal Jwt jwt){
        return this.projectService.findAll(ownerId(jwt));
    }

      @GetMapping("/{projectId}")
    public ProjectResponse findById(
            @PathVariable UUID projectId, @AuthenticationPrincipal Jwt jwt
    ) {

        return projectService.findById(
                ownerId(jwt),
                projectId
        );
    }

    @PutMapping("/{projectId}")
    public ProjectResponse update(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateProjectRequest request, @AuthenticationPrincipal Jwt jwt
    ) {

        return projectService.update(
                ownerId(jwt),
                projectId,
                request
        );
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID projectId, @AuthenticationPrincipal Jwt jwt
    ) {

        projectService.delete(
                ownerId(jwt),
                projectId
        );
    }

    @PostMapping("/{projectId}/autosave")
    public ProjectResponse autosave(@PathVariable UUID projectId, @Valid @RequestBody AutosaveProjectRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return projectService.autosave(ownerId(jwt), projectId, request);
    }

    @GetMapping("/{projectId}/versions")
    public List<ProjectVersionResponse> versions(@PathVariable UUID projectId, @AuthenticationPrincipal Jwt jwt) {
        return projectService.versions(ownerId(jwt), projectId);
    }
    

}
