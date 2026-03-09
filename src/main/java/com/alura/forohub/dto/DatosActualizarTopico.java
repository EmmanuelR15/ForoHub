package com.alura.forohub.dto;

import jakarta.validation.constraints.NotNull;

public record DatosActualizarTopico(
    @NotNull(message = "El ID es obligatorio")
    Long id,
    
    String titulo,
    
    String mensaje,
    
    String curso
) {}
