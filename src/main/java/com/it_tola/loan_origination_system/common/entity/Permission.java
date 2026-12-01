package com.it_tola.loan_origination_system.common.entity;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Document("permissions")
public class Permission extends BaseAuditEntity {
    @Id
    private UUID id;

    @NotBlank
    @Indexed(unique = true)
    private String code;

    @NotBlank
    private String resource;

    @NotBlank
    private String action;

    private String description;

    @lombok.Builder.Default
    private boolean active = true;
}