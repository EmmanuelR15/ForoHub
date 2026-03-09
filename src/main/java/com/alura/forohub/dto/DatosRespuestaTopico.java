package com.alura.forohub.dto;

import com.alura.forohub.entity.StatusTopico;
import com.alura.forohub.entity.Topico;

import java.time.LocalDateTime;

public record DatosRespuestaTopico(
    Long id,
    String titulo,
    String mensaje,
    LocalDateTime fechaCreacion,
    StatusTopico status,
    String autor,
    String curso
) {
    public static DatosRespuestaTopico from(Topico topico) {
        return new DatosRespuestaTopico(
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
