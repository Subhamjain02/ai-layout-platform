package com.ailayout.asset_service.asset;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AssetResponse(UUID id, UUID projectId, String originalFilename, String contentType,
        long sizeBytes, AssetStatus status, OffsetDateTime createdAt) {
    static AssetResponse from(Asset asset) {
        return new AssetResponse(asset.getId(), asset.getProjectId(), asset.getOriginalFilename(),
                asset.getContentType(), asset.getSizeBytes(), asset.getStatus(), asset.getCreatedAt());
    }
}
