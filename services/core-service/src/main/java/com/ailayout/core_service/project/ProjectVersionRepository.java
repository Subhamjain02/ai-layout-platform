package com.ailayout.core_service.project;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectVersionRepository extends JpaRepository<ProjectVersion, UUID> {

    List<ProjectVersion> findAllByProjectIdOrderByVersionDesc(UUID projectId);

    long countByProjectId(UUID projectId);
}
