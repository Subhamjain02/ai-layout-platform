package com.ailayout.asset_service.asset;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, UUID> {
    List<Asset> findAllByOwnerIdAndProjectIdOrderByCreatedAtDesc(UUID ownerId, UUID projectId);
    List<Asset> findAllByOwnerIdOrderByCreatedAtDesc(UUID ownerId);
    Optional<Asset> findByIdAndOwnerId(UUID id, UUID ownerId);
}
