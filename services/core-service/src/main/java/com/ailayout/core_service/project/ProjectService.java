package com.ailayout.core_service.project;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ailayout.core_service.project.dto.CreateProjectRequest;
import com.ailayout.core_service.project.dto.ProjectResponse;

@Service
public class ProjectService {

    private ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository){
        this.projectRepository = projectRepository;
    }
    
   @Transactional
    public ProjectResponse createProject(CreateProjectRequest request, UUID ownerId){
        String canvasJson = request.canvasJson();
         if(canvasJson == null){
            canvasJson = "{\\\"objects\\\":[]}";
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

         return ProjectResponse.from(
            projectRepository.save(project)
         );

         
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

        return ProjectResponse.from(
                projectRepository.save(project)
        );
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
