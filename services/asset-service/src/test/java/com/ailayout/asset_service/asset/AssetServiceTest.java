package com.ailayout.asset_service.asset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.ailayout.asset_service.storage.ObjectStorage;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {
    @Mock private AssetRepository assetRepository;
    @Mock private ObjectStorage storage;
    @InjectMocks private AssetService assetService;

    @Test
    void uploadStoresAnOwnerScopedObjectAndPersistsMetadata() throws Exception {
        UUID ownerId = UUID.randomUUID();
        UUID projectId = UUID.randomUUID();
        MockMultipartFile file = new MockMultipartFile("file", "hero image.png", "image/png", "data".getBytes());
        when(assetRepository.save(any(Asset.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AssetResponse response = assetService.upload(ownerId, projectId, file);

        ArgumentCaptor<Asset> assetCaptor = ArgumentCaptor.forClass(Asset.class);
        verify(assetRepository).save(assetCaptor.capture());
        Asset asset = assetCaptor.getValue();
        verify(storage).store(eq(asset.getObjectKey()), eq(file));
        assertThat(asset.getOwnerId()).isEqualTo(ownerId);
        assertThat(asset.getProjectId()).isEqualTo(projectId);
        assertThat(asset.getObjectKey()).startsWith(ownerId + "/").endsWith("/hero_image.png");
        assertThat(response.originalFilename()).isEqualTo("hero_image.png");
    }

    @Test
    void deleteRemovesOnlyAnAssetOwnedByTheCaller() throws Exception {
        UUID ownerId = UUID.randomUUID();
        Asset asset = new Asset(UUID.randomUUID(), ownerId, UUID.randomUUID(), "owner/file", "file.png",
                "image/png", 1, AssetStatus.READY, java.time.OffsetDateTime.now(), java.time.OffsetDateTime.now());
        when(assetRepository.findByIdAndOwnerId(asset.getId(), ownerId)).thenReturn(Optional.of(asset));

        assetService.delete(ownerId, asset.getId());

        verify(storage).delete("owner/file");
        verify(assetRepository).delete(asset);
    }

    @Test
    void deleteDoesNotTouchStorageForAnUnownedAsset() throws Exception {
        UUID ownerId = UUID.randomUUID();
        UUID assetId = UUID.randomUUID();
        when(assetRepository.findByIdAndOwnerId(assetId, ownerId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> assetService.delete(ownerId, assetId));

        assertThat(exception.getStatusCode().value()).isEqualTo(404);
        verify(storage, never()).delete(any());
        verify(assetRepository, never()).delete(any());
    }
}
