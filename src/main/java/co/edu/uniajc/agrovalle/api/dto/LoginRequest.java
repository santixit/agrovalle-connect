package co.edu.uniajc.agrovalle.api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Correo y contraseña que se validan para iniciar sesión. */
public record LoginRequest(@NotBlank @Email @Size(max = 254) String correo,
    @NotBlank @Size(max = 72) String contrasena) { }
