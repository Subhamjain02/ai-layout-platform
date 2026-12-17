package com.ailayout.core_service.project;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "projects", schema = "core")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Project {
    
    @Id
    private UUID id;

    @Column(name="owner_id", nullable = false)
    private UUID ownerId;

    @Column(nullable = false)
    private String name;

    @Column(name = "canvas_json", nullable = false, columnDefinition="jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String canvasJson;

    @Column(name = "created_at", nullable=false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable=false)
    private OffsetDateTime updatedAt;

    public Project(UUID id, UUID ownerId, String name, String canvasJson, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.canvasJson = canvasJson;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public void update(String name, String canvasJson) {
        this.name = name;
        this.canvasJson = canvasJson;
        this.updatedAt = OffsetDateTime.now();
    }
}
