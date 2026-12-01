package com.it_tola.loan_origination_system.services;

import com.it_tola.loan_origination_system.common.entity.User;
import com.it_tola.loan_origination_system.common.enums.UserStatus;
import com.it_tola.loan_origination_system.dto.auth.LoginRequest;
import com.it_tola.loan_origination_system.repository.AuthSessionRepository;
import com.it_tola.loan_origination_system.repository.LoginAttemptRepository;
import com.it_tola.loan_origination_system.repository.PermissionRepository;
import com.it_tola.loan_origination_system.repository.RoleRepository;
import com.it_tola.loan_origination_system.repository.UserRepository;
import com.it_tola.loan_origination_system.security.JwtTokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

class AuthServiceTest {
    private final UserRepository userRepository = mock(UserRepository.class);
    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final PermissionRepository permissionRepository = mock(PermissionRepository.class);
    private final AuthSessionRepository sessionRepository = mock(AuthSessionRepository.class);
    private final LoginAttemptRepository loginAttemptRepository = mock(LoginAttemptRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final JwtTokenService jwtTokenService = mock(JwtTokenService.class);
    private final OtpEmailSender otpEmailSender = mock(OtpEmailSender.class);
    private final AuthService authService = new AuthService(userRepository, roleRepository, permissionRepository,
            sessionRepository, loginAttemptRepository, passwordEncoder, jwtTokenService, otpEmailSender);
    private final HttpServletRequest request = mock(HttpServletRequest.class);
    private final User user = new User();

    @BeforeEach
    void setUp() {
        user.setId(UUID.randomUUID());
        user.setUsername("admin");
        user.setEmail("admin@example.com");
        user.setPasswordHash("encoded-password");
        user.setStatus(UserStatus.ACTIVE);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getHeader("User-Agent")).thenReturn("test-agent");
        when(loginAttemptRepository.countByIpAddressAndSuccessfulFalseAndAttemptedAtAfter(anyString(), any()))
                .thenReturn(0L);
        when(userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase("admin", "admin"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("incorrect", "encoded-password")).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-otp");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(loginAttemptRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        ReflectionTestUtils.setField(authService, "maxFailedAttempts", 5);
        ReflectionTestUtils.setField(authService, "maxIpLoginAttempts", 30L);
        ReflectionTestUtils.setField(authService, "lockMinutes", 15L);
        ReflectionTestUtils.setField(authService, "otpMinutes", 10L);
    }

    @Test
    void locksAccountAndSendsOtpOnFifthWrongPassword() {
        LoginRequest input = new LoginRequest("admin", "incorrect", "test device", "test location");

        for (int attempt = 1; attempt < 5; attempt++) {
            ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                    () -> authService.login(input, request));
            assertEquals(HttpStatus.UNAUTHORIZED, exception.getStatusCode());
        }
        ResponseStatusException lockedException = assertThrows(ResponseStatusException.class,
                () -> authService.login(input, request));

        assertEquals(HttpStatus.LOCKED, lockedException.getStatusCode());
        assertEquals(UserStatus.LOCKED, user.getStatus());
        assertEquals(5, user.getFailedLoginAttempts());
        verify(otpEmailSender).sendLoginOtp(eq("admin@example.com"), anyString(), eq(10L));
    }
}