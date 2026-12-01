package com.it_tola.loan_origination_system.services;

import com.it_tola.loan_origination_system.common.entity.AuthSession;
import com.it_tola.loan_origination_system.common.entity.LoginAttempt;
import com.it_tola.loan_origination_system.common.entity.Permission;
import com.it_tola.loan_origination_system.common.entity.Role;
import com.it_tola.loan_origination_system.common.entity.User;
import com.it_tola.loan_origination_system.common.enums.UserStatus;
import com.it_tola.loan_origination_system.dto.auth.AuthTokenResponse;
import com.it_tola.loan_origination_system.dto.auth.LoginRequest;
import com.it_tola.loan_origination_system.dto.auth.RefreshTokenRequest;
import com.it_tola.loan_origination_system.dto.auth.VerifyOtpRequest;
import com.it_tola.loan_origination_system.repository.AuthSessionRepository;
import com.it_tola.loan_origination_system.repository.LoginAttemptRepository;
import com.it_tola.loan_origination_system.repository.PermissionRepository;
import com.it_tola.loan_origination_system.repository.RoleRepository;
import com.it_tola.loan_origination_system.repository.UserRepository;
import com.it_tola.loan_origination_system.security.JwtTokenService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AuthSessionRepository sessionRepository;
    private final LoginAttemptRepository loginAttemptRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final OtpEmailSender otpEmailSender;

    @Value("${los.auth.max-failed-attempts:5}")
    private int maxFailedAttempts;

    @Value("${los.auth.lock-minutes:15}")
    private long lockMinutes;

    @Value("${los.auth.otp-minutes:10}")
    private long otpMinutes;

    @Value("${los.auth.refresh-token-days:30}")
    private long refreshTokenDays;

    @Value("${los.auth.max-ip-login-attempts:30}")
    private long maxIpLoginAttempts;

    public AuthTokenResponse login(LoginRequest input, HttpServletRequest request) {
        String identity = input.username().trim();
        String ipAddress = request.getRemoteAddr();
        if (ipAddress != null && loginAttemptRepository.countByIpAddressAndSuccessfulFalseAndAttemptedAtAfter(
                ipAddress, Instant.now().minusSeconds(600)) >= maxIpLoginAttempts) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many failed sign-in attempts from this address");
        }
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(identity, identity).orElse(null);
        Instant now = Instant.now();
        if (user == null) {
            recordAttempt(identity, null, input, request, false, now);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        if (user.getStatus() == UserStatus.DISABLED) {
            recordAttempt(identity, user.getId(), input, request, false, now);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        if (user.getStatus() == UserStatus.LOCKED
                && (user.getLockedUntil() == null || user.getLockedUntil().isAfter(now))) {
            recordAttempt(identity, user.getId(), input, request, false, now);
            throw new ResponseStatusException(HttpStatus.LOCKED, "Account locked; verify the emailed code to unlock it");
        }
        if (!passwordEncoder.matches(input.password(), user.getPasswordHash())) {
            int failures = user.getFailedLoginAttempts() + 1;
            user.setFailedLoginAttempts(failures);
            if (failures >= maxFailedAttempts) {
                user.setStatus(UserStatus.LOCKED);
                user.setLockedUntil(now.plusSeconds(lockMinutes * 60));
                String otp = createOtp();
                user.setOtpHash(passwordEncoder.encode(otp));
                user.setOtpExpiresAt(now.plusSeconds(otpMinutes * 60));
                user.setOtpSentAt(now);
                user.setOtpFailedAttempts(0);
                userRepository.save(user);
                recordAttempt(identity, user.getId(), input, request, false, now);
                otpEmailSender.sendLoginOtp(user.getEmail(), otp, otpMinutes);
                throw new ResponseStatusException(HttpStatus.LOCKED,
                        "Account locked after repeated failures; a verification code was sent to the registered email");
            }
            userRepository.save(user);
            recordAttempt(identity, user.getId(), input, request, false, now);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        if (user.getStatus() == UserStatus.LOCKED) {
            throw new ResponseStatusException(HttpStatus.LOCKED, "Account locked; verify the emailed code to unlock it");
        }
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        userRepository.save(user);
        recordAttempt(identity, user.getId(), input, request, true, now);
        return createSessionResponse(user, input, request, null);
    }

    public AuthTokenResponse refresh(RefreshTokenRequest input) {
        AuthSession session = sessionRepository.findByRefreshTokenHash(hashToken(input.refreshToken()))
                .filter(candidate -> candidate.getRevokedAt() == null && candidate.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid refresh token"));
        User user = userRepository.findById(session.getUserId())
                .filter(candidate -> candidate.getStatus() == UserStatus.ACTIVE)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Account is not active"));
        String newRefreshToken = createOpaqueToken();
        session.setRefreshTokenHash(hashToken(newRefreshToken));
        session.setExpiresAt(Instant.now().plusSeconds(refreshTokenDays * 86400));
        session.setLastUsedAt(Instant.now());
        sessionRepository.save(session);
        return createSessionResponse(user, null, null, new TokenSession(session.getId(), newRefreshToken));
    }

    public void verifyOtp(VerifyOtpRequest input) {
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(input.username(), input.username())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid verification request"));
        if (user.getStatus() != UserStatus.LOCKED || user.getOtpHash() == null
                || user.getOtpExpiresAt() == null || user.getOtpExpiresAt().isBefore(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code");
        }
        if (!passwordEncoder.matches(input.otp(), user.getOtpHash())) {
            user.setOtpFailedAttempts(user.getOtpFailedAttempts() + 1);
            if (user.getOtpFailedAttempts() >= 5) {
                user.setOtpHash(null);
                user.setOtpExpiresAt(null);
            }
            userRepository.save(user);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired verification code");
        }
        user.setStatus(UserStatus.ACTIVE);
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setOtpHash(null);
        user.setOtpExpiresAt(null);
        user.setOtpSentAt(null);
        user.setOtpFailedAttempts(0);
        userRepository.save(user);
    }

    public void resendOtp(String username) {
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(username, username)
                .filter(candidate -> candidate.getStatus() == UserStatus.LOCKED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid verification request"));
        if (user.getOtpSentAt() != null && user.getOtpSentAt().plusSeconds(60).isAfter(Instant.now())) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Wait before requesting another code");
        }
        String otp = createOtp();
        user.setOtpHash(passwordEncoder.encode(otp));
        user.setOtpExpiresAt(Instant.now().plusSeconds(otpMinutes * 60));
        user.setOtpSentAt(Instant.now());
        user.setOtpFailedAttempts(0);
        userRepository.save(user);
        otpEmailSender.sendLoginOtp(user.getEmail(), otp, otpMinutes);
    }

    public void logout(String bearerToken) {
        try {
            JwtTokenService.TokenClaims claims = jwtTokenService.parse(bearerToken);
            sessionRepository.findById(claims.sessionId()).ifPresent(session -> {
                session.setRevokedAt(Instant.now());
                sessionRepository.save(session);
            });
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid access token");
        }
    }

    private AuthTokenResponse createSessionResponse(User user, LoginRequest login, HttpServletRequest request,
                                                     TokenSession existingSession) {
        Instant now = Instant.now();
        String refreshToken = existingSession == null ? createOpaqueToken() : existingSession.refreshToken();
        AuthSession session;
        if (existingSession == null) {
            session = new AuthSession();
            session.setId(UUID.randomUUID());
            session.setUserId(user.getId());
            session.setCreatedAt(now);
            session.setExpiresAt(now.plusSeconds(refreshTokenDays * 86400));
            session.setIpAddress(request.getRemoteAddr());
            session.setDeviceName(login == null ? null : limit(login.deviceName(), 120));
            session.setLocation(login == null ? null : limit(login.location(), 200));
            session.setUserAgent(limit(request.getHeader("User-Agent"), 500));
        } else {
            session = sessionRepository.findById(existingSession.sessionId()).orElseThrow();
        }
        session.setRefreshTokenHash(hashToken(refreshToken));
        sessionRepository.save(session);
        String accessToken = jwtTokenService.createAccessToken(user.getId(), session.getId());
        List<Role> roles = roleRepository.findAllById(user.getRoleIds() == null ? List.of() : user.getRoleIds())
                .stream().filter(Role::isActive).toList();
        Set<String> roleNames = roles.stream().map(Role::getName).collect(java.util.stream.Collectors.toUnmodifiableSet());
        Set<UUID> permissionIds = roles.stream().flatMap(role -> role.getPermissionIds().stream())
                .collect(java.util.stream.Collectors.toSet());
        Set<String> permissionCodes = permissionRepository.findAllById(permissionIds).stream()
                .filter(Permission::isActive).map(Permission::getCode)
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        return new AuthTokenResponse("Bearer", accessToken, refreshToken, jwtTokenService.accessTokenExpiry(),
                user.getId(), user.getUsername(), roleNames, permissionCodes);
    }

    private void recordAttempt(String username, UUID userId, LoginRequest input, HttpServletRequest request,
                               boolean successful, Instant at) {
        LoginAttempt attempt = new LoginAttempt(UUID.randomUUID(), limit(username, 200), userId,
                limit(request.getRemoteAddr(), 100), limit(input.deviceName(), 120),
                limit(request.getHeader("User-Agent"), 500), limit(input.location(), 200), successful, at);
        loginAttemptRepository.save(attempt);
    }

    private String createOtp() {
        return String.format("%06d", new SecureRandom().nextInt(1_000_000));
    }

    private String createOpaqueToken() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hashToken(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (java.security.NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private String limit(String value, int maxLength) {
        if (value == null || value.isBlank()) return null;
        return value.length() <= maxLength ? value : value.substring(0, maxLength);
    }

    private record TokenSession(UUID sessionId, String refreshToken) {
    }
}