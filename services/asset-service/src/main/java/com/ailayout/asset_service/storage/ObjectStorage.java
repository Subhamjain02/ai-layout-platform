package com.ailayout.asset_service.storage;

import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface ObjectStorage {
    void store(String objectKey, MultipartFile file) throws IOException;

    Resource load(String objectKey) throws IOException;

    void delete(String objectKey) throws IOException;
}
