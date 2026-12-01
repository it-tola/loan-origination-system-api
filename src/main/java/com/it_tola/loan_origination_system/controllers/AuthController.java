package com.it_tola.loan_origination_system.controllers;

import com.it_tola.loan_origination_system.dto.auth.AuthTokenResponse;
import com.it_tola.loan_origination_system.dto.auth.LoginRequest;
import com.it_tola.loan_origination_system.dto.auth.RefreshTokenRequest;
import com.it_tola.loan_origination_system.dto.auth.ResendOtpRequest;
import com.it_tola.loan_origination_system.dto.auth.VerifyOtpRequest;
import com.it_tola.loan_origination_system.services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<AuthTokenResponse> login(@Valid @RequestBody LoginRequest request, HttpServletRequest servletRequest) {
        return ResponseEntity.ok(authService.login(request, servletRequest));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthTokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, String>> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        authService.verifyOtp(request);
        return ResponseEntity.ok(Map.of("message", "Account verified and unlocked"));
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<Map<String, String>> resendOtp(@Valid @RequestBody ResendOtpRequest request) {
        authService.resendOtp(request.username());
        return ResponseEntity.accepted().body(Map.of("message", "Verification code sent"));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authorization) {
        if (!authorization.startsWith("Bearer ")) {
            return ResponseEntity.badRequest().build();
        }
        authService.logout(authorization.substring(7));
        return ResponseEntity.noContent().build();
    }
}