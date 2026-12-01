package com.it_tola.loan_origination_system.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record VerifyOtpRequest(@NotBlank String username, @NotBlank String otp) {
}