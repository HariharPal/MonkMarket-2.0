package com.monkmarket.identity_service.service;

import com.monkmarket.identity_service.dto.internal.ClientInfo;
import com.monkmarket.identity_service.entity.auth.RefreshSession;
import com.monkmarket.identity_service.entity.user.User;

import java.util.UUID;

public interface RefreshTokenService {
    public String issue(User user, UUID familyId, ClientInfo client);
    public RefreshSession consume(String rawToken);
    public void revokeByRawToken(String rawToken);
    public void revokeFamily(UUID familyId);
    public void revokeAllForUser(UUID userId);
}
