package com.monkmarket.identity_service.storage;

import com.monkmarket.identity_service.dto.internal.ObjectMetadata;
import java.net.URL;
import java.time.Duration;

public interface ObjectStorage {
    URL createUploadUrl(String key, String contentType, Duration lifetime);
    URL createDownloadUrl(String key, Duration lifetime);
    ObjectMetadata head(String key);
    void copy(String sourceKey, String destinationKey);
    void delete(String key);
}
