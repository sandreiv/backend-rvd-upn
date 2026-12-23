package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionEntity;

public interface TipoVinculacionRepository
        extends JpaRepository<TipoVinculacionEntity, Long> {

    @Query("""
            SELECT t
            FROM TipoVinculacionEntity t
            LEFT JOIN FETCH t.clasificacionDocente
            LEFT JOIN FETCH t.dedicacionDocente
            ORDER BY t.id ASC
            """)
    List<TipoVinculacionEntity> findAllWithDetails();

    List<TipoVinculacionEntity> findAllByOrderByIdAsc();

    @Query(value = """
            SELECT TIVI.*
            FROM RVDIES.TIPOVINCULACION TIVI
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.TIPOVINCULACION TIVI
        """, nativeQuery = true)
    Page<TipoVinculacionEntity> findAllPaginated(Pageable pageable);

    @Query(value = """
            SELECT TIVI.*
            FROM RVDIES.TIPOVINCULACION TIVI
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CLDO
                ON CLDO.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DEDO
                ON DEDO.DEDO_ID = TIVI.DEDO_ID
            WHERE (
                UPPER(CLDO.CLDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(DEDO.DEDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
            )
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.TIPOVINCULACION TIVI
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CLDO
                ON CLDO.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DEDO
                ON DEDO.DEDO_ID = TIVI.DEDO_ID
            WHERE (
                UPPER(CLDO.CLDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(DEDO.DEDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
            )
        """, nativeQuery = true)
    Page<TipoVinculacionEntity> findAllPaginatedWithText(@Param("texto") String texto, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT t
            FROM TipoVinculacionEntity t
            WHERE t.id = :id
            """)
    Optional<TipoVinculacionEntity> findByIdForUpdate(
            @Param("id") Long id
    );

    List<TipoVinculacionEntity>
            findAllByIdClasificacionDocenteAndIdDedicacionDocente(
                    Long idClasificacionDocente,
                    Long idDedicacionDocente
            );

    @Query("""
            SELECT COUNT(t)
            FROM TipoVinculacionConvocatoriaEntity t
            WHERE t.idTipoVinculacion = :id
            """)
    long countAssociatedCalls(
            @Param("id") Long id
    );

    @Query("""
            SELECT COUNT(v)
            FROM VinculacionActividadesEntity v
            WHERE v.idTipoVinculacion = :id
            """)
    long countAssociatedActivities(
            @Param("id") Long id
    );

    @Query("""
            SELECT COUNT(r)
            FROM RestriccionActividadesEntity r
            WHERE r.idTipoVinculacion = :id
            """)
    long countAssociatedRestrictions(
            @Param("id") Long id
    );

    @Procedure(name = "TipoVinculacionEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
            @Param("P_TIVI_ID") Long id,
            @Param("P_TIVI_REGISTRADOPOR") String registradoPor
    );

}