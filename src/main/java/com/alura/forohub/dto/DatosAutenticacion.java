package com.alura.forohub.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record DatosAutenticacion(
        @NotBlank(message = "El email es obligatorio") @Email(message = "El formato del email es inválido") @JsonProperty("email") String email,

        @NotBlank(message = "La contraseña es obligatoria") @JsonProperty("password") String password) {
}
