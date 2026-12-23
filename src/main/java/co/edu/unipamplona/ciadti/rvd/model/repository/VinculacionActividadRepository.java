/**
 * Aplicación: rvd
 * Archivo: VinculacionActividadRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 25/11/2026
 * Modificaciones:
 * 25/11/2026 - Juan Diego Florez Vera - Creación inicial para administración de tablas básicas
 * 30/11/2026 - Juan Diego Florez Vera - El catálogo de actividades pasa a exponer el
 *              árbol completo (idPadre) para el selector jerárquico del frontend
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.VinculacionActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.IdNombreGrupoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoActividadVinculacionArbolProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.VinculacionActividadProjection;

public interface VinculacionActividadRepository
        extends JpaRepository<VinculacionActividadesEntity, Long> {

    /**
     * Listado con los nombres de los dos catálogos asociados.
     * RVDIES.VINCULACIONACTIVIDADES no tiene FK declarada: la relación con
     * TIPOVINCULACION y TIPOACTIVIDADES es lógica.
     */
    @Query(value = """
            SELECT
                VIAC.VIAC_ID AS id,
                VIAC.TIVI_ID AS idTipoVinculacion,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION
                    AS tipoVinculacion,
                VIAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS tipoActividad,
                VIAC.VIAC_ESTADO AS estado,
                VIAC.VIAC_MINIMOHORAS AS minimoHoras,
                VIAC.VIAC_MAXIMOHORAS AS maximoHoras
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = VIAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = VIAC.TIAC_ID
            ORDER BY
                CL.CLDO_DESCRIPCION,
                DE.DEDO_DESCRIPCION,
                TIAC.TIAC_ORDEN,
                TIAC.TIAC_NOMBRE
            """, nativeQuery = true)
    List<VinculacionActividadProjection> findAllVinculacionActividades();

    @Query(value = """
            SELECT
                VIAC.VIAC_ID AS id,
                VIAC.TIVI_ID AS idTipoVinculacion,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION
                    AS tipoVinculacion,
                VIAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS tipoActividad,
                VIAC.VIAC_ESTADO AS estado,
                VIAC.VIAC_MINIMOHORAS AS minimoHoras,
                VIAC.VIAC_MAXIMOHORAS AS maximoHoras
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = VIAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = VIAC.TIAC_ID
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
        """, nativeQuery = true)
    Page<VinculacionActividadProjection> findAllVinculacionActividadesPaginated(Pageable pageable);

    @Query(value = """
            SELECT
                VIAC.VIAC_ID AS id,
                VIAC.TIVI_ID AS idTipoVinculacion,
                CL.CLDO_DESCRIPCION || ' - ' || DE.DEDO_DESCRIPCION
                    AS tipoVinculacion,
                VIAC.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS tipoActividad,
                VIAC.VIAC_ESTADO AS estado,
                VIAC.VIAC_MINIMOHORAS AS minimoHoras,
                VIAC.VIAC_MAXIMOHORAS AS maximoHoras
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = VIAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = VIAC.TIAC_ID
            WHERE (
                UPPER(CL.CLDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(DE.DEDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(TIAC.TIAC_NOMBRE) LIKE UPPER('%' || :texto || '%')
            )
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = VIAC.TIVI_ID
            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CL
                ON CL.CLDO_ID = TIVI.CLDO_ID
            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DE
                ON DE.DEDO_ID = TIVI.DEDO_ID
            INNER JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = VIAC.TIAC_ID
            WHERE (
                UPPER(CL.CLDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(DE.DEDO_DESCRIPCION) LIKE UPPER('%' || :texto || '%')
                OR UPPER(TIAC.TIAC_NOMBRE) LIKE UPPER('%' || :texto || '%')
            )
        """, nativeQuery = true)
    Page<VinculacionActividadProjection> findAllVinculacionActividadesPaginatedWithText(@Param("texto") String texto, Pageable pageable);

    @Query(value = """
            SELECT
                COUNT(*)
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
            WHERE VIAC.TIVI_ID = :idTipoVinculacion
                AND VIAC.TIAC_ID = :idTipoActividad
            """, nativeQuery = true)
    long countByVinculacionAndActividad(
            @Param("idTipoVinculacion") Long idTipoVinculacion,
            @Param("idTipoActividad") Long idTipoActividad
    );

    @Query(value = """
            SELECT
                COUNT(*)
            FROM RVDIES.VINCULACIONACTIVIDADES VIAC
            WHERE VIAC.TIVI_ID = :idTipoVinculacion
                AND VIAC.TIAC_ID = :idTipoActividad
                AND VIAC.VIAC_ID <> :id
            """, nativeQuery = true)
    long countByVinculacionAndActividadAndIdNot(
            @Param("idTipoVinculacion") Long idTipoVinculacion,
            @Param("idTipoActividad") Long idTipoActividad,
            @Param("id") Long id
    );

    @Query(value = """
            SELECT
                COUNT(*)
            FROM RVDIES.TIPOVINCULACION TIVI
            WHERE TIVI.TIVI_ID = :id
            """, nativeQuery = true)
    long countTipoVinculacion(
            @Param("id") Long id
    );

    @Query(value = """
            SELECT
                COUNT(*)
            FROM RVDIES.TIPOACTIVIDADES TIAC
            WHERE TIAC.TIAC_ID = :id
            """, nativeQuery = true)
    long countTipoActividad(
            @Param("id") Long id
    );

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
     * Árbol completo de actividades (RVDIES.TIPOACTIVIDADES) para el selector
     * jerárquico del formulario de vinculación de actividades.
     *
     * <p>Se incluyen todos los nodos activos y, además, sus ancestros aunque
     * estén inactivos: un padre inactivo se muestra deshabilitado para que la
     * rama activa que cuelga de él siga siendo legible dentro del árbol. Sólo
     * son seleccionables los nodos activos.</p>
     *
     * <p>También se incluyen las actividades ya referenciadas por una
     * vinculación (y sus ancestros) para que, al editar ese registro, el
     * selector muestre el valor vigente en vez de quedar en blanco.</p>
     */
    @Query(value = """
            SELECT
                ARBOL.TIAC_ID AS id,
                ARBOL.TIAC_IDPADRE AS idPadre,
                ARBOL.TIAC_NOMBRE AS nombre,
                ARBOL.TIAC_ORDEN AS orden,
                ARBOL.TIAC_ESTADO AS estado
            FROM (
                SELECT
                    TIAC.TIAC_ID,
                    TIAC.TIAC_IDPADRE,
                    TIAC.TIAC_NOMBRE,
                    TIAC.TIAC_ORDEN,
                    TIAC.TIAC_ESTADO,
                    SYS_CONNECT_BY_PATH(
                        LPAD(NVL(TIAC.TIAC_ORDEN, '999999'), 6, '0')
                            || '/' || LPAD(TIAC.TIAC_ID, 12, '0'),
                        '>'
                    ) AS RUTA
                FROM RVDIES.TIPOACTIVIDADES TIAC
                START WITH TIAC.TIAC_IDPADRE IS NULL
                CONNECT BY PRIOR TIAC.TIAC_ID = TIAC.TIAC_IDPADRE
            ) ARBOL
            WHERE ARBOL.TIAC_ID IN (
                SELECT ACTIVO.TIAC_ID
                FROM RVDIES.TIPOACTIVIDADES ACTIVO
                WHERE ACTIVO.TIAC_ESTADO = '1'
                UNION
                SELECT ANCESTRO.TIAC_ID
                FROM RVDIES.TIPOACTIVIDADES ANCESTRO
                START WITH ANCESTRO.TIAC_ESTADO = '1'
                CONNECT BY PRIOR ANCESTRO.TIAC_IDPADRE = ANCESTRO.TIAC_ID
                UNION
                SELECT REFERENCIADA.TIAC_ID
                FROM RVDIES.TIPOACTIVIDADES REFERENCIADA
                START WITH REFERENCIADA.TIAC_ID IN (
                    SELECT VIAC.TIAC_ID
                    FROM RVDIES.VINCULACIONACTIVIDADES VIAC
                )
                CONNECT BY PRIOR REFERENCIADA.TIAC_IDPADRE = REFERENCIADA.TIAC_ID
            )
            ORDER BY ARBOL.RUTA
            """, nativeQuery = true)
    List<TipoActividadVinculacionArbolProjection>
            findArbolTiposActividad();
}
