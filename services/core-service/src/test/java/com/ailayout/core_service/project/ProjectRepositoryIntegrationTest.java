package com.ailayout.core_service.project;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class ProjectRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17")
                    .withDatabaseName("ailayout")
                    .withUsername("ailayout")
                    .withPassword("test_password");

    @Autowired
    private ProjectRepository projectRepository;

    @Test
    void shouldSaveAndRetrieveProject() {

        UUID ownerId = UUID.randomUUID();

        Project project = new Project(
                UUID.randomUUID(),
                ownerId,
                "Integration Test Project",
                "{\"objects\":[]}",
                java.time.OffsetDateTime.now(),
                java.time.OffsetDateTime.now()
        );

        Project saved = projectRepository.save(project);

        assertThat(saved.getId())
                .isEqualTo(project.getId());

        assertThat(saved.getName())
                .isEqualTo("Integration Test Project");

        Project retrieved =
                projectRepository
                        .findByIdAndOwnerId(
                                project.getId(),
                                ownerId
                        )
                        .orElseThrow();

        assertThat(retrieved.getName())
                .isEqualTo("Integration Test Project");
    }
}
