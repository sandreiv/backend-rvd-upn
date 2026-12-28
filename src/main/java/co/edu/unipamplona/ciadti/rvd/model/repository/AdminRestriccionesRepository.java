package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.CoordinacionesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionPersonaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DatosAcademicosResolucionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ResolucionDocenteCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoVinculacionListaProjection;

public interface AdminRestriccionesRepository extends JpaRepository<CoordinacionesEntity, Long> {

    @Query(value = """
            SELECT
                FAC.COOR_ID AS id,
                UNID_REG.UNID_ID AS idUnidadRegional,
                UNID_REG.UNID_NOMBRE AS nombreUnidadRegional,
                UNID_AREA.UNID_ID AS idUnidadArea,
                UNID_AREA.UNID_NOMBRE AS nombreUnidadArea,
                FAC.COOR_IDPADRE AS idCoordinacionPadre,
                NULL AS idUnidadAreaPadre,
                NULL AS nombreUnidadAreaPadre,
                FAC.COOR_ESACADEMICA AS esAcademica,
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
            INNER JOIN RVDIES.COORDINACIONES FAC
                ON FAC.COOR_IDPADRE IS NULL
            LEFT JOIN ACADEMICO.UNIDAD UNID_REG
                ON UNID_REG.UNID_ID = FAC.UNID_IDREGIONAL
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = FAC.UNID_IDAREA
            WHERE CONV.PEUN_ID = :idPeriodoUniversidad
                AND CONV.CONV_ESTADO = '1'
                AND CONV.CONV_ID = NVL(:idConvocatoria, CONV.CONV_ID)
            ORDER BY FAC.COOR_ID, CONV.CONV_ID
            """, nativeQuery = true)
    List<CoordinacionPersonaProjection> findParentCoordinations(
            @Param("idPeriodoUniversidad") Long idPeriodoUniversidad,
            @Param("idConvocatoria") Long idConvocatoria);
    
    @Query(value = """
            SELECT
                PEGE.PEGE_ID AS idPersonaGeneral,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS documentoIdentidad,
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
                UNID.UNID_NOMBRE AS nombreCoordinacion,
                CADO.ESTA_ID AS idEstadoCarga,
                CADO.ESTA_ID AS idEstado,               -- Solo dejar CADO de estado en pruebas, el flujo normal deberia llevar ESTA correctamente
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
                DCCD.DCCD_ID AS idDocumentoContrato,
                DCCD.DOVI_ID AS idDocumentoVinculacion,
                DCCD.DCCD_DATA AS data,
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
            LEFT JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = CADO.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID
                ON UNID.UNID_ID = COOR.UNID_IDAREA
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
            LEFT JOIN RVDIES.DOCUMENTOCONTRATOCARGADOCENTE DCCD
                ON DCCD.CADO_ID = CADO.CADO_ID
            WHERE TIVC.CONV_ID = :idConvocatoria
                AND CADO.ESTA_ID IN (:idsEstados)
                AND CADO.CADO_ONCEMESES IS NULL
                AND COOR.COOR_IDPADRE IN (:idsCoordinacion)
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
    List<ResolucionDocenteCargaProjection> findProfessorsByConvocatoriaAndCoordinacionAndEstados(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsCoordinacion") List<Long> idsCoordinacion,
            @Param("idsEstados") List<Long> idsEstados);
    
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
                AND TIVI.TIVI_TIPOCONTRATO = 'NORMA'
                AND TIVI.TIVI_ESPLANTA = '0'
                AND EXISTS (
                    SELECT 1
                    FROM RVDIES.CARGADOCENTE CADO
                    INNER JOIN RVDIES.COORDINACIONES COOR
                        ON COOR.COOR_ID = CADO.COOR_ID
                    WHERE CADO.TIVC_ID = TIVC.TIVC_ID
                        AND CADO.ESTA_ID IN (:idsEstados)
                        AND COOR.COOR_IDPADRE IN (:idsCoordinacion)
                )
            ORDER BY TIVI.TIVI_ID
            """, nativeQuery = true)
    List<TipoVinculacionListaProjection> findNormaLinkageTypesWithProfessorsByCallAndConvocatoriaAndEstadosForResolutions(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idsCoordinacion") List<Long> idsCoordinacion,
            @Param("idsEstados") List<Long> idsEstados);

    @Query(value = """
        SELECT
            CADO.CADO_ID AS idCargaDocente,
            PEGE.PEGE_ID AS idPersonaGeneral,
            PEGE.PEGE_DOCUMENTOIDENTIDAD AS documentoIdentidad,

            TRIM(
                TRIM(
                    NVL(PENG.PENG_PRIMERNOMBRE, '') || ' ' ||
                    NVL(PENG.PENG_SEGUNDONOMBRE, '')
                )
                || ' ' ||
                TRIM(
                    NVL(PENG.PENG_PRIMERAPELLIDO, '') || ' ' ||
                    NVL(PENG.PENG_SEGUNDOAPELLIDO, '')
                )
            ) AS nombreCompleto,

            UNID_PADRE.UNID_NOMBRE AS facultad,
            UNID.UNID_NOMBRE AS departamento,

            NVL(
                CACA.CACA_DESCRIPCION,
                CAES.CAES_DESCRIPCION
            ) AS categoria

        FROM RVDIES.CARGADOCENTE CADO

        LEFT JOIN GENERAL.PERSONAGENERAL PEGE
            ON PEGE.PEGE_ID = CADO.PEGE_ID

        LEFT JOIN GENERAL.PERSONANATURALGENERAL PENG
            ON PENG.PEGE_ID = PEGE.PEGE_ID

        LEFT JOIN RVDIES.COORDINACIONES COOR
            ON COOR.COOR_ID = CADO.COOR_ID
        
        LEFT JOIN ACADEMICO.UNIDAD UNID
            ON UNID.UNID_ID = COOR.UNID_IDAREA

        LEFT JOIN RVDIES.COORDINACIONES COOR_PADRE
            ON COOR_PADRE.COOR_ID = COOR.COOR_IDPADRE
        
        LEFT JOIN ACADEMICO.UNIDAD UNID_PADRE
            ON UNID_PADRE.UNID_ID = COOR_PADRE.UNID_IDAREA

        LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
            ON CACA.CACA_ID = CADO.CACA_ID

        LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
            ON CAES.CAES_ID = CADO.CAES_ID

        WHERE CADO.CADO_ID = :idCargaDocente
        """, nativeQuery = true)
    Optional<DatosAcademicosResolucionProjection> findAcademicDataForResolutionByIdCargaDocente(@Param("idCargaDocente") Long idCargaDocente);
}
