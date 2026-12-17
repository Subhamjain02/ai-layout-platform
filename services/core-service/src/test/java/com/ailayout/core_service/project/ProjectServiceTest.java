package com.ailayout.core_service.project;

import com.ailayout.core_service.project.dto.CreateProjectRequest;
import com.ailayout.core_service.project.dto.ProjectResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectVersionRepository projectVersionRepository;

    private ProjectService projectService;

    @BeforeEach
    void setUp() {
        projectService = new ProjectService(projectRepository, projectVersionRepository);
    }

    @Test
    void shouldCreateProject() {

        UUID ownerId = UUID.randomUUID();

        CreateProjectRequest request =
                new CreateProjectRequest(
                        "Test Project",
                        "{\"objects\":[]}"
                );

        when(projectRepository.save(any(Project.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        when(projectVersionRepository.countByProjectId(any())).thenReturn(0L);

        ProjectResponse response =
                projectService.createProject(request, ownerId);

        assertThat(response.name())
                .isEqualTo("Test Project");

        assertThat(response.ownerId())
                .isEqualTo(ownerId);

        assertThat(response.canvasJson())
                .isEqualTo("{\"objects\":[]}");
    }
}
