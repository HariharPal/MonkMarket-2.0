package com.monkmarket.identity_service.storage;

import com.monkmarket.identity_service.common.enums.Purpose;
import com.monkmarket.identity_service.common.enums.State;
import com.monkmarket.identity_service.dto.request.CreateUploadRequestDto;
import com.monkmarket.identity_service.entity.helper.UploadTracking;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.repository.SellerDocumentRepository;
import com.monkmarket.identity_service.repository.SellerProfileRepository;
import com.monkmarket.identity_service.repository.UploadTrackingRepository;
import com.monkmarket.identity_service.repository.UserRepository;
import com.monkmarket.identity_service.service.UploadService;
import com.monkmarket.identity_service.service.impl.UploadServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
public class UploadServiceTest {

    @Mock
    UploadTrackingRepository uploads;

    @Mock
    SellerProfileRepository sellers;

    @Mock
    SellerDocumentRepository documents;

    @Mock
    UserRepository users;

    private FakeObjectStorage storage;
    private UploadService service;
    private S3StorageProperties properties;
    private final UUID owner = UUID.randomUUID();


    @BeforeEach
    void setUp(){
        storage = new FakeObjectStorage();
        properties = new S3StorageProperties("ap-south-1", "public-test", "private-test", "", "", "", 10, 5);
        service = new UploadServiceImpl(storage, properties, uploads, sellers, documents, users);
    }

    @Test
    void createsOpaqueTemporaryKeyAndSignedUrl(){
        when(uploads.countByOwnerIdAndStatusAndExpiresAtAfter(eq(owner), eq(State.PENDING), any(Instant.class))).thenReturn(0L);

        when(uploads.countByOwnerIdAndCreatedAtAfter(eq(owner), any(Instant.class))).thenReturn(0L);

        when(uploads.save(any(UploadTracking.class))).thenAnswer(inv -> inv.getArgument(0));

        var result = service.create(owner, new CreateUploadRequestDto(Purpose.AVATAR, "image/png", 2048));

        assertTrue(result.key().matches("tmp/" + owner + "/avatar/[0-9a-f-]{36}"));
        assertTrue(result.uploadUrl().startsWith("https://fake-storage.invalid/put/"));
        verify(uploads).save(any(UploadTracking.class));
    }

    @Test
    void rejectsUnsupportedContentTypeBeforeCreatingTrackingRow() {
        assertThrows(AppException.class, () -> service.create(owner, new CreateUploadRequestDto(Purpose.AVATAR, "text/html", 100)));
        verifyNoInteractions(uploads);
    }

    @Test
    void rejectsWhenPendingQuotaIsReached() {
        when(uploads.countByOwnerIdAndStatusAndExpiresAtAfter(eq(owner), eq(State.PENDING), any(Instant.class))).thenReturn(11L);
        assertThrows(AppException.class, () -> service.create(owner, new CreateUploadRequestDto(Purpose.AVATAR, "image/png", 100)));
        verify(uploads, never()).save(any());

    }

    @Test
    void confirmedKeyIsIdempotent() {
        UploadTracking row = UploadTracking.builder().ownerId(owner).temporaryKey("tmp/key").purpose(Purpose.AVATAR)
                .declaredContentType("image/png").declaredSizeBytes(12).status(State.CONFIRMED)
                .createdAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60)).confirmedAt(Instant.now()).finalKey("avatars/final").build();
        when(uploads.findByTemporaryKeyAndOwnerId("tmp/key", owner)).thenReturn(Optional.of(row));
        assertEquals("avatars/final", service.confirm(owner, "tmp/key", null).storageKey());
        assertFalse(storage.contains("tmp/key"));
    }


}
