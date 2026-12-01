package com.it_tola.loan_origination_system.config;

import com.it_tola.loan_origination_system.common.entity.Permission;
import com.it_tola.loan_origination_system.common.entity.Role;
import com.it_tola.loan_origination_system.common.entity.User;
import com.it_tola.loan_origination_system.common.enums.UserStatus;
import com.it_tola.loan_origination_system.repository.PermissionRepository;
import com.it_tola.loan_origination_system.repository.RoleRepository;
import com.it_tola.loan_origination_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
@Order(Ordered.LOWEST_PRECEDENCE)
public class BootstrapAdminRunner implements ApplicationRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${los.auth.bootstrap.enabled:true}")
    private boolean enabled;

    @Value("${los.auth.bootstrap.username:admin}")
    private String username;

    @Value("${los.auth.bootstrap.email:admin@localhost}")
    private String email;

    @Value("${los.auth.bootstrap.password:}")
    private String password;

    @Override
    public void run(@NonNull ApplicationArguments args) {
        if (!enabled) return;
        if (password == null || password.length() < 12) {
            log.warn("Bootstrap admin was not created. Set LOS_AUTH_BOOTSTRAP_PASSWORD to a unique password of at least 12 characters.");
            return;
        }

        Set<String> requiredCodes = Set.of("AUTHORIZATION:WRITE", "CUSTOMER:READ", "CUSTOMER:WRITE");
        Set<java.util.UUID> permissionIds = new HashSet<>();
        for (String code : requiredCodes) {
            Permission permission = permissionRepository.findByCodeIgnoreCase(code).orElseGet(() -> {
                Permission created = new Permission();
                created.setCode(code);
                created.setResource(code.substring(0, code.indexOf(':')));
                created.setAction(code.substring(code.indexOf(':') + 1));
                created.setActive(true);
                return permissionRepository.save(created);
            });
            permissionIds.add(permission.getId());
        }

        Role adminRole = roleRepository.findByNameIgnoreCase("ADMIN").orElseGet(() -> {
            Role created = new Role();
            created.setName("ADMIN");
            created.setDescription("System administrator");
            created.setActive(true);
            created.setSystemRole(true);
            return created;
        });
        adminRole.setPermissionIds(permissionIds);
        adminRole.setActive(true);
        adminRole = roleRepository.save(adminRole);

        String normalizedUsername = username.trim();
        String normalizedEmail = email.trim().toLowerCase();
        User admin = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(normalizedUsername, normalizedEmail)
                .orElseGet(() -> {
                    User created = new User();
                    created.setUsername(normalizedUsername);
                    created.setEmail(normalizedEmail);
                    created.setPasswordHash(passwordEncoder.encode(password));
                    created.setStatus(UserStatus.ACTIVE);
                    return created;
                });
        Set<java.util.UUID> assignedRoles = admin.getRoleIds() == null ? new HashSet<>() : new HashSet<>(admin.getRoleIds());
        assignedRoles.add(adminRole.getId());
        admin.setRoleIds(assignedRoles);
        userRepository.save(admin);
        log.info("Bootstrap administrator is ready with username {}", normalizedUsername);
    }
}