package com.alura.forohub.repository;

import com.alura.forohub.entity.Topico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface TopicoRepository extends JpaRepository<Topico, Long> {

    Page<Topico> findByActivoTrue(Pageable pageable);

    boolean existsByTituloAndMensaje(String titulo, String mensaje);

    Page<Topico> findByActivoTrueAndCursoContainingIgnoreCase(String curso, Pageable pageable);

    Optional<Topico> findByIdAndActivoTrue(Long id);

    @Query("SELECT t FROM Topico t WHERE t.activo = true AND t.curso = :curso AND YEAR(t.fechaCreacion) = :anio")
    Page<Topico> findByActivoTrueAndCursoAndAnio(String curso, int anio, Pageable pageable);
}
