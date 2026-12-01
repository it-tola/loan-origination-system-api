package com.it_tola.loan_origination_system.dto.auth;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;
import java.util.UUID;

public record CreateRoleRequest(
        @NotBlank String name,
        String description,
        Set<UUID> permissionIds
) {
}