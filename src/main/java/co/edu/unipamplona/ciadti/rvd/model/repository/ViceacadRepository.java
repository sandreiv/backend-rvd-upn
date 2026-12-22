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
            INNER JOIN RVDIES.COORDINACIONES COOR
                ON (
                    COOR.COOR_IDPADRE IS NOT NULL
                    OR EXISTS (
                        SELECT 1
                        FROM RVDIES.CARGADOCENTE CADO
                        INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                            ON TIVC.TIVC_ID = CADO.TIVC_ID
                        WHERE CADO.COOR_ID = COOR.COOR_ID
                            AND TIVC.CONV_ID = CONV.CONV_ID
                    )
                )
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
                UNID_AREA_PADRE.UNID_NOMBRE NULLS LAST,
                UNID_AREA.UNID_NOMBRE NULLS LAST,
                COOR.COOR_ID,
                CONV.CONV_ID
            """, nativeQuery = true)
    List<CoordinacionPersonaProjection> findAllCoordinationsByCall(
            @Param("idPeriodoUniversidad") Long idPeriodoUniversidad,
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("estadoActivo") String estadoActivo);
}
