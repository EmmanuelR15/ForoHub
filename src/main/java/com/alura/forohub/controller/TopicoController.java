package com.alura.forohub.controller;

import com.alura.forohub.dto.*;
import com.alura.forohub.service.TopicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

    private final TopicoService topicoService;

    public TopicoController(TopicoService topicoService) {
        this.topicoService = topicoService;
    }

    @PostMapping
    public ResponseEntity<DatosRespuestaTopico> registrar(
            @RequestBody @Valid DatosRegistroTopico datos,
            UriComponentsBuilder uriBuilder) {
        
        var respuesta = topicoService.registrar(datos);
        
        URI uri = uriBuilder.path("/topicos/{id}")
                .buildAndExpand(respuesta.id())
                .toUri();
        
        return ResponseEntity.created(uri).body(respuesta);
    }

    @GetMapping
    public ResponseEntity<Page<DatosListadoTopico>> listar(
            @PageableDefault(size = 10, sort = "fechaCreacion") Pageable pageable,
            @RequestParam(required = false) String curso,
            @RequestParam(required = false) Integer anio) {
        
        Page<DatosListadoTopico> page;
        
        if (curso != null && anio != null) {
            page = topicoService.listarPorCursoYAnio(curso, anio, pageable);
        } else {
            page = topicoService.listar(pageable);
        }
        
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DatosRespuestaTopico> obtenerPorId(@PathVariable Long id) {
        var respuesta = topicoService.obtenerPorId(id);
        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<DatosRespuestaTopico> actualizar(
            @PathVariable Long id,
            @RequestBody @Valid DatosActualizarTopico datos) {
        
        var datosConId = new DatosActualizarTopico(id, datos.titulo(), datos.mensaje(), datos.curso());
        var respuesta = topicoService.actualizar(datosConId);
        return ResponseEntity.ok(respuesta);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        topicoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
