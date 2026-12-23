/**
 * Aplicación: rvd
 * Archivo: ViceacadRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 22/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.CoordinacionesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaBloqueHorasProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaUltimoComentarioProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionPersonaProjection;

public interface ViceacadRepository extends JpaRepository<CoordinacionesEntity, Long> {

    @Query(value = """
            SELECT
                COOR.COOR_ID AS id,
                UNID_REG.UNID_ID AS idUnidadRegional,
                UNID_REG.UNID_NOMBRE AS nombreUnidadRegional,
                UNID_AREA.UNID_ID AS idUnidadArea,
                UNID_AREA.UNID_NOMBRE AS nombreUnidadArea,
                COOR.COOR_IDPADRE AS idCoordinacionPadre,
                UNID_AREA_PADRE.UNID_ID AS idUnidadAreaPadre,
                UNID_AREA_PADRE.UNID_NOMBRE AS nombreUnidadAreaPadre,
                COOR.COOR_ESACADEMICA AS esAcademica,
                CONV.CONV_ID AS idConvocatoria,
                CONV.CONV_NOMBRE AS nombreConvocatoria,
                CONV.CONV_DESCRIPCION AS descripcionConvocatoria,
                CONV.CONV_ESTADO AS estadoConvocatoria,
                PEUN.PEUN_ID AS idPeriodoUniversidad,
                PEUN.PEUN_ANO AS anioPeriodo,
                PEUN.PEUN_PERIODO AS periodo
            FROM RVDIES.CONVOCATORIA CONV
            INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = CONV.PEUN_ID
            CROSS JOIN RVDIES.COORDINACIONES COOR
            LEFT JOIN ACADEMICO.UNIDAD UNID_REG
                ON UNID_REG.UNID_ID = COOR.UNID_IDREGIONAL
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            LEFT JOIN RVDIES.COORDINACIONES COOR_PADRE
                ON COOR_PADRE.COOR_ID = COOR.COOR_IDPADRE
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA_PADRE
                ON UNID_AREA_PADRE.UNID_ID = COOR_PADRE.UNID_IDAREA
            WHERE CONV.PEUN_ID = :idPeriodoUniversidad
                AND CONV.CONV_ESTADO = :estadoActivo
                AND CONV.CONV_ID = NVL(:idConvocatoria, CONV.CONV_ID)
            ORDER BY
                UNID_REG.UNID_NOMBRE NULLS LAST,
                UNID_AREA.UNID_NOMBRE NULLS LAST,
                COOR.COOR_ID,
                CONV.CONV_ID
            """, nativeQuery = true)
    List<CoordinacionPersonaProjection> findAllCoordinationsByCall(
            @Param("idPeriodoUniversidad") Long idPeriodoUniversidad,
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("estadoActivo") String estadoActivo);

    @Query(value = """
            WITH HORAS_DETALLE AS (
                SELECT
                    CADO.CADO_ID AS idCargaDocente,
                    DECD.TIAC_ID AS idTipoActividad,
                    SUM(
                        NVL(
                            TO_NUMBER(
                                REPLACE(TRIM(DECD.DECD_HORAS), ',', '.')
                                DEFAULT NULL ON CONVERSION ERROR
                            ),
                            0
                        )
                    ) AS horas
                FROM RVDIES.CARGADOCENTE CADO
                INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                    ON TIVC.TIVC_ID = CADO.TIVC_ID
                INNER JOIN RVDIES.DETALLECARGADOCENTE DECD
                    ON DECD.CADO_ID = CADO.CADO_ID
                WHERE TIVC.CONV_ID = :idConvocatoria
                    AND CADO.ESTA_ID IN (:idsEstados)
                    AND DECD.TIAC_ID IS NOT NULL
                GROUP BY
                    CADO.CADO_ID,
                    DECD.TIAC_ID
            ),
            CADENA (
                idCargaDocente,
                idTipoActividad,
                idPadre,
                nombre,
                orden,
                horas,
                nivel
            ) AS (
                SELECT
                    H.idCargaDocente,
                    TA.TIAC_ID,
                    TA.TIAC_IDPADRE,
                    TA.TIAC_NOMBRE,
                    TA.TIAC_ORDEN,
                    H.horas,
                    1
                FROM HORAS_DETALLE H
                INNER JOIN RVDIES.TIPOACTIVIDADES TA
                    ON TA.TIAC_ID = H.idTipoActividad
                UNION ALL
                SELECT
                    C.idCargaDocente,
                    PADRE.TIAC_ID,
                    PADRE.TIAC_IDPADRE,
                    PADRE.TIAC_NOMBRE,
                    PADRE.TIAC_ORDEN,
                    C.horas,
                    C.nivel + 1
                FROM CADENA C
                INNER JOIN RVDIES.TIPOACTIVIDADES PADRE
                    ON PADRE.TIAC_ID = C.idPadre
                WHERE C.nivel < 20
                    AND C.idPadre IS NOT NULL
            )
            SELECT
                idCargaDocente,
                idTipoActividad AS idTipoActividadRaiz,
                nombre AS nombreTipoActividadRaiz,
                SUM(horas) AS horas
            FROM CADENA
            WHERE idPadre IS NULL
            GROUP BY
                idCargaDocente,
                idTipoActividad,
                nombre
            ORDER BY
                idCargaDocente,
                MIN(orden) NULLS LAST,
                nombre
            """, nativeQuery = true)
    List<CargaBloqueHorasProjection> findActivityBlockHoursByConvocatoriaAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsEstados") List<Long> idsEstados);

    @Query(value = """
            SELECT
                CADO.CADO_ID AS idCargaDocente,
                TRIM(ESCA.ESCA_COMENTARIO) AS ultimoComentario
            FROM RVDIES.CARGADOCENTE CADO
            INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                ON TIVC.TIVC_ID = CADO.TIVC_ID
            INNER JOIN RVDIES.ESTADOCARGA ESCA
                ON ESCA.CADO_ID = CADO.CADO_ID
               AND ESCA.ESCA_ID = (
                    SELECT MAX(ULTIMO.ESCA_ID)
                    FROM RVDIES.ESTADOCARGA ULTIMO
                    WHERE ULTIMO.CADO_ID = CADO.CADO_ID
               )
            WHERE TIVC.CONV_ID = :idConvocatoria
                AND CADO.ESTA_ID IN (:idsEstados)
                AND TRIM(ESCA.ESCA_COMENTARIO) IS NOT NULL
            """, nativeQuery = true)
    List<CargaUltimoComentarioProjection> findLatestCommentsByConvocatoriaAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsEstados") List<Long> idsEstados);
}
