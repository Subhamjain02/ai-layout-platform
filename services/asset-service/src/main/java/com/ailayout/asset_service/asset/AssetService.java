package com.ailayout.asset_service.asset;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.ailayout.asset_service.storage.ObjectStorage;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AssetService {
    private final AssetRepository assetRepository;
    private final ObjectStorage storage;

    @Transactional
    public AssetResponse upload(UUID ownerId, UUID projectId, MultipartFile file) {
        if (file.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        UUID id = UUID.randomUUID();
        String filename = safeFilename(file.getOriginalFilename());
        String objectKey = ownerId + "/" + id + "/" + filename;
        OffsetDateTime now = OffsetDateTime.now();
        try {
            storage.store(objectKey, file);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not store file", exception);
        }
        Asset asset = new Asset(id, ownerId, projectId, objectKey, filename,
                file.getContentType() == null ? "application/octet-stream" : file.getContentType(),
                file.getSize(), AssetStatus.READY, now, now);
        return AssetResponse.from(assetRepository.save(asset));
    }

    @Transactional(readOnly = true)
    public List<AssetResponse> list(UUID ownerId, UUID projectId) {
        List<Asset> assets = projectId == null ? assetRepository.findAllByOwnerIdOrderByCreatedAtDesc(ownerId)
                : assetRepository.findAllByOwnerIdAndProjectIdOrderByCreatedAtDesc(ownerId, projectId);
        return assets.stream().map(AssetResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public Asset assetForOwner(UUID ownerId, UUID assetId) {
        return assetRepository.findByIdAndOwnerId(assetId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found"));
    }

    @Transactional
    public void delete(UUID ownerId, UUID assetId) {
        Asset asset = assetForOwner(ownerId, assetId);
        try {
            storage.delete(asset.getObjectKey());
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not delete file", exception);
        }
        assetRepository.delete(asset);
    }

    public Resource download(UUID ownerId, UUID assetId) {
        Asset asset = assetForOwner(ownerId, assetId);
        try {
            Resource resource = storage.load(asset.getObjectKey());
            if (!resource.exists()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Stored file not found");
            return resource;
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read file", exception);
        }
    }

    private String safeFilename(String filename) {
        String value = filename == null ? "upload" : filename.replaceAll("[^a-zA-Z0-9._-]", "_");
        return value.isBlank() ? "upload" : value;
    }
}
