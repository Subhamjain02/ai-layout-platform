package com.ailayout.core_service.project;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ailayout.core_service.project.dto.AutosaveProjectRequest;
import com.ailayout.core_service.project.dto.CreateProjectRequest;
import com.ailayout.core_service.project.dto.ProjectResponse;
import com.ailayout.core_service.project.dto.ProjectVersionResponse;

@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectVersionRepository projectVersionRepository;

    public ProjectService(ProjectRepository projectRepository, ProjectVersionRepository projectVersionRepository){
        this.projectRepository = projectRepository;
        this.projectVersionRepository = projectVersionRepository;
    }
    
   @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, UUID ownerId){
        String canvasJson = request.canvasJson();
         if(canvasJson == null){
            canvasJson = "{\"objects\":[]}";
         }

         OffsetDateTime now = OffsetDateTime.now();

         Project project = new Project(
            UUID.randomUUID(),
            ownerId,
            request.name(),
            canvasJson,
            now, 
            now
         );

         Project saved = projectRepository.save(project);
         saveVersion(saved);
         return ProjectResponse.from(saved);

         
        }

        @Transactional(readOnly = true)
        public List<ProjectResponse> findAll(UUID ownerId){
         return this.projectRepository.findAllByOwnerIdOrderByUpdatedAtDesc(ownerId).stream().map(ProjectResponse::from).toList();
        }

         @Transactional(readOnly = true)
    public ProjectResponse findById(
            UUID ownerId,
            UUID projectId
    ) {

        Project project = projectRepository
                .findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() ->
                        new ProjectNotFoundException(projectId)
                );

        return ProjectResponse.from(project);
    }

    @Transactional
    public ProjectResponse update(
            UUID ownerId,
            UUID projectId,
            CreateProjectRequest request
    ) {

        Project project = projectRepository
                .findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() ->
                        new ProjectNotFoundException(projectId)
                );

        String canvasJson = request.canvasJson();

        if (canvasJson == null || canvasJson.isBlank()) {
            canvasJson = "{\"objects\":[]}";
        }

        project.update(
                request.name(),
                canvasJson
        );

        Project saved = projectRepository.save(project);
        saveVersion(saved);
        return ProjectResponse.from(saved);
    }

    @Transactional
    public ProjectResponse autosave(UUID ownerId, UUID projectId, AutosaveProjectRequest request) {
        Project project = projectRepository.findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        project.update(request.name() == null || request.name().isBlank() ? project.getName() : request.name(),
                request.canvasJson());
        Project saved = projectRepository.save(project);
        saveVersion(saved);
        return ProjectResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<ProjectVersionResponse> versions(UUID ownerId, UUID projectId) {
        projectRepository.findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() -> new ProjectNotFoundException(projectId));
        return projectVersionRepository.findAllByProjectIdOrderByVersionDesc(projectId).stream()
                .map(ProjectVersionResponse::from).toList();
    }

    private void saveVersion(Project project) {
        int nextVersion = Math.toIntExact(projectVersionRepository.countByProjectId(project.getId()) + 1);
        projectVersionRepository.save(new ProjectVersion(UUID.randomUUID(), project.getId(), nextVersion,
                project.getName(), project.getCanvasJson(), project.getUpdatedAt()));
    }

    @Transactional
    public void delete(
            UUID ownerId,
            UUID projectId
    ) {

        Project project = projectRepository
                .findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() ->
                        new ProjectNotFoundException(projectId)
                );

        projectRepository.delete(project);
    }


}
