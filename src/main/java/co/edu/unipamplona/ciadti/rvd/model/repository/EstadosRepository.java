/**
 * Aplicación: rvd
 * Archivo: EstadosRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 06/11/2026
 * Modificaciones:
 * 06/11/2026 - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;

public interface EstadosRepository
        extends JpaRepository<EstadosEntity, Long> {

    Optional<EstadosEntity> findFirstByOrden(String orden);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT e
            FROM EstadosEntity e
            WHERE e.id = :id
            """)
    Optional<EstadosEntity> findByIdForUpdate(
            @Param("id") Long id
    );

    @Query(value = """
            SELECT ESTA.*
            FROM RVDIES.ESTADOS ESTA
            ORDER BY
                CASE
                    WHEN REGEXP_LIKE(TRIM(ESTA.ESTA_ORDEN), '^-?[0-9]+$')
                    THEN TO_NUMBER(TRIM(ESTA.ESTA_ORDEN))
                    ELSE 999999
                END ASC,
                ESTA.ESTA_ID ASC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.ESTADOS ESTA
        """, nativeQuery = true)
    Page<EstadosEntity> findAllPaginatedOrderByNumericOrdenAsc(Pageable pageable);

    @Query(value = """
            SELECT ESTA.*
            FROM RVDIES.ESTADOS ESTA
            ORDER BY
                CASE
                    WHEN REGEXP_LIKE(TRIM(ESTA.ESTA_ORDEN), '^-?[0-9]+$')
                    THEN TO_NUMBER(TRIM(ESTA.ESTA_ORDEN))
                    ELSE 999999
                END DESC,
                ESTA.ESTA_ID DESC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.ESTADOS ESTA
        """, nativeQuery = true)
    Page<EstadosEntity> findAllPaginatedOrderByNumericOrdenDesc(Pageable pageable);

    @Query(value = """
            SELECT ESTA.*
            FROM RVDIES.ESTADOS ESTA
            WHERE UPPER(ESTA.ESTA_NOMBRE) LIKE UPPER('%' || :texto || '%')
               OR UPPER(TRIM(ESTA.ESTA_ORDEN)) LIKE UPPER('%' || :texto || '%')
            ORDER BY
                CASE
                    WHEN REGEXP_LIKE(TRIM(ESTA.ESTA_ORDEN), '^-?[0-9]+$')
                    THEN TO_NUMBER(TRIM(ESTA.ESTA_ORDEN))
                    ELSE 999999
                END ASC,
                ESTA.ESTA_ID ASC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.ESTADOS ESTA
            WHERE UPPER(ESTA.ESTA_NOMBRE) LIKE UPPER('%' || :texto || '%')
               OR UPPER(TRIM(ESTA.ESTA_ORDEN)) LIKE UPPER('%' || :texto || '%')
        """, nativeQuery = true)
    Page<EstadosEntity> findAllPaginatedWithTextOrderByNumericOrdenAsc(@Param("texto") String texto, Pageable pageable);

    @Query(value = """
            SELECT ESTA.*
            FROM RVDIES.ESTADOS ESTA
            WHERE UPPER(ESTA.ESTA_NOMBRE) LIKE UPPER('%' || :texto || '%')
               OR UPPER(TRIM(ESTA.ESTA_ORDEN)) LIKE UPPER('%' || :texto || '%')
            ORDER BY
                CASE
                    WHEN REGEXP_LIKE(TRIM(ESTA.ESTA_ORDEN), '^-?[0-9]+$')
                    THEN TO_NUMBER(TRIM(ESTA.ESTA_ORDEN))
                    ELSE 999999
                END DESC,
                ESTA.ESTA_ID DESC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.ESTADOS ESTA
            WHERE UPPER(ESTA.ESTA_NOMBRE) LIKE UPPER('%' || :texto || '%')
               OR UPPER(TRIM(ESTA.ESTA_ORDEN)) LIKE UPPER('%' || :texto || '%')
        """, nativeQuery = true)
    Page<EstadosEntity> findAllPaginatedWithTextOrderByNumericOrdenDesc(@Param("texto") String texto, Pageable pageable);

    @Query(value = """
            SELECT ESTA.*
            FROM RVDIES.ESTADOS ESTA
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.ESTADOS ESTA
        """, nativeQuery = true)
    Page<EstadosEntity> findAllPaginated(Pageable pageable);

    @Query(value = """
            SELECT ESTA.*
            FROM RVDIES.ESTADOS ESTA
            WHERE UPPER(ESTA.ESTA_NOMBRE) LIKE UPPER('%' || :texto || '%')
               OR UPPER(TRIM(ESTA.ESTA_ORDEN)) LIKE UPPER('%' || :texto || '%')
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.ESTADOS ESTA
            WHERE UPPER(ESTA.ESTA_NOMBRE) LIKE UPPER('%' || :texto || '%')
               OR UPPER(TRIM(ESTA.ESTA_ORDEN)) LIKE UPPER('%' || :texto || '%')
        """, nativeQuery = true)
    Page<EstadosEntity> findAllPaginatedWithText(@Param("texto") String texto, Pageable pageable);

}
