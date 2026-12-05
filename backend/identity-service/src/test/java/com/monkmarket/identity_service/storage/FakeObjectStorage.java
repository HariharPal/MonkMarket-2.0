package com.monkmarket.identity_service.storage;


import com.monkmarket.identity_service.dto.internal.ObjectMetadata;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class FakeObjectStorage implements ObjectStorage {

    private final Map<String, ObjectMetadata> objects = new ConcurrentHashMap<>();

    @Override
    public URL createUploadUrl(String key, String contentType, Duration lifetime) {
        try{
            return new URL("https://fake-storage.invalid/put/" + key);
        }catch (MalformedURLException e){
            throw new IllegalStateException(e);
        }
    }

    @Override
    public URL createDownloadUrl(String key, Duration lifetime) {
        try{
            return new URL("https://fake-storage.invalid/get/" + key);
        }catch(MalformedURLException e) {
            throw  new IllegalStateException(e);
        }
    }

    @Override
    public ObjectMetadata head(String key) {
        ObjectMetadata metadata = objects.get(key);
        if (metadata == null) throw new IllegalArgumentException("Object not found: " + key);
        return metadata;
    }

    @Override
    public void copy(String sourceKey, String destinationKey) {
        ObjectMetadata metadata = head(sourceKey); objects.put(destinationKey, metadata);
    }

    @Override
    public void delete(String key) {
        objects.remove(key);
    }

    public void put(String key, String contentType, long size) { objects.put(key, new ObjectMetadata(contentType, size)); }
    public boolean contains(String key) { return objects.containsKey(key); }
}
