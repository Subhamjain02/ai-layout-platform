package com.ailayout.asset_service.asset;

import java.util.List;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/assets")
@RequiredArgsConstructor
public class AssetController {
    private final AssetService assetService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AssetResponse upload(@RequestParam UUID projectId, @RequestParam MultipartFile file,
            @AuthenticationPrincipal Jwt jwt) {
        return assetService.upload(ownerId(jwt), projectId, file);
    }

    @GetMapping
    public List<AssetResponse> list(@RequestParam(required = false) UUID projectId, @AuthenticationPrincipal Jwt jwt) {
        return assetService.list(ownerId(jwt), projectId);
    }

    @GetMapping("/{assetId}/download")
    public org.springframework.http.ResponseEntity<Resource> download(@PathVariable UUID assetId,
            @AuthenticationPrincipal Jwt jwt) {
        Asset asset = assetService.assetForOwner(ownerId(jwt), assetId);
        return org.springframework.http.ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(asset.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + asset.getOriginalFilename() + "\"")
                .body(assetService.download(ownerId(jwt), assetId));
    }

    @DeleteMapping("/{assetId}")
    public org.springframework.http.ResponseEntity<Void> delete(@PathVariable UUID assetId,
            @AuthenticationPrincipal Jwt jwt) {
        assetService.delete(ownerId(jwt), assetId);
        return org.springframework.http.ResponseEntity.noContent().build();
    }

    private UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
