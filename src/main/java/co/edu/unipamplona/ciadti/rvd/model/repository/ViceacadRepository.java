/**
 * Aplicación: rvd
 * Archivo: ViceacadRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: Leonel Perez
 * Fecha de creación: 22/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.CoordinacionesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaBloqueHorasProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaHorasTipoActividadProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaUltimoComentarioProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionPersonaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionResumenVerificacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoVinculacionListaProjection;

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
            WITH CARGAS_TOTALES AS (
                SELECT
                    CADO.CADO_ID AS idCargaDocente,
                    CADO.COOR_ID AS idCoordinacion,
                    CONV.CONV_ID AS idConvocatoria,
                    NVL(CADO.CADO_TOTALCONTRATO, 0) AS totalContrato
                FROM RVDIES.CARGADOCENTE CADO
                INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                    ON TIVC.TIVC_ID = CADO.TIVC_ID
                INNER JOIN RVDIES.CONVOCATORIA CONV
                    ON CONV.CONV_ID = TIVC.CONV_ID
                INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                    ON PEUN.PEUN_ID = CONV.PEUN_ID
                WHERE CONV.PEUN_ID = :idPeriodoUniversidad
                    AND CONV.CONV_ESTADO = :estadoActivo
                    AND CONV.CONV_ID = NVL(:idConvocatoria, CONV.CONV_ID)
                    AND CADO.COOR_ID IS NOT NULL
                    AND NVL(CADO.CADO_VIGENTE, '1') = '1'
                    AND NVL(CADO.CADO_ESNOVEDAD, '0') <> '1'
                    AND NOT (
                        NVL(CADO.CADO_ONCEMESES, '0') = '1'
                        AND TRIM(PEUN.PEUN_PERIODO) = '2'
                    )
            ),
            RESUMEN_TOTALES AS (
                SELECT
                    idCoordinacion,
                    idConvocatoria,
                    COUNT(*) AS totalDocentes,
                    NVL(SUM(totalContrato), 0) AS totalCarga
                FROM CARGAS_TOTALES
                GROUP BY
                    idCoordinacion,
                    idConvocatoria
            ),
            HORAS_TOTALES AS (
                SELECT
                    CT.idCoordinacion,
                    CT.idConvocatoria,
                    SUM(
                        CASE
                            WHEN REGEXP_LIKE(REPLACE(TRIM(DECD.DECD_HORAS), ',', '.'), '^[0-9]{1,10}(\\.[0-9]{1,9})?$')
                            THEN TO_NUMBER(
                                REPLACE(TRIM(DECD.DECD_HORAS), ',', '.'),
                                '9999999990D999999999',
                                'NLS_NUMERIC_CHARACTERS=''.,'''
                            )
                            ELSE 0
                        END
                    ) AS totalHoras
                FROM CARGAS_TOTALES CT
                INNER JOIN RVDIES.DETALLECARGADOCENTE DECD
                    ON DECD.CADO_ID = CT.idCargaDocente
                INNER JOIN RVDIES.TIPOACTIVIDADES TA
                    ON TA.TIAC_ID = DECD.TIAC_ID
                WHERE DECD.TIAC_ID IS NOT NULL
                GROUP BY
                    CT.idCoordinacion,
                    CT.idConvocatoria
            ),
            PENDIENTES AS (
                SELECT
                    CADO.COOR_ID AS idCoordinacion,
                    CONV.CONV_ID AS idConvocatoria,
                    COUNT(*) AS docentesPendientes
                FROM RVDIES.CARGADOCENTE CADO
                INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                    ON TIVC.TIVC_ID = CADO.TIVC_ID
                INNER JOIN RVDIES.CONVOCATORIA CONV
                    ON CONV.CONV_ID = TIVC.CONV_ID
                WHERE CONV.PEUN_ID = :idPeriodoUniversidad
                    AND CONV.CONV_ESTADO = :estadoActivo
                    AND CONV.CONV_ID = NVL(:idConvocatoria, CONV.CONV_ID)
                    AND CADO.COOR_ID IS NOT NULL
                    AND :tieneEstadosAccionables = 1
                    AND CADO.ESTA_ID IN (:idsEstadosAccionables)
                GROUP BY
                    CADO.COOR_ID,
                    CONV.CONV_ID
            ),
            CLAVES AS (
                SELECT idCoordinacion, idConvocatoria FROM RESUMEN_TOTALES
                UNION
                SELECT idCoordinacion, idConvocatoria FROM PENDIENTES
            )
            SELECT
                CL.idCoordinacion AS idCoordinacion,
                CL.idConvocatoria AS idConvocatoria,
                NVL(P.docentesPendientes, 0) AS docentesPendientes,
                NVL(RT.totalDocentes, 0) AS totalDocentes,
                NVL(HT.totalHoras, 0) AS totalHoras,
                NVL(RT.totalCarga, 0) AS totalCarga
            FROM CLAVES CL
            LEFT JOIN RESUMEN_TOTALES RT
                ON RT.idCoordinacion = CL.idCoordinacion
               AND RT.idConvocatoria = CL.idConvocatoria
            LEFT JOIN HORAS_TOTALES HT
                ON HT.idCoordinacion = CL.idCoordinacion
               AND HT.idConvocatoria = CL.idConvocatoria
            LEFT JOIN PENDIENTES P
                ON P.idCoordinacion = CL.idCoordinacion
               AND P.idConvocatoria = CL.idConvocatoria
            """, nativeQuery = true)
    List<CoordinacionResumenVerificacionProjection> findCoordinationVerificationSummaries(
            @Param("idPeriodoUniversidad") Long idPeriodoUniversidad,
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("estadoActivo") String estadoActivo,
            @Param("tieneEstadosAccionables") int tieneEstadosAccionables,
            @Param("idsEstadosAccionables") List<Long> idsEstadosAccionables);

    @Query(value = """
            SELECT
                TIVI.TIVI_ID AS id,
                TIVC.TIVC_ID AS idTipoVinculacionConvocatoria,
                CLDO.CLDO_ID AS idClasificacionDocente,
                CLDO.CLDO_DESCRIPCION AS descripcionClasificacionDocente,
                DEDO.DEDO_ID AS idDedicacionDocente,
                DEDO.DEDO_DESCRIPCION AS descripcionDedicacionDocente,
                TIVI.TIVI_MINIMO AS minimo,
                TIVI.TIVI_MAXIMO AS maximo,
                TIVI.TIVI_FORMAPAGO AS formaPago,
                TIVI.TIVI_TIPOCONTRATO AS tipoContrato,
                TO_NUMBER(TIVI.TIVI_ESPLANTA) AS esPlanta,
                TIVI.TIVI_ESMEDIOTIEMPO AS esMedioTiempo,
                TIVI.TIVI_TIPOHORAS AS tipoHoras
            FROM RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = TIVC.TIVI_ID
            LEFT JOIN ACADEMICO.CLASIFICACIONDOCENTE CLDO
                ON CLDO.CLDO_ID = TIVI.CLDO_ID
            LEFT JOIN ACADEMICO.DEDICACIONDOCENTE DEDO
                ON DEDO.DEDO_ID = TIVI.DEDO_ID
            WHERE TIVC.CONV_ID = :idConvocatoria
                AND EXISTS (
                    SELECT 1
                    FROM RVDIES.CARGADOCENTE CADO
                    WHERE CADO.TIVC_ID = TIVC.TIVC_ID
                        AND CADO.ESTA_ID IN (:idsEstados)
                        AND CADO.COOR_ID = NVL(:idCoordinacion, CADO.COOR_ID)
                )
            ORDER BY TIVI.TIVI_ID
            """, nativeQuery = true)
    List<TipoVinculacionListaProjection> findLinkageTypesWithProfessorsByCallAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsEstados") List<Long> idsEstados,
            @Param("idCoordinacion") Long idCoordinacion);

    @Query(value = """
            SELECT
                PEGE.PEGE_ID AS idPersonaGeneral,
                TRIM(
                    TRIM(PENG.PENG_PRIMERNOMBRE || ' ' || PENG.PENG_SEGUNDONOMBRE)
                    || ' ' ||
                    TRIM(PENG.PENG_PRIMERAPELLIDO || ' ' || PENG.PENG_SEGUNDOAPELLIDO)
                ) AS nombreCompleto,
                CADO.CADO_ID AS idCargaDocente,
                CADO.TIVC_ID AS idTipoVinculacionConvocatoria,
                CADO.CACA_ID AS idCategoriaCatedratico,
                CACA.CACA_DESCRIPCION AS categoriaCatedratico,
                CADO.CAES_ID AS idCategoriaEscalafon,
                CAES.CAES_DESCRIPCION AS categoriaEscalafon,
                CADO.COOR_ID AS idCoordinacion,
                CADO.ESTA_ID AS idEstadoCarga,
                ESTA.ESTA_ID AS idEstado,
                ESTA.ESTA_NOMBRE AS nombreEstado,
                ESTA.ESTA_DESCRIPCION AS descripcionEstado,
                ESTA.ESTA_ORDEN AS ordenEstado,
                ESTA.ESTA_TIPO AS tipoEstado,
                CADO.CADO_FECHAINICIO AS cargaFechaInicio,
                CADO.CADO_FECHAFIN AS cargaFechaFin,
                CADO.CADO_VALORCONTRATO AS valorContrato,
                CADO.CADO_VALORPRESTACIONES AS valorPrestaciones,
                CADO.CADO_SALARIO AS asignacionSalarial,
                CADO.CADO_TOTALCONTRATO AS totalContrato,
                CADO.CADO_HORAS AS horas,
                CADO.CADO_VALORHORA AS valorHora,
                CADO.CADO_PUNTOS AS puntos,
                CADO.CADO_VALORPUNTO AS valorPunto,
                CADO.CADO_SEMANAS AS semanas,
                CADO.CADO_ONCEMESES AS onceMeses,
                CASE
                    WHEN EXISTS (
                        SELECT 1
                        FROM RVDIES.DETALLECARGADOCENTE DECD
                        WHERE DECD.CADO_ID = CADO.CADO_ID
                    )
                    THEN 1
                    ELSE 0
                END AS tieneActividades
            FROM RVDIES.CARGADOCENTE CADO
            INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                ON TIVC.TIVC_ID = CADO.TIVC_ID
            LEFT JOIN GENERAL.PERSONAGENERAL PEGE
                ON PEGE.PEGE_ID = CADO.PEGE_ID
            LEFT JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID
            LEFT JOIN RVDIES.ESTADOCARGA ESCA
                ON ESCA.CADO_ID = CADO.CADO_ID
               AND ESCA.ESCA_ID = (
                    SELECT MAX(ULTIMO.ESCA_ID)
                    FROM RVDIES.ESTADOCARGA ULTIMO
                    WHERE ULTIMO.CADO_ID = CADO.CADO_ID
               )
            LEFT JOIN RVDIES.ESTADOS ESTA
                ON ESTA.ESTA_ID = ESCA.ESTA_IDNUEVO
            LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                ON CACA.CACA_ID = CADO.CACA_ID
            LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
                ON CAES.CAES_ID = CADO.CAES_ID
            WHERE TIVC.CONV_ID = :idConvocatoria
                AND CADO.ESTA_ID IN (:idsEstados)
                AND CADO.COOR_ID = NVL(:idCoordinacion, CADO.COOR_ID)
            ORDER BY
                CADO.TIVC_ID,
                CASE
                    WHEN PEGE.PEGE_ID IS NULL THEN 1
                    WHEN TRIM(
                        TRIM(PENG.PENG_PRIMERNOMBRE || ' ' || PENG.PENG_SEGUNDONOMBRE)
                        || ' ' ||
                        TRIM(PENG.PENG_PRIMERAPELLIDO || ' ' || PENG.PENG_SEGUNDOAPELLIDO)
                    ) IS NULL THEN 1
                    ELSE 0
                END,
                UPPER(TRIM(
                    TRIM(PENG.PENG_PRIMERNOMBRE || ' ' || PENG.PENG_SEGUNDONOMBRE)
                    || ' ' ||
                    TRIM(PENG.PENG_PRIMERAPELLIDO || ' ' || PENG.PENG_SEGUNDOAPELLIDO)
                )) NULLS LAST
            """, nativeQuery = true)
    List<DocenteCargaProjection> findProfessorsByConvocatoriaAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsEstados") List<Long> idsEstados,
            @Param("idCoordinacion") Long idCoordinacion);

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
                    AND CADO.COOR_ID = NVL(:idCoordinacion, CADO.COOR_ID)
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
            @Param("idsEstados") List<Long> idsEstados,
            @Param("idCoordinacion") Long idCoordinacion);

    @Query(value = """
            SELECT
                CADO.CADO_ID AS idCargaDocente,
                DECD.TIAC_ID AS idTipoActividad,
                SUM(
                    CASE
                        WHEN REGEXP_LIKE(REPLACE(TRIM(DECD.DECD_HORAS), ',', '.'), '^[0-9]{1,10}(\\.[0-9]{1,9})?$')
                        THEN TO_NUMBER(
                            REPLACE(TRIM(DECD.DECD_HORAS), ',', '.'),
                            '9999999990D999999999',
                            'NLS_NUMERIC_CHARACTERS=''.,'''
                        )
                        ELSE 0
                    END
                ) AS horas
            FROM RVDIES.CARGADOCENTE CADO
            INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                ON TIVC.TIVC_ID = CADO.TIVC_ID
            INNER JOIN RVDIES.DETALLECARGADOCENTE DECD
                ON DECD.CADO_ID = CADO.CADO_ID
            WHERE TIVC.CONV_ID = :idConvocatoria
                AND CADO.ESTA_ID IN (:idsEstados)
                AND CADO.COOR_ID = NVL(:idCoordinacion, CADO.COOR_ID)
                AND DECD.TIAC_ID IS NOT NULL
            GROUP BY
                CADO.CADO_ID,
                DECD.TIAC_ID
            """, nativeQuery = true)
    List<CargaHorasTipoActividadProjection> findHorasPorCargaYTipoActividadByConvocatoriaAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsEstados") List<Long> idsEstados,
            @Param("idCoordinacion") Long idCoordinacion);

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
                AND CADO.COOR_ID = NVL(:idCoordinacion, CADO.COOR_ID)
                AND TRIM(ESCA.ESCA_COMENTARIO) IS NOT NULL
            """, nativeQuery = true)
    List<CargaUltimoComentarioProjection> findLatestCommentsByConvocatoriaAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsEstados") List<Long> idsEstados,
            @Param("idCoordinacion") Long idCoordinacion);
}
