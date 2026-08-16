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

import com.ailayout.core_service.project.dto.CreateProjectRequest;
import com.ailayout.core_service.project.dto.ProjectResponse;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/projects")
public class ProjectController {
    private final ProjectService projectService;
   
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    private UUID temporaryOwnerId(){
        return UUID.fromString("00000000-0000-0000-0000-000000000001");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request) {
        // Implementation for creating a project
        return projectService.createProject(request, temporaryOwnerId());
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public List<ProjectResponse> getAllProjects(){
        return this.projectService.findAll(temporaryOwnerId());
    }

      @GetMapping("/{projectId}")
    public ProjectResponse findById(
            @PathVariable UUID projectId
    ) {

        return projectService.findById(
                temporaryOwnerId(),
                projectId
        );
    }

    @PutMapping("/{projectId}")
    public ProjectResponse update(
            @PathVariable UUID projectId,
            @Valid @RequestBody CreateProjectRequest request
    ) {

        return projectService.update(
                temporaryOwnerId(),
                projectId,
                request
        );
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID projectId
    ) {

        projectService.delete(
                temporaryOwnerId(),
                projectId
        );
    }
    

}
