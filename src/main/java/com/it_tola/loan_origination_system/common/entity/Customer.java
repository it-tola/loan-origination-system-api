package com.it_tola.loan_origination_system.common.entity;

import com.it_tola.loan_origination_system.common.enums.KycStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Document("customers")
public class Customer extends BaseAuditEntity {
    @Id
    @Field("customer_id")
    private UUID id;

    @NotBlank
    @Indexed(unique = true)
    private String cif;

    @NotBlank
    private String fullName;

    private String nationalIdHash;

    @Past(message = "date of birth must be in the past")
    private LocalDate dateOfBirth;

    @Pattern(regexp = "^\\d{10}$", message = "Phone number must be 10 digits")
    private String phoneNumber;

    @Email
    private String email;

    private Address address;

    @NotNull
    private KycStatus kycStatus;
}
