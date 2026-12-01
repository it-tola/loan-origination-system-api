package com.it_tola.loan_origination_system.security;

import com.it_tola.loan_origination_system.common.entity.Permission;
import com.it_tola.loan_origination_system.common.entity.Role;
import com.it_tola.loan_origination_system.common.entity.User;
import com.it_tola.loan_origination_system.repository.PermissionRepository;
import com.it_tola.loan_origination_system.repository.RoleRepository;
import com.it_tola.loan_origination_system.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthorizationUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsernameIgnoreCaseOrEmailIgnoreCase(username, username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return toUserDetails(user);
    }

    public UserDetails loadUserById(UUID userId) throws UsernameNotFoundException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return toUserDetails(user);
    }

    private UserDetails toUserDetails(User user) {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        List<Role> roles = roleRepository.findAllById(user.getRoleIds() == null ? List.of() : user.getRoleIds())
                .stream().filter(Role::isActive).toList();
        roles.forEach(role -> authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase())));
        List<Permission> permissions = permissionRepository.findAllById(
                roles.stream().flatMap(role -> role.getPermissionIds().stream()).distinct().toList());
        permissions.stream().filter(Permission::isActive)
                .map(permission -> new SimpleGrantedAuthority(permission.getCode()))
                .forEach(authorities::add);
        boolean enabled = user.getStatus() == com.it_tola.loan_origination_system.common.enums.UserStatus.ACTIVE;
        boolean locked = user.getStatus() == com.it_tola.loan_origination_system.common.enums.UserStatus.LOCKED
                || (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now()));
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .authorities(authorities)
                .disabled(!enabled)
                .accountLocked(locked)
                .build();
    }
}