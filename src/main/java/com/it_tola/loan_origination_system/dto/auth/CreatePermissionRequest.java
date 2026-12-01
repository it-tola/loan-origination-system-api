package com.it_tola.loan_origination_system.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record CreatePermissionRequest(
        @NotBlank String code,
        @NotBlank String resource,
        @NotBlank String action,
        String description
) {
}