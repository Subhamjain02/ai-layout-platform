package com.ailayout.core_service.project;

import com.ailayout.core_service.project.dto.ProjectResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @Test
    void shouldCreateProject() throws Exception {

        UUID projectId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();

        ProjectResponse response =
                new ProjectResponse(
                        projectId,
                        ownerId,
                        "Test Project",
                        "{\"objects\":[]}",
                        OffsetDateTime.now(),
                        OffsetDateTime.now()
                );

        when(projectService.createProject(any(), any()))
                .thenReturn(response);

        mockMvc.perform(
                post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "Test Project",
                                "canvasJson": "{\\"objects\\":[]}"
                            }
                            """)
                        .with(jwt().jwt(jwt -> jwt.subject(ownerId.toString())))
        )
        .andExpect(status().isCreated());
    }

    @Test
    void shouldRejectBlankProjectName() throws Exception {

        mockMvc.perform(
                post("/api/v1/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "name": "",
                                "canvasJson": "{\\"objects\\":[]}"
                            }
                            """)
                        .with(jwt().jwt(jwt -> jwt.subject(UUID.randomUUID().toString())))
        )
        .andExpect(status().isBadRequest());
    }
}
