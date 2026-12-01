package com.it_tola.loan_origination_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CustomerDto {

    private UUID id;

    private String cif;

    private String fullName;

    @Length(max = 20)
    private String nationalIdHash;

    @Past(message = "date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be 10 digits")
    private String phoneNumber;

    @Email(message = "email is reuired")
    private String email;

    private AddressDto addressDto;

    private KycEnums kycEnums;

    private Instant createdAt;

    private Instant updatedAt;

}
