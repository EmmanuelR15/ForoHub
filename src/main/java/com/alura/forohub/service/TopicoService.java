package com.alura.forohub.service;

import com.alura.forohub.dto.*;
import com.alura.forohub.entity.Topico;
import com.alura.forohub.exception.ValidacionException;
import com.alura.forohub.repository.TopicoRepository;
import com.alura.forohub.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TopicoService {

    private final TopicoRepository topicoRepository;
    private final UsuarioRepository usuarioRepository;

    public TopicoService(TopicoRepository topicoRepository, UsuarioRepository usuarioRepository) {
        this.topicoRepository = topicoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public DatosRespuestaTopico registrar(DatosRegistroTopico datos) {
        if (topicoRepository.existsByTituloAndMensaje(datos.titulo(), datos.mensaje())) {
            throw new ValidacionException("Ya existe un tópico con el mismo título y mensaje");
        }

        var autor = usuarioRepository.findById(datos.autorId())
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con ID: " + datos.autorId()));

        var topico = new Topico(datos, autor);
        var topicoGuardado = topicoRepository.save(topico);

        return DatosRespuestaTopico.from(topicoGuardado);
    }

    @Transactional(readOnly = true)
    public Page<DatosListadoTopico> listar(Pageable pageable) {
        return topicoRepository.findByActivoTrue(pageable)
                .map(DatosListadoTopico::from);
    }

    @Transactional(readOnly = true)
    public Page<DatosListadoTopico> listarPorCursoYAnio(String curso, int anio, Pageable pageable) {
        return topicoRepository.findByActivoTrueAndCursoAndAnio(curso, anio, pageable)
                .map(DatosListadoTopico::from);
    }

    @Transactional(readOnly = true)
    public DatosRespuestaTopico obtenerPorId(Long id) {
        var topico = topicoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico no encontrado con ID: " + id));
        
        return DatosRespuestaTopico.from(topico);
    }

    public DatosRespuestaTopico actualizar(DatosActualizarTopico datos) {
        var topico = topicoRepository.findByIdAndActivoTrue(datos.id())
                .orElseThrow(() -> new EntityNotFoundException("Tópico no encontrado con ID: " + datos.id()));

        topico.actualizar(datos);
        var topicoActualizado = topicoRepository.save(topico);

        return DatosRespuestaTopico.from(topicoActualizado);
    }

    public void eliminar(Long id) {
        var topico = topicoRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico no encontrado con ID: " + id));

        topico.desactivar();
        topicoRepository.save(topico);
    }
}
