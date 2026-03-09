package com.alura.forohub.dto;

import com.alura.forohub.entity.StatusTopico;
import com.alura.forohub.entity.Topico;

import java.time.LocalDateTime;

public record DatosListadoTopico(
    Long id,
    String titulo,
    String mensaje,
    LocalDateTime fechaCreacion,
    StatusTopico status,
    String autor,
    String curso
) {
    public static DatosListadoTopico from(Topico topico) {
        return new DatosListadoTopico(
            topico.getId(),
            topico.getTitulo(),
            topico.getMensaje(),
            topico.getFechaCreacion(),
            topico.getStatus(),
            topico.getAutor().getNombre(),
            topico.getCurso()
        );
    }
}
