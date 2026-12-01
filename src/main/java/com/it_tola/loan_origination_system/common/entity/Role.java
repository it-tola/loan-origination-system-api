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

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Document("roles")
public class Role extends BaseAuditEntity {
    @Id
    private UUID id;

    @NotBlank
    @Indexed(unique = true)
    private String name;

    private String description;

    @lombok.Builder.Default
    private Set<UUID> permissionIds = new HashSet<>();

    @lombok.Builder.Default
    private boolean active = true;

    @lombok.Builder.Default
    private boolean systemRole = false;
}