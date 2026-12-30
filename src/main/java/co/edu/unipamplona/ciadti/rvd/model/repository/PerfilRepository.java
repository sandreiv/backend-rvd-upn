package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.Optional;
import java.math.BigDecimal;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.query.Procedure;

import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;

public interface PerfilRepository
        extends JpaRepository<PerfilEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT p
            FROM PerfilEntity p
            WHERE p.id = :id
            """)
    Optional<PerfilEntity> findByIdForUpdate(
            @Param("id") Long id
    );

    @Query(value = """
            SELECT PERF.*
            FROM RVDIES.PERFILES PERF
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.PERFILES PERF
        """, nativeQuery = true)
    Page<PerfilEntity> findAllPaginated(Pageable pageable);

    @Query(value = """
            SELECT PERF.*
            FROM RVDIES.PERFILES PERF
            WHERE (
                UPPER(PERF.PERF_NOMBRE) LIKE UPPER('%' || :texto || '%')
                OR UPPER(PERF.PERF_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(PERF.PERF_CODIGO) LIKE UPPER('%' || :texto || '%')
            )
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.PERFILES PERF
            WHERE (
                UPPER(PERF.PERF_NOMBRE) LIKE UPPER('%' || :texto || '%')
                OR UPPER(PERF.PERF_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(PERF.PERF_CODIGO) LIKE UPPER('%' || :texto || '%')
            )
        """, nativeQuery = true)
    Page<PerfilEntity> findAllPaginatedWithText(@Param("texto") String texto, Pageable pageable);

    @Query("""
            SELECT p
            FROM PerfilEntity p
            WHERE UPPER(TRIM(p.nombre)) = UPPER(TRIM(:nombre))
            """)
    Optional<PerfilEntity> findByNombreIgnoreCase(
            @Param("nombre") String nombre
    );

    @Query("""
            SELECT p
            FROM PerfilEntity p
            WHERE UPPER(TRIM(p.codigo)) = UPPER(TRIM(:codigo))
            """)
    Optional<PerfilEntity> findByCodigoIgnoreCase(
            @Param("codigo") String codigo
    );

    @Query(value = """
            SELECT PERF.*
            FROM RVDIES.PERFILES PERF
            WHERE PERF.PERF_ESPROCESO = :esProceso
              AND PERF.PERF_PROCESO IS NOT NULL
              AND INSTR(
                    ',' || UPPER(REPLACE(PERF.PERF_PROCESO, ' ', '')) || ',',
                    ',' || UPPER(TRIM(:codigoProceso)) || ','
                  ) > 0
            ORDER BY PERF.PERF_ID ASC
            FETCH FIRST 1 ROWS ONLY
            """, nativeQuery = true)
    Optional<PerfilEntity> findByProcesoAndEsProceso(@Param("codigoProceso") String codigoProceso, @Param("esProceso") String esProceso);

    @Query(value = """
            SELECT COUNT(*)
            FROM RVDIES.PERFILES PERF
            WHERE PERF.PERF_ESPROCESO = :esProceso
              AND PERF.PERF_PROCESO IS NOT NULL
              AND INSTR(
                    ',' || UPPER(REPLACE(PERF.PERF_PROCESO, ' ', '')) || ',',
                    ',' || UPPER(TRIM(:codigoProceso)) || ','
                  ) > 0
              AND (:excludeId IS NULL OR PERF.PERF_ID <> :excludeId)
            """, nativeQuery = true)
    BigDecimal countByProcesoAndEsProcesoExcludingId(
            @Param("codigoProceso") String codigoProceso,
            @Param("esProceso") String esProceso,
            @Param("excludeId") Long excludeId
    );

    @Query("""
            SELECT COUNT(p) > 0
            FROM PerfilEntity p
            WHERE UPPER(TRIM(p.codigo)) = UPPER(TRIM(:codigo))
              AND (:excludeId IS NULL OR p.id <> :excludeId)
            """)
    boolean existsByCodigoIgnoreCaseAndIdNot(@Param("codigo") String codigo, @Param("excludeId") Long excludeId);

    @Procedure(name = "PerfilEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
                @Param("P_PERF_ID") Long id,
                @Param("P_PERF_REGISTRADOPOR") String registradoPor
    );

}