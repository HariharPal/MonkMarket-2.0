package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.config.JwtProperties;
import com.monkmarket.identity_service.dto.internal.ClientInfo;
import com.monkmarket.identity_service.entity.auth.RefreshSession;
import com.monkmarket.identity_service.entity.user.User;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.repository.RefreshSessionRepository;
import com.monkmarket.identity_service.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {
    private final SecureRandom RANDOM = new SecureRandom();

    private final RefreshSessionRepository repository;
    private final JwtProperties prop;

    // Create new refresh token and passes family id  = null for fresh login
    @Transactional
    public String issue(User user, UUID familyId, ClientInfo client){
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        String rawToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        RefreshSession session = new RefreshSession();
        session.setUser(user);
        session.setFamilyId(familyId != null ? familyId : UUID.randomUUID());
        session.setTokenHash(hash(rawToken));
        session.setExpiresAt(Instant.now().plus(prop.refreshTokenTtl()));
        session.setIpAddress(truncate(client.ipAddress(), 64));
        session.setUserAgent(truncate(client.userAgent(), 255));
        repository.save(session);
        return rawToken;
    }

    @Transactional(noRollbackFor = AppException.class)
    public RefreshSession consume(String rawToken){

        Instant now = Instant.now();

        RefreshSession  session = repository.findByTokenHashForUpdate(hash(rawToken)).orElseThrow(()->AppException.unauthorized("Invalid refresh token"));

        if(session.isRevoked()){
            repository.revokeFamily(session.getFamilyId(), now);
            throw AppException.unauthorized("Invalid refresh token");
        }
        if(session.getExpiresAt().isBefore(now)){
            throw AppException.unauthorized("Refresh Token expired");
        }

        session.setRevoked(true);
        session.setRevokedAt(now);
        return session;
    }

    // Revoking the token at current time means logging out the token, So it becomes invalid
    @Transactional
    public void revokeByRawToken(String rawToken){
        repository.findByTokenHash(hash(rawToken)).ifPresent(s->repository.revokeFamily(s.getFamilyId(), Instant.now()));
    }


    @Transactional
    public void revokeFamily(UUID familyId){
        repository.revokeFamily(familyId, Instant.now());
    }

    @Transactional
    public void revokeAllForUser(UUID userId){
        repository.revokeAllForUser(userId, Instant.now());
    }

    static String hash(String rawToken){
        try{
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        }catch(NoSuchAlgorithmException e){
            throw new IllegalStateException(e);
        }
    }

    private static String truncate(String value, int max){
        if(value == null) return null;

        return  value.length() <= max ? value : value.substring(0, max);
    }
}
