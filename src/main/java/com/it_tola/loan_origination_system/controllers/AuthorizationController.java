package com.it_tola.loan_origination_system.controllers;

import com.it_tola.loan_origination_system.common.entity.Permission;
import com.it_tola.loan_origination_system.common.entity.Role;
import com.it_tola.loan_origination_system.common.entity.User;
import com.it_tola.loan_origination_system.dto.auth.AssignRolesRequest;
import com.it_tola.loan_origination_system.dto.auth.CreatePermissionRequest;
import com.it_tola.loan_origination_system.dto.auth.CreateRoleRequest;
import com.it_tola.loan_origination_system.dto.auth.CreateUserRequest;
import com.it_tola.loan_origination_system.common.enums.UserStatus;
import com.it_tola.loan_origination_system.repository.PermissionRepository;
import com.it_tola.loan_origination_system.repository.RoleRepository;
import com.it_tola.loan_origination_system.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('AUTHORIZATION:WRITE')")
public class AuthorizationController {
    private final PermissionRepository permissionRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    @GetMapping("/roles")
    public List<Role> getRoles() {
        return roleRepository.findAll();
    }

    @GetMapping("/permissions")
    public List<Permission> getPermissions() {
        return permissionRepository.findAll();
    }

    @PostMapping("/users")
    public User createUser(@Valid @RequestBody CreateUserRequest request) {
        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(username) || userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username or email already exists");
        }
        Set<UUID> roleIds = request.roleIds() == null ? Set.of() : request.roleIds();
        if (roleRepository.findAllById(roleIds).size() != roleIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more roles were not found");
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setPhoneNumber(request.phoneNumber());
        user.setStatus(UserStatus.ACTIVE);
        user.setRoleIds(roleIds);
        return userRepository.save(user);
    }

    @PostMapping("/permissions")
    public Permission createPermission(@Valid @RequestBody CreatePermissionRequest request) {
        String code = request.code().trim().toUpperCase();
        if (permissionRepository.existsByCodeIgnoreCase(code)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Permission code already exists");
        }
        Permission permission = new Permission();
        permission.setCode(code);
        permission.setResource(request.resource().trim().toUpperCase());
        permission.setAction(request.action().trim().toUpperCase());
        permission.setDescription(request.description());
        permission.setActive(true);
        return permissionRepository.save(permission);
    }

    @PostMapping("/roles")
    public Role createRole(@Valid @RequestBody CreateRoleRequest request) {
        String name = request.name().trim().toUpperCase();
        if (roleRepository.existsByNameIgnoreCase(name)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Role already exists");
        }
        Set<UUID> permissionIds = request.permissionIds() == null ? Set.of() : request.permissionIds();
        if (permissionRepository.findAllById(permissionIds).size() != permissionIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more permissions were not found");
        }
        Role role = new Role();
        role.setName(name);
        role.setDescription(request.description());
        role.setPermissionIds(permissionIds);
        role.setActive(true);
        role.setSystemRole(false);
        return roleRepository.save(role);
    }

    @PutMapping("/users/{userId}/roles")
    public User assignRoles(@PathVariable UUID userId, @Valid @RequestBody AssignRolesRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (roleRepository.findAllById(request.roleIds()).size() != request.roleIds().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "One or more roles were not found");
        }
        user.setRoleIds(request.roleIds());
        return userRepository.save(user);
    }
}