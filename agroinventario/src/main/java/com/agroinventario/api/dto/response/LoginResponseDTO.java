package com.agroinventario.api.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponseDTO {
    private String token;
    private String tipo;
    private String username;
    private String email;
    private String nombreCompleto;
    private Set<String> roles;
    private Long expiracionMs;
}
