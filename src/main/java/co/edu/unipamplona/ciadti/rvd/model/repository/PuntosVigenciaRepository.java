/**
 * Aplicación: rvd
 * Archivo: PuntosVigenciaRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 17/07/2026
 * Modificaciones:
 * 17/07/2026 - Daniel Arias - Creación inicial
 */

package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosVigenciaEntity;

public interface PuntosVigenciaRepository
        extends JpaRepository<PuntosVigenciaEntity, Long> {

    Optional<PuntosVigenciaEntity> findByAnio(
            Long anio
    );

    boolean existsByAnio(
            Long anio
    );

    boolean existsByAnioAndIdNot(
            Long anio,
            Long id
    );

    @Query(value = """
            SELECT
                PUVI.*
            FROM RVDIES.PUNTOSVIGENCIA PUVI
            ORDER BY PUVI.PUVI_ANIO DESC
            """, nativeQuery = true)
    List<PuntosVigenciaEntity> findAllPointsValidity();

    @Query(value = """
            SELECT
                PUVI.*
            FROM RVDIES.PUNTOSVIGENCIA PUVI
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.PUNTOSVIGENCIA PUVI
        """, nativeQuery = true)
    Page<PuntosVigenciaEntity> findAllPointsValidityPaginated(Pageable pageable);

    @Query(value = """
            SELECT
                PUVI.*
            FROM RVDIES.PUNTOSVIGENCIA PUVI
            WHERE UPPER(PUVI.PUVI_ANIO) LIKE UPPER('%' || :texto || '%')
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.PUNTOSVIGENCIA PUVI
            WHERE UPPER(PUVI.PUVI_ANIO) LIKE UPPER('%' || :texto || '%')
        """, nativeQuery = true)
    Page<PuntosVigenciaEntity> findAllPointsValidityPaginatedWithText(@Param("texto") String texto, Pageable pageable);

    @Procedure(
        name = "PuntosVigenciaEntity.deleteByProcedure"
    )
    BigDecimal deleteByProcedure(
            @Param("P_PUVI_ID")
            Long id,

            @Param("P_PUVI_REGISTRADOPOR")
            String registradoPor
    );
}