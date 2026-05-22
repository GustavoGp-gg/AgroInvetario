package com.agroinventario.domain.service.impl;

import com.agroinventario.api.dto.request.UserRequestDTO;
import com.agroinventario.api.dto.response.UserResponseDTO;
import com.agroinventario.domain.entity.RoleEntity;
import com.agroinventario.domain.entity.RoleEntity.RoleName;
import com.agroinventario.domain.entity.UserEntity;
import com.agroinventario.domain.repository.RoleRepository;
import com.agroinventario.domain.repository.UserRepository;
import com.agroinventario.domain.service.UserService;
import com.agroinventario.exception.BusinessRuleException;
import com.agroinventario.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAll() {
        return userRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {
        return toDTO(findOrThrow(id));
    }

    @Override
    public UserResponseDTO create(UserRequestDTO request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessRuleException("El username '" + request.getUsername() + "' ya está en uso");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("El email '" + request.getEmail() + "' ya está registrado");
        }

        UserEntity user = UserEntity.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nombreCompleto(request.getNombreCompleto())
                .roles(resolveRoles(request.getRoles()))
                .build();

        UserEntity saved = userRepository.save(user);
        log.info("Usuario creado: {}", saved.getUsername());
        return toDTO(saved);
    }

    @Override
    public UserResponseDTO update(Long id, UserRequestDTO request) {
        UserEntity user = findOrThrow(id);
        user.setNombreCompleto(request.getNombreCompleto());
        user.setEmail(request.getEmail());
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        if (request.getRoles() != null && !request.getRoles().isEmpty()) {
            user.setRoles(resolveRoles(request.getRoles()));
        }
        return toDTO(userRepository.save(user));
    }

    @Override
    public void delete(Long id) {
        UserEntity user = findOrThrow(id);
        user.setActivo(false);
        userRepository.save(user);
        log.info("Usuario desactivado: {}", user.getUsername());
    }

    private Set<RoleEntity> resolveRoles(Set<String> roleNames) {
        Set<RoleEntity> roles = new HashSet<>();
        if (roleNames == null || roleNames.isEmpty()) {
            // Default: CONSULTOR
            roleRepository.findByNombre(RoleName.ROLE_CONSULTOR).ifPresent(roles::add);
            return roles;
        }
        for (String roleName : roleNames) {
            String normalized = roleName.startsWith("ROLE_") ? roleName : "ROLE_" + roleName;
            try {
                RoleName rn = RoleName.valueOf(normalized.toUpperCase());
                roleRepository.findByNombre(rn).ifPresent(roles::add);
            } catch (IllegalArgumentException e) {
                throw new BusinessRuleException("Rol no válido: " + roleName);
            }
        }
        return roles;
    }

    private UserEntity findOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario", id));
    }

    private UserResponseDTO toDTO(UserEntity e) {
        Set<String> roles = e.getRoles().stream()
                .map(r -> r.getNombre().name().replace("ROLE_", ""))
                .collect(Collectors.toSet());
        return UserResponseDTO.builder()
                .id(e.getId()).username(e.getUsername()).email(e.getEmail())
                .nombreCompleto(e.getNombreCompleto()).activo(e.getActivo())
                .roles(roles).fechaCreacion(e.getFechaCreacion()).build();
    }
}
