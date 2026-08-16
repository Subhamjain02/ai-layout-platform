package com.ailayout.core_service.project;

import java.time.OffsetDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "projects", schema = "core")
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

    public Project() {
    }

    public Project(UUID id, UUID ownerId, String name, String canvasJson, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.canvasJson = canvasJson;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(UUID ownerId) {
        this.ownerId = ownerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCanvasJson() {
        return canvasJson;
    }

    public void setCanvasJson(String canvasJson) {
        this.canvasJson = canvasJson;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void update(String name, String canvasJson) {
        this.name = name;
        this.canvasJson = canvasJson;
        this.updatedAt = OffsetDateTime.now();
    }
}
