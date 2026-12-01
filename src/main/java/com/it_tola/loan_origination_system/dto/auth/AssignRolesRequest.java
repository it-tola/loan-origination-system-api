package com.it_tola.loan_origination_system.dto.auth;

import jakarta.validation.constraints.NotNull;

import java.util.Set;
import java.util.UUID;

public record AssignRolesRequest(@NotNull Set<UUID> roleIds) {
}