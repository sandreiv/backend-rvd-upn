/**
 * Aplicación: rvd
 * Archivo: DecanoRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Creación inicial. Listado de coordinaciones hijas del decano.
 * 01/12/2026 - Validación de coordinación hija del decano.
 * 01/12/2026 - Listado de docentes filtrado por estados del perfil.
 * 01/12/2026 - Tipos de vinculación con docentes en CARGADOCENTE.
 * 01/12/2026 - Detalles de resumen de carga docente.
 * 03/12/2026 - Tipos de vinculación y docentes filtrados por estados del perfil.
 * 17/12/2026 - MATE_CODIGOMATERIA del detalle se compara como texto.
 * 20/12/2026 - TIVI_ESPLANTA se convierte a número en los listados de tipos.
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.CoordinacionesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionPersonaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoVinculacionListaProjection;

public interface DecanoRepository extends JpaRepository<CoordinacionesEntity, Long> {

    @Query(value = """
            SELECT COOR.COOR_ID
            FROM RVDIES.PERSONACOORDINACION PECO
            INNER JOIN RVDIES.COORDINACIONES FAC
                ON FAC.COOR_ID = PECO.COOR_ID
                AND FAC.COOR_IDPADRE IS NULL
            INNER JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_IDPADRE = FAC.COOR_ID
            WHERE PECO.PEGE_ID = :idPersona
                AND NVL(PECO.PECO_ESTADO, '1') = '1'
                AND COOR.COOR_ID = :idCoordinacion
            FETCH FIRST 1 ROW ONLY
            """, nativeQuery = true)
    Long findChildCoordinationIdForDean(
            @Param("idPersona") Long idPersona,
            @Param("idCoordinacion") Long idCoordinacion);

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
                )
            ORDER BY TIVI.TIVI_ID
            """, nativeQuery = true)
    List<TipoVinculacionListaProjection> findLinkageTypesWithProfessorsByCall(
            @Param("idConvocatoria") Long idConvocatoria);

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
            WHERE CADO.TIVC_ID = :idTipoVinculacionConvocatoria
                AND CADO.ESTA_ID IN (:idsEstados)
            ORDER BY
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
    List<DocenteCargaProjection> findProfessorsByTipoVinculacionAndEstados(
            @Param("idTipoVinculacionConvocatoria") Long idTipoVinculacionConvocatoria,
            @Param("idsEstados") List<Long> idsEstados);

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
            INNER JOIN RVDIES.PERSONACOORDINACION PECO
                ON PECO.PEGE_ID = :idPersona
                AND NVL(PECO.PECO_ESTADO, '1') = '1'
            INNER JOIN RVDIES.COORDINACIONES FAC
                ON FAC.COOR_ID = PECO.COOR_ID
                AND FAC.COOR_IDPADRE IS NULL
            INNER JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_IDPADRE = FAC.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID_REG
                ON UNID_REG.UNID_ID = COOR.UNID_IDREGIONAL
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            LEFT JOIN RVDIES.COORDINACIONES COOR_PADRE
                ON COOR_PADRE.COOR_ID = COOR.COOR_IDPADRE
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA_PADRE
                ON UNID_AREA_PADRE.UNID_ID = COOR_PADRE.UNID_IDAREA
            WHERE CONV.PEUN_ID = :idPeriodoUniversidad
                AND CONV.CONV_ESTADO = '1'
                AND CONV.CONV_ID = NVL(:idConvocatoria, CONV.CONV_ID)
            ORDER BY COOR.COOR_ID, CONV.CONV_ID
            """, nativeQuery = true)
    List<CoordinacionPersonaProjection> findChildCoordinationsByDean(
            @Param("idPeriodoUniversidad") Long idPeriodoUniversidad,
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idPersona") Long idPersona);

    @Query(value = """
            SELECT
                cado.CADO_ID AS idCargaDocente,
                decd.DECD_ID AS idDetalleCargaDocente,
                decd.DECD_HORAS AS horas,
                tiac.TIAC_ID AS idTipoActividadResuelto,
                tiac.TIAC_IDPADRE AS idTipoActividadPadre,
                tiac.TIAC_NOMBRE AS nombreTipoActividad,
                tiac.TIAC_DESCRIPCION AS descripcionTipoActividad,
                tiac.TIAC_ORDEN AS ordenTipoActividad,
                tiac.TIAC_COMPONENTE AS codigoTipoActividad,
                tiac.TIAC_COMPONENTE AS componenteTipoActividad,
                tiac_padre.TIAC_NOMBRE AS nombreTipoActividadPadre,
                tiac_padre.TIAC_DESCRIPCION AS descripcionTipoActividadPadre,
                tiac_padre.TIAC_ORDEN AS ordenTipoActividadPadre,
                tiac_padre.TIAC_COMPONENTE AS codigoTipoActividadPadre,
                tiac_padre.TIAC_COMPONENTE AS componenteTipoActividadPadre,
                unid.UNID_ID AS idUnidadRegional,
                unid.UNID_NOMBRE AS nombreUnidadRegional,
                prog.PROG_ID AS idPrograma,
                prog.PROG_NOMBRE AS nombrePrograma,
                grup.GRUP_ID AS idGrupo,
                grup.GRUP_NOMBRE AS nombreGrupo,
                grup.GRUP_CAPACIDAD AS capacidadGrupo,
                NVL(decd.MATE_CODIGOMATERIA, grup.MATE_CODIGOMATERIA) AS codigoMateria,
                mate.MATE_NOMBRE AS nombreMateria,
                ceco.CECO_ID AS idCentroCosto,
                ceco.CECO_DESCRIPCION AS descripcionCentroCosto,
                pepr.PEPR_ID AS idPersonaProyecto,
                pepr.PROY_ID AS idProyecto,
                proy.PROY_IDPROYECTO AS idProyectoPadre,
                proy.PROY_NOMBRE AS nombreProyecto,
                proy.PROY_DESCRIPCION AS descripcionProyecto
            FROM RVDIES.CARGADOCENTE cado
            INNER JOIN RVDIES.DETALLECARGADOCENTE decd
                ON decd.CADO_ID = cado.CADO_ID
            LEFT JOIN RVDIES.TIPOACTIVIDADES tiac
                ON tiac.TIAC_ID = decd.TIAC_ID
            LEFT JOIN RVDIES.TIPOACTIVIDADES tiac_padre
                ON tiac_padre.TIAC_ID = tiac.TIAC_IDPADRE
            LEFT JOIN ACADEMICO.GRUPO grup
                ON grup.GRUP_ID = decd.GRUP_ID
            LEFT JOIN ACADEMICO.MATERIA mate
                ON mate.MATE_CODIGOMATERIA = NVL(decd.MATE_CODIGOMATERIA, grup.MATE_CODIGOMATERIA)
            LEFT JOIN ACADEMICO.UNIDAD unid
                ON unid.UNID_ID = grup.UNID_IDREGIONAL
            LEFT JOIN ACADEMICO.PROGRAMA prog
                ON prog.PROG_ID = decd.PROG_ID
            LEFT JOIN CONTABLEV3.CENTROCOSTO ceco
                ON ceco.CECO_ID = decd.CECO_ID
            LEFT JOIN RVDIES.PERSONAPROYECTO pepr
                ON pepr.PEPR_ID = decd.PEPR_ID
            LEFT JOIN RVDIES.PROYECTOS proy
                ON proy.PROY_ID = pepr.PROY_ID
            WHERE cado.CADO_ID = :idCargaDocente
            ORDER BY decd.DECD_ID
            """, nativeQuery = true)
    List<DetalleCargaDocenteListadoProjection> findResumenDetallesByIdCargaDocente(
            @Param("idCargaDocente") Long idCargaDocente);
}
