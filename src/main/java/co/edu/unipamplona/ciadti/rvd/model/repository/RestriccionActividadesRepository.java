/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadesRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 09/11/2026
 * Modificaciones:
 * 09/11/2026 - Creación inicial.
 * 02/12/2026 - Juan Diego Florez Vera - Consultas de administración de la tabla
 *              básica: listado, duplicados, validación de catálogos y catálogo
 *              de actividades de primer nivel.
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.RestriccionActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.IdNombreGrupoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.RestriccionActividadAdministracionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.RestriccionActividadListadoProjection;

public interface RestriccionActividadesRepository
        extends JpaRepository<RestriccionActividadesEntity, Long> {

    @Query(value = """
            SELECT
                REAC.REAC_ID AS id,
                REAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS nombreTipoActividad
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            LEFT JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = REAC.TIAC_ID
            WHERE REAC.TIVI_ID = :idTipoVinculacion
            ORDER BY
                CASE
                    WHEN REGEXP_LIKE(NVL(TIAC.TIAC_ORDEN, '0'), '^[0-9]+$')
                    THEN TO_NUMBER(TIAC.TIAC_ORDEN)
                    ELSE 999999
                END,
                TIAC.TIAC_NOMBRE,
                REAC.REAC_ID
            """, nativeQuery = true)
    List<RestriccionActividadListadoProjection> findByIdTipoVinculacion(
            @Param("idTipoVinculacion") Long idTipoVinculacion);

    // =====================================================================
    // CONSULTAS DE ADMINISTRACIÓN (pantalla de tabla básica)
    // =====================================================================

    /**
     * Listado completo de RVDIES.RESTRICCIONACTIVIDADES con los nombres del
     * tipo de vinculación y de la actividad resueltos.
     *
     * <p>Las relaciones con RVDIES.TIPOVINCULACION y RVDIES.TIPOACTIVIDADES son
     * lógicas: la tabla no tiene FK declarada.</p>
     */
    @Query(value = """
            SELECT
                REAC.REAC_ID AS id,
                REAC.TIVI_ID AS idTipoVinculacion,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION
                    AS tipoVinculacion,
                REAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS tipoActividad
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = REAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = REAC.TIAC_ID
            ORDER BY
                CL.CLDO_DESCRIPCION,
                DE.DEDO_DESCRIPCION,
                TIAC.TIAC_NOMBRE,
                REAC.REAC_ID
            """, nativeQuery = true)
    List<RestriccionActividadAdministracionProjection>
            findAllRestricciones();

    @Query(value = """
            SELECT
                REAC.REAC_ID AS id,
                REAC.TIVI_ID AS idTipoVinculacion,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION
                    AS tipoVinculacion,
                REAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS tipoActividad
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = REAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = REAC.TIAC_ID
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
        """, nativeQuery = true)
    Page<RestriccionActividadAdministracionProjection> findAllRestriccionesPaginated(Pageable pageable);

    @Query(value = """
            SELECT
                REAC.REAC_ID AS id,
                REAC.TIVI_ID AS idTipoVinculacion,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION
                    AS tipoVinculacion,
                REAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS tipoActividad
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = REAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = REAC.TIAC_ID
            WHERE (
                UPPER(CL.CLDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(DE.DEDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(TIAC.TIAC_NOMBRE) LIKE UPPER('%' || :texto || '%')
            )
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = REAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = REAC.TIAC_ID
            WHERE (
                UPPER(CL.CLDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(DE.DEDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(TIAC.TIAC_NOMBRE) LIKE UPPER('%' || :texto || '%')
            )
        """, nativeQuery = true)
    Page<RestriccionActividadAdministracionProjection> findAllRestriccionesPaginatedWithText(@Param("texto") String texto, Pageable pageable);

    @Query(value = """
            SELECT COUNT(*)
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            WHERE REAC.TIVI_ID = :idTipoVinculacion
                AND REAC.TIAC_ID = :idTipoActividad
            """, nativeQuery = true)
    long countByVinculacionYActividad(
            @Param("idTipoVinculacion") Long idTipoVinculacion,
            @Param("idTipoActividad") Long idTipoActividad
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM RVDIES.RESTRICCIONACTIVIDADES REAC
            WHERE REAC.TIVI_ID = :idTipoVinculacion
                AND REAC.TIAC_ID = :idTipoActividad
                AND REAC.REAC_ID <> :id
            """, nativeQuery = true)
    long countByVinculacionYActividadAndIdNot(
            @Param("idTipoVinculacion") Long idTipoVinculacion,
            @Param("idTipoActividad") Long idTipoActividad,
            @Param("id") Long id
    );

    @Query(value = """
            SELECT COUNT(*)
            FROM RVDIES.TIPOVINCULACION TIVI
            WHERE TIVI.TIVI_ID = :id
            """, nativeQuery = true)
    long countTipoVinculacion(
            @Param("id") Long id
    );

    /**
     * Cuenta la actividad sólo si es de primer nivel
     * (RVDIES.TIPOACTIVIDADES.TIAC_IDPADRE IS NULL). Una actividad con padre
     * no se puede restringir: al ocultarla desaparecería todo su subárbol.
     */
    @Query(value = """
            SELECT COUNT(*)
            FROM RVDIES.TIPOACTIVIDADES TIAC
            WHERE TIAC.TIAC_ID = :id
                AND TIAC.TIAC_IDPADRE IS NULL
            """, nativeQuery = true)
    long countTipoActividadPrimerNivel(
            @Param("id") Long id
    );

    /**
     * Catálogo de tipos de vinculación para el formulario. El nombre se compone
     * con los dos catálogos que viven en ACADEMICO.
     */
    @Query(value = """
            SELECT
                TIVI.TIVI_ID AS id,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION AS nombre,
                CAST(NULL AS VARCHAR2(100)) AS grupo
            FROM RVDIES.TIPOVINCULACION TIVI
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            ORDER BY
                CL.CLDO_DESCRIPCION,
                DE.DEDO_DESCRIPCION
            """, nativeQuery = true)
    List<IdNombreGrupoProjection> findTiposVinculacion();

    /**
     * Catálogo de actividades de primer nivel (sin TIAC_IDPADRE): son las únicas
     * que se pueden restringir en un tipo de vinculación.
     */
    @Query(value = """
            SELECT
                TIAC.TIAC_ID AS id,
                TIAC.TIAC_NOMBRE AS nombre,
                CAST(NULL AS VARCHAR2(100)) AS grupo
            FROM RVDIES.TIPOACTIVIDADES TIAC
            WHERE TIAC.TIAC_IDPADRE IS NULL
            ORDER BY
                CASE
                    WHEN REGEXP_LIKE(NVL(TIAC.TIAC_ORDEN, '0'), '^[0-9]+$')
                    THEN TO_NUMBER(TIAC.TIAC_ORDEN)
                    ELSE 999999
                END,
                TIAC.TIAC_NOMBRE
            """, nativeQuery = true)
    List<IdNombreGrupoProjection> findTiposActividadPrimerNivel();
}

/* 09/11/2026 */
