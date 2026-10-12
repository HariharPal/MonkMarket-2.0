package com.monkmarket.identity_service.service.impl;

import com.monkmarket.identity_service.common.enums.Provider;
import com.monkmarket.identity_service.common.enums.Status;
import com.monkmarket.identity_service.dto.internal.ClientInfo;
import com.monkmarket.identity_service.dto.request.RefreshTokenRequestDto;
import com.monkmarket.identity_service.dto.request.UserRegisterRequestDto;
import com.monkmarket.identity_service.dto.request.UserLoginRequestDto;
import com.monkmarket.identity_service.dto.response.UserRegisterResponseDto;
import com.monkmarket.identity_service.dto.response.UserLoginResponseDto;
import com.monkmarket.identity_service.entity.AuthIdentifier;
import com.monkmarket.identity_service.entity.RefreshSession;
import com.monkmarket.identity_service.entity.Role;
import com.monkmarket.identity_service.entity.User;
import com.monkmarket.identity_service.exception.AppException;
import com.monkmarket.identity_service.repository.AuthIdentifierRepository;
import com.monkmarket.identity_service.repository.RoleRepository;
import com.monkmarket.identity_service.repository.UserRepository;
import com.monkmarket.identity_service.security.JwtService;
import com.monkmarket.identity_service.service.IdentityService;
import com.monkmarket.identity_service.service.RefreshTokenService;
import jakarta.validation.groups.Default;
import org.springframework.cglib.core.Local;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class IdentityServiceImpl implements IdentityService {
    public static final String DEFAULT_ROLE = "CUSTOMER";
    private static final int BCRYPT_MAX_BYTES = 72;
    private static final String BAD_CREDENTIALS = "Invalid email or password";

    private final UserRepository userRepository;
    private final AuthIdentifierRepository authIdentifierRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    // Dummy is used for security reasons reduces timed based account enumeration attack.
    private final String dummyHash;

    public IdentityServiceImpl(UserRepository userRepository,
                               AuthIdentifierRepository authIdentifierRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder,
                               JwtService jwtService,
                               RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.authIdentifierRepository = authIdentifierRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.dummyHash = passwordEncoder.encode("monkmarket-dummy-password");
    }


    @Override
    @Transactional
    public UserLoginResponseDto loginUser(UserLoginRequestDto request, ClientInfo client) {
        String email = normalizeEmail(request.email());

        AuthIdentifier identifier = authIdentifierRepository.findByUser_EmailIgnoreCaseAndProvider(email, Provider.LOCAL)
                .orElse(null);

        String storedHash = identifier != null ? identifier.getPasswordHash() : dummyHash;
        boolean passwordOk = passwordEncoder.matches(request.password(), storedHash);

        if(identifier == null || !passwordOk){
            throw AppException.unauthorized(BAD_CREDENTIALS);
        }

        User user = identifier.getUser();
        assertAccountUsable(user);

        if(passwordEncoder.upgradeEncoding(storedHash)){
            identifier.setPasswordHash(passwordEncoder.encode(request.password()));
        }

        user.setLastLoginAt(LocalDateTime.now());
        return issueTokens(user, null, client);
    }

    @Override
    public UserRegisterResponseDto registerUser(UserRegisterRequestDto request) {
        String email = normalizeEmail(request.email());

        if (request.password().getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw AppException.badRequest("Password is too long");
        }

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw AppException.conflict("An account with this email already exists");
        }

        Role customerRole = roleRepository.findByRoleName(DEFAULT_ROLE)
                .orElseThrow(() -> new IllegalStateException("Role " + DEFAULT_ROLE + " is missing - did the Flyway seed migration run?"));

        User user = new User();
        user.setEmail(email);
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setStatus(Status.ACTIVE);

        AuthIdentifier local = new AuthIdentifier();
        local.setProvider(Provider.LOCAL);
        local.setPasswordHash(passwordEncoder.encode(request.password()));
        user.addAuthIdentifier(local);
        user.addRole(customerRole);

        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw AppException.conflict("An account with this email already exists");
        }
        return new UserRegisterResponseDto(user.getUserId(), user.getEmail(), "Registration successful");

    }

    @Override
    @Transactional
    public void logout(String refreshToken) {
        refreshTokenService.revokeByRawToken(refreshToken);
    }

    @Override
    @Transactional
    public void logoutAll(UUID userId) {
        refreshTokenService.revokeAllForUser(userId);
    }

    @Override
    @Transactional(noRollbackFor = AppException.class)
    public UserLoginResponseDto refresh(String refreshToken, ClientInfo client) {
        RefreshSession used = refreshTokenService.consume(refreshToken);
        User user = used.getUser();

        if (user.getStatus() != Status.ACTIVE) {
            refreshTokenService.revokeFamily(used.getFamilyId());
            throw AppException.forbidden("Account is " + user.getStatus().name().toLowerCase(Locale.ROOT));
        }
        return issueTokens(user, used.getFamilyId(), client);
    }




    private String  normalizeEmail(String email){
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private void assertAccountUsable(User user){
        if(user.getStatus() != Status.ACTIVE){
            throw AppException.forbidden("Account is " + user.getStatus().name().toLowerCase(Locale.ROOT));
        }
    }

    private UserLoginResponseDto issueTokens(User user, UUID familyId, ClientInfo client){
        List<String> roles = roleRepository.findRoleNamesByUserId(user.getUserId());

        JwtService.AccessToken access = jwtService.generateAccessToken(user.getUserId(), user.getEmail(), roles);
        String refresh = refreshTokenService.issue(user, familyId, client);
        return new UserLoginResponseDto(user.getUserId(), user.getEmail(), refresh, access.value(), access.expiresInSeconds());
    }


}
