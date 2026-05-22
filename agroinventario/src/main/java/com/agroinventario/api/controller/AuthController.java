package com.agroinventario.api.controller;

import com.agroinventario.api.dto.request.LoginRequestDTO;
import com.agroinventario.api.dto.response.ApiResponse;
import com.agroinventario.api.dto.response.LoginResponseDTO;
import com.agroinventario.domain.entity.UserEntity;
import com.agroinventario.domain.repository.UserRepository;
import com.agroinventario.security.JwtTokenProvider;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

/**
 * Controlador de autenticación.
 * Endpoint público para obtener el token JWT.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoint para login y obtención de token JWT")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;

    @PostMapping("/login")
    @Operation(summary = "Autenticar usuario", description = "Retorna un token JWT válido por 24 horas")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> login(
            @Valid @RequestBody LoginRequestDTO request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String token = jwtTokenProvider.generateToken(authentication);

        UserEntity user = userRepository.findByUsername(request.getUsername()).orElseThrow();

        LoginResponseDTO response = LoginResponseDTO.builder()
                .token(token)
                .tipo("Bearer")
                .username(user.getUsername())
                .email(user.getEmail())
                .nombreCompleto(user.getNombreCompleto())
                .roles(user.getRoles().stream()
                        .map(r -> r.getNombre().name().replace("ROLE_", ""))
                        .collect(Collectors.toSet()))
                .expiracionMs(jwtTokenProvider.getJwtExpiration())
                .build();

        return ResponseEntity.ok(ApiResponse.success("Login exitoso", response));
    }
}
