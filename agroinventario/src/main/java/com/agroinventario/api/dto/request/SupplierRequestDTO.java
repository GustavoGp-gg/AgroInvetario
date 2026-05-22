package com.agroinventario.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupplierRequestDTO {

    @NotBlank(message = "El nombre del proveedor es obligatorio")
    @Size(max = 200)
    private String nombre;

    @Size(max = 20)
    private String nit;

    @Size(max = 20)
    private String telefono;

    @Email(message = "El email no tiene formato válido")
    @Size(max = 150)
    private String email;

    @Size(max = 300)
    private String direccion;
}
