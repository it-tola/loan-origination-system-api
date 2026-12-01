package com.it_tola.loan_origination_system.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank String username,
        @NotBlank String password,
        String deviceName,
        String location
) {
}