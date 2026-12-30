/**
 * Aplicación: rvd
 * Archivo: CargaDocenteRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 10/06/2026
 * Modificaciones:
 * 10/06/2026 - Sebastian Jaimes - Creación inicial
 * 21/08/2026 - Andrés Hernández - Comprobación de actividades en la carga docente
 * 31/08/2026 - Sebastian Jaimes - Horas en consulta de reporte de preasignación
 * 04/09/2026 - Once meses en consulta de reporte de preasignación
 * 07/09/2026 - Sebastian Jaimes - Listado docentes por periodo, convocatoria y coordinación
 * 07/09/2026 - Sebastian Jaimes - Filtro CADO_ESTADO = 1 en verificación
 * 07/09/2026 - Sebastian Jaimes - Pendientes de verificación para header
 * 10/09/2026 - Sebastian Jaimes - Docentes aprobados (CADO_ESTADO = 4) para contratación
 * 17/09/2026 - Sebastian Jaimes - Listado de docentes por carga para totales
 * 18/09/2026 - Sebastian Jaimes - Forma de pago en reporte de preasignación
 * 30/09/2026 - Andrés Hernández - Ajuste para no traer docentes agregados como novedad
 * 06/10/2026 - Andrés Hernández - Uso de docentes efectivos para generar el CDP
 * 07/10/2026 - Andrés Hernández - Adición de docentes efectivos como método general
 * 07/10/2026 - Andrés Hernández - Eliminación de métodos para consultar docentes aprobados
 * 07/10/2026 - Sebastian Jaimes - Información del docente para contratación
 * 08/10/2026 - Andrés Hernández - Uso de docentes aprobados para generar el CDP
 * 09/11/2026 - Listado de docentes de RVDIES.CARGADOCENTE por TIVC_ID.
 * 26/11/2026 - Totales de docentes y dinero por coordinación y convocatoria.
 * 30/11/2026 - El estado del listado sale del último RVDIES.ESTADOCARGA.
 * 30/11/2026 - Bloqueo de la carga al cambiar de estado.
 * 30/11/2026 - ESTA_ID de RVDIES.CARGADOCENTE en el listado de docentes.
 * 02/12/2026 - Listado de docentes de RVDIES.CARGADOCENTE por CONV_ID.
 * 07/12/2026 - Docentes de once meses de una coordinación en una convocatoria.
 * 07/12/2026 - El total de la coordinación excluye once meses heredados en el segundo periodo.
 * 20/12/2026 - Listado de docentes de la convocatoria filtrado por coordinación.
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Modifying;

import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaActivaConvocatoriaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteCargaCoordinacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteEfectivoCoordinacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.InformacionDocenteContratacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocentePreasignacionReporteProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocenteVerificacionPendienteProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PublicHiringRecordProjection;

public interface CargaDocenteRepository extends JpaRepository<CargaDocenteEntity, Long> {

    boolean existsByIdTipoVinculacionConvocatoria(Long idTipoVinculacionConvocatoria);

    boolean existsByIdPersonaGeneralAndIdTipoVinculacionConvocatoriaAndIdCoordinacion(
            Long idPersonaGeneral,
            Long idTipoVinculacionConvocatoria,
            Long idCoordinacion);

    @Query("""
            SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
            FROM CargaDocenteEntity c, TipoVinculacionConvocatoriaEntity t
            WHERE c.idTipoVinculacionConvocatoria = t.id
              AND c.idCoordinacion = :idCoordinacion
              AND t.idConvocatoria = :idConvocatoria
            """)
    boolean existsByIdCoordinacionAndIdConvocatoria(
            @Param("idCoordinacion") Long idCoordinacion,
            @Param("idConvocatoria") Long idConvocatoria);

    @Query("""
            SELECT c
            FROM CargaDocenteEntity c, TipoVinculacionConvocatoriaEntity t
            WHERE c.idTipoVinculacionConvocatoria = t.id
              AND c.idCoordinacion = :idCoordinacion
              AND t.idConvocatoria = :idConvocatoria
              AND c.onceMeses = :onceMeses
            """)
    List<CargaDocenteEntity> findByIdCoordinacionAndIdConvocatoriaAndOnceMeses(
            @Param("idCoordinacion") Long idCoordinacion,
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("onceMeses") String onceMeses);

    @Query(value = """
                SELECT
                    CADO.CADO_ID AS idCargaDocente,
                    CADO.TIVC_ID AS idTipoVinculacionConvocatoria,
                    CADO.COOR_ID AS idCoordinacion,
                    CLDO.CLDO_DESCRIPCION AS clasificacionDocente,
                    DEDO.DEDO_DESCRIPCION AS dedicacionDocente,
                    UNID_COOR.UNID_NOMBRE AS nombreCoordinacion
                FROM RVDIES.CARGADOCENTE CADO
                INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                    ON TIVC.TIVC_ID = CADO.TIVC_ID
                LEFT JOIN RVDIES.TIPOVINCULACION TIVI
                    ON TIVI.TIVI_ID = TIVC.TIVI_ID
                LEFT JOIN ACADEMICO.CLASIFICACIONDOCENTE CLDO
                    ON CLDO.CLDO_ID = TIVI.CLDO_ID
                LEFT JOIN ACADEMICO.DEDICACIONDOCENTE DEDO
                    ON DEDO.DEDO_ID = TIVI.DEDO_ID
                LEFT JOIN RVDIES.COORDINACIONES COOR
                    ON COOR.COOR_ID = CADO.COOR_ID
                LEFT JOIN ACADEMICO.UNIDAD UNID_COOR
                    ON UNID_COOR.UNID_ID = COOR.UNID_IDAREA
                WHERE CADO.PEGE_ID = :idPersonaGeneral
                  AND TIVC.CONV_ID = :idConvocatoria
                  AND NVL(CADO.CADO_VIGENTE, '1') = '1'
                ORDER BY CADO.CADO_ID ASC
            """, nativeQuery = true)
    List<CargaActivaConvocatoriaProjection> findActiveLoadsByPersonAndConvocatoria(
            @Param("idPersonaGeneral") Long idPersonaGeneral,
            @Param("idConvocatoria") Long idConvocatoria);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT c
            FROM CargaDocenteEntity c
            WHERE c.id = :id
            """)
    Optional<CargaDocenteEntity> findByIdForUpdate(@Param("id") Long id);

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
                    UNID_COOR.UNID_NOMBRE AS nombreCoordinacion,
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
                    END AS tieneActividades,
                    (
                        SELECT LISTAGG(DISTINCT TO_CHAR(DECD.COOR_ID), ',') WITHIN GROUP (ORDER BY TO_CHAR(DECD.COOR_ID))
                        FROM RVDIES.DETALLECARGADOCENTE DECD
                        WHERE DECD.CADO_ID = CADO.CADO_ID
                    ) AS idsCoordinacionesDetalle
                FROM RVDIES.CARGADOCENTE CADO
                LEFT JOIN GENERAL.PERSONAGENERAL PEGE
                    ON PEGE.PEGE_ID = CADO.PEGE_ID
                LEFT JOIN GENERAL.PERSONANATURALGENERAL PENG
                    ON PENG.PEGE_ID = PEGE.PEGE_ID
                LEFT JOIN RVDIES.ESTADOS ESTA
                    ON ESTA.ESTA_ID = CADO.ESTA_ID
                LEFT JOIN RVDIES.COORDINACIONES COOR
                    ON COOR.COOR_ID = CADO.COOR_ID
                LEFT JOIN ACADEMICO.UNIDAD UNID_COOR
                    ON UNID_COOR.UNID_ID = COOR.UNID_IDAREA
                LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                    ON CACA.CACA_ID = CADO.CACA_ID
                LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
                    ON CAES.CAES_ID = CADO.CAES_ID
                WHERE CADO.TIVC_ID = :idTipoVinculacionConvocatoria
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
    List<DocenteCargaProjection> findProfessorsByTipoVinculacionConvocatoria(
            @Param("idTipoVinculacionConvocatoria") Long idTipoVinculacionConvocatoria);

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
                    UNID_COOR.UNID_NOMBRE AS nombreCoordinacion,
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
                    END AS tieneActividades,
                    (
                        SELECT LISTAGG(DISTINCT TO_CHAR(DECD.COOR_ID), ',') WITHIN GROUP (ORDER BY TO_CHAR(DECD.COOR_ID))
                        FROM RVDIES.DETALLECARGADOCENTE DECD
                        WHERE DECD.CADO_ID = CADO.CADO_ID
                    ) AS idsCoordinacionesDetalle
                FROM RVDIES.CARGADOCENTE CADO
                INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                    ON TIVC.TIVC_ID = CADO.TIVC_ID
                LEFT JOIN GENERAL.PERSONAGENERAL PEGE
                    ON PEGE.PEGE_ID = CADO.PEGE_ID
                LEFT JOIN GENERAL.PERSONANATURALGENERAL PENG
                    ON PENG.PEGE_ID = PEGE.PEGE_ID
                LEFT JOIN RVDIES.ESTADOS ESTA
                    ON ESTA.ESTA_ID = CADO.ESTA_ID
                LEFT JOIN RVDIES.COORDINACIONES COOR
                    ON COOR.COOR_ID = CADO.COOR_ID
                LEFT JOIN ACADEMICO.UNIDAD UNID_COOR
                    ON UNID_COOR.UNID_ID = COOR.UNID_IDAREA
                LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                    ON CACA.CACA_ID = CADO.CACA_ID
                LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
                    ON CAES.CAES_ID = CADO.CAES_ID
                WHERE TIVC.CONV_ID = :idConvocatoria
                  AND (
                        CADO.COOR_ID = :idCoordinacion
                        OR EXISTS (
                            SELECT 1
                            FROM RVDIES.DETALLECARGADOCENTE DECD_COOR
                            WHERE DECD_COOR.CADO_ID = CADO.CADO_ID
                              AND DECD_COOR.COOR_ID = :idCoordinacion
                        )
                      )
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
    List<DocenteCargaProjection> findProfessorsByConvocatoria(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("idCoordinacion") Long idCoordinacion);

    @Procedure(name = "CargaDocenteEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
            @Param("P_CADO_ID") Long id,
            @Param("P_CADO_REGISTRADOPOR") String registradoPor);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM CargaDocenteEntity cado WHERE cado.id = :idCargaDocente")
    int deleteByIdCargaDocente(@Param("idCargaDocente") Long idCargaDocente);

    @Query(value = """
            SELECT CADO.*
            FROM RVD.CARGADOCENTE CADO
            WHERE CADO.CARG_ID = :idCarga
                AND CADO.CADO_CREADOENNOVEDAD IS NULL
            """, nativeQuery = true)
    List<CargaDocenteEntity> findByIdCargaWithoutNoveltyProfessors(@Param("idCarga") Long idCarga);

    @Query(value = """
            SELECT
                COUNT(DISTINCT CADO.PEGE_ID)
                + SUM(
                    CASE
                        WHEN CADO.PEGE_ID IS NULL THEN 1
                        ELSE 0
                    END
                ),
                SUM(NVL(CADO.CADO_VALORPRESTACIONES, 0)),
                SUM(NVL(CADO.CADO_VALORCONTRATO, 0)),
                SUM(
                    NVL(CADO.CADO_VALORPRESTACIONES, 0)
                    + NVL(CADO.CADO_VALORCONTRATO, 0)
                )
            FROM RVD.CARGA CARG
            INNER JOIN RVD.CARGADOCENTE CADO
                ON CADO.CARG_ID = CARG.CARG_ID
            WHERE CARG.CARG_ID = :cargId
                AND CADO.CADO_CREADOENNOVEDAD IS NULL
            """, nativeQuery = true)
    List<Object[]> findTotalPreasignacionByCargaId(@Param("cargId") Long cargId);

    @Modifying
    @Query(value = """
            UPDATE RVD.CARGADOCENTE CADO
            SET CADO.CADO_HORASDEEXCEPCION = NULL,
                CADO.CADO_REGISTRADOPOR = :registradoPor,
                CADO.CADO_FECHACAMBIO = SYSDATE
            WHERE CADO.MOCO_ID = :idModalidadContratacion
            AND NVL(CADO.CADO_VIGENTE, '1') = '1'
            AND CADO.CADO_HORASDEEXCEPCION IS NOT NULL
            """, nativeQuery = true)
    int clearHorasDeExcepcionByModalidad(
            @Param("idModalidadContratacion") Long idModalidadContratacion,
            @Param("registradoPor") String registradoPor);

    @Modifying
    @Query(value = """
            UPDATE RVD.CARGADOCENTE CADO
            SET CADO.CADO_HORASDEEXCEPCION = :horasDeExcepcion,
                CADO.CADO_REGISTRADOPOR = :registradoPor,
                CADO.CADO_FECHACAMBIO = SYSDATE
            WHERE CADO.MOCO_ID = :idModalidadContratacion
            AND CADO.PEGE_ID = :idPersonaGeneral
            AND NVL(CADO.CADO_VIGENTE, '1') = '1'
            """, nativeQuery = true)
    int updateHorasDeExcepcionByModalidadAndPersona(
            @Param("idModalidadContratacion") Long idModalidadContratacion,
            @Param("idPersonaGeneral") Long idPersonaGeneral,
            @Param("horasDeExcepcion") String horasDeExcepcion,
            @Param("registradoPor") String registradoPor);
    
    @Query(value = """
            SELECT CADO.CADO_ID
            FROM RVD.CARGADOCENTE CADO
            WHERE CADO.CARG_ID = :idCarga
                AND CADO.CADO_ESTADO = '2'
            """, nativeQuery = true)
    List<Long> findIdsPreassignmentsByIdCarga(@Param("idCarga") Long idCarga);

    @Modifying
    @Query(value = """
            UPDATE RVD.CARGADOCENTE CADO
            SET CADO.CADO_ESTADO = '4',
                CADO.CADO_REGISTRADOPOR = :registradoPor,
                CADO.CADO_FECHACAMBIO = SYSDATE
            WHERE CADO.CADO_ID IN (:ids)
            """, nativeQuery = true)
    int approvePreassignmentByIds(
            @Param("ids") List<Long> ids,
            @Param("registradoPor") String registradoPor);

    @Modifying
    @Query(value = """
            UPDATE RVD.CARGADOCENTE
            SET CADO_ESTADO = '1',
                CADO_REGISTRADOPOR = :registradoPor,
                CADO_FECHACAMBIO = SYSDATE
            WHERE CADO_ID = :idCargaDocente
            AND CADO_ESTADO IN ('0', '3')
            """, nativeQuery = true)
    int sendProfessorToVerificationById(
            @Param("idCargaDocente") Long idCargaDocente,
            @Param("registradoPor") String registradoPor
    );        

    @Query(value = """
            SELECT
                CADO.CADO_ID AS idCargaDocente,
                TRIM(
                    TRIM(PENG.PENG_PRIMERNOMBRE || ' ' || PENG.PENG_SEGUNDONOMBRE)
                    || ' ' ||
                    TRIM(PENG.PENG_PRIMERAPELLIDO || ' ' || PENG.PENG_SEGUNDOAPELLIDO)
                ) AS nombreCompleto,
                CONV.PEUN_ID AS idPeriodoUniversidad,
                CONV.CONV_ID AS idConvocatoria,
                COOR.COOR_ID AS idCoordinacion,
                COOR.COOR_NOMBRE AS nombreCoordinacion
            FROM RVD.CARGADOCENTE CADO
            INNER JOIN RVD.CARGA CARG
                ON CARG.CARG_ID = CADO.CARG_ID
            INNER JOIN RVD.CONVOCATORIA CONV
                ON CONV.CONV_ID = CARG.CONV_ID
            INNER JOIN RVD.COORDINACIONES COOR
                ON COOR.COOR_ID = CARG.COOR_ID
            INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = CONV.PEUN_ID
            LEFT JOIN GENERAL.PERSONAGENERAL PEGE
                ON PEGE.PEGE_ID = CADO.PEGE_ID
            LEFT JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID
            WHERE CADO.CADO_ESTADO = '1'
                AND NVL(CADO.CADO_VIGENTE, '1') = '1'
                AND COOR.COOR_IDPADRE IS NOT NULL
                AND TRIM(COOR.COOR_ESACADEMICA) = '1'
                AND CONV.CONV_ESTADO = '1'
                AND PEUN.PEUN_ID IN (
                    SELECT P.PEUN_ID
                    FROM ACADEMICO.PERIODOUNIVERSIDAD P
                    WHERE TRIM(P.PEUN_ACTUAL) = '1'
                    UNION ALL
                    SELECT P.PEUN_ID
                    FROM ACADEMICO.PERIODOUNIVERSIDAD P
                    WHERE NOT EXISTS (
                        SELECT 1
                        FROM ACADEMICO.PERIODOUNIVERSIDAD X
                        WHERE TRIM(X.PEUN_ACTUAL) = '1'
                    )
                    AND TRUNC(SYSDATE) BETWEEN
                        TRUNC(P.PEUN_FECHAINICIO)
                        AND TRUNC(NVL(P.PEUN_FECHAFIN, SYSDATE))
                )
            ORDER BY
                UPPER(COOR.COOR_NOMBRE),
                UPPER(TRIM(
                    TRIM(PENG.PENG_PRIMERNOMBRE || ' ' || PENG.PENG_SEGUNDONOMBRE)
                    || ' ' ||
                    TRIM(PENG.PENG_PRIMERAPELLIDO || ' ' || PENG.PENG_SEGUNDOAPELLIDO)
                )) NULLS LAST
            """, nativeQuery = true)
    List<DocenteVerificacionPendienteProjection>
            findPendingProfessorsForVerification();

    @Query(value = """
            SELECT
                COUNT(*) AS totalDocentes,
                NVL(SUM(CADO.CADO_VALORPRESTACIONES), 0) AS totalPrestaciones,
                NVL(SUM(CADO.CADO_VALORCONTRATO), 0) AS totalContratos,
                NVL(SUM(CADO.CADO_TOTALCONTRATO), 0) AS totalPreasignacion
            FROM RVDIES.CARGADOCENTE CADO
            INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                ON TIVC.TIVC_ID = CADO.TIVC_ID
            LEFT JOIN RVDIES.CONVOCATORIA CONV
                ON CONV.CONV_ID = TIVC.CONV_ID
            LEFT JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = CONV.PEUN_ID
            WHERE CADO.COOR_ID = :idCoordinacion
                AND TIVC.CONV_ID = :idConvocatoria
                AND NVL(CADO.CADO_VIGENTE, '1') = '1'
                AND NVL(CADO.CADO_ESNOVEDAD, '0') <> '1'
                AND NOT (
                    NVL(CADO.CADO_ONCEMESES, '0') = '1'
                    AND TRIM(PEUN.PEUN_PERIODO) = '2'
                )
            """, nativeQuery = true)
    TotalCargaProjection findTotalsByCoordinacionAndConvocatoria(
            @Param("idCoordinacion") Long idCoordinacion,
            @Param("idConvocatoria") Long idConvocatoria);

    @Query(value = """
            SELECT
                CADO.CADO_ID AS idCargaDocente,
                CONV.CONV_ID AS idConvocatoria,
                TIVC.TIVC_ID AS idTipoVinculacionConvocatoria,
                TIVI.TIVI_ID AS idTipoVinculacion,
                COOR.COOR_ID AS idCoordinacion,
                UNID_REG.UNID_ID AS idUnidadRegional,
                CADO.ESTA_ID AS idEstado,

                CONV.CONV_NOMBRE AS convocatoria,
                UNID_REG.UNID_NOMBRE AS unidadRegional,
                UNID_COOR.UNID_NOMBRE AS coordinacion,

                CLDO.CLDO_DESCRIPCION || ' - ' ||
                DEDO.DEDO_DESCRIPCION AS tipoVinculacion,

                CADO.CADO_FECHAINICIO AS fechaInicio,
                CADO.CADO_FECHAFIN AS fechaFin,

                CASE
                    WHEN CADO.CACA_ID IS NOT NULL
                        OR CADO.CAES_ID IS NOT NULL
                    THEN 'Categorizado'
                    ELSE 'No categorizado'
                END AS estadoCategorizacion,

                ESTA.ESTA_NOMBRE AS nombreEstado,
                ESTA.ESTA_ORDEN AS ordenEstado,
                TRIM(ESCA.ESCA_COMENTARIO) AS ultimoComentario

            FROM RVDIES.CARGADOCENTE CADO

            INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                ON TIVC.TIVC_ID = CADO.TIVC_ID

            INNER JOIN RVDIES.CONVOCATORIA CONV
                ON CONV.CONV_ID = TIVC.CONV_ID

            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.TIVI_ID = TIVC.TIVI_ID

            INNER JOIN ACADEMICO.CLASIFICACIONDOCENTE CLDO
                ON CLDO.CLDO_ID = TIVI.CLDO_ID

            INNER JOIN ACADEMICO.DEDICACIONDOCENTE DEDO
                ON DEDO.DEDO_ID = TIVI.DEDO_ID

            LEFT JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = CADO.COOR_ID

            LEFT JOIN ACADEMICO.UNIDAD UNID_REG
                ON UNID_REG.UNID_ID = COOR.UNID_IDREGIONAL

            LEFT JOIN ACADEMICO.UNIDAD UNID_COOR
                ON UNID_COOR.UNID_ID = COOR.UNID_IDAREA

            INNER JOIN RVDIES.ESTADOS ESTA
                ON ESTA.ESTA_ID = CADO.ESTA_ID

            LEFT JOIN RVDIES.ESTADOCARGA ESCA
                ON ESCA.CADO_ID = CADO.CADO_ID
               AND ESCA.ESCA_ID = (
                    SELECT MAX(ULTIMO.ESCA_ID)
                    FROM RVDIES.ESTADOCARGA ULTIMO
                    WHERE ULTIMO.CADO_ID = CADO.CADO_ID
               )

            WHERE CADO.PEGE_ID = :idPersonaGeneral

                AND NVL(CADO.CADO_VIGENTE, '1') = '1'

                AND CADO.ESTA_ID IN (:idsEstadosVisibles)

            ORDER BY
                CADO.CADO_FECHAINICIO DESC NULLS LAST,
                CONV.CONV_NOMBRE,
                UNID_COOR.UNID_NOMBRE,
                CADO.CADO_ID

            """, nativeQuery = true)
    List<PublicHiringRecordProjection> findPublicHiringRecordsByProfessor(
            @Param("idPersonaGeneral") Long idPersonaGeneral,
            @Param("idsEstadosVisibles") List<Long> idsEstadosVisibles
    );     


    @Query(value = """
            SELECT DISTINCT CADO.COOR_ID
            FROM RVDIES.CARGADOCENTE CADO

            INNER JOIN RVDIES.TIPOVINCULACIONCONVOCATORIA TIVC
                ON TIVC.TIVC_ID = CADO.TIVC_ID

            WHERE TIVC.CONV_ID = :idConvocatoria
                AND CADO.COOR_ID IS NOT NULL
                AND NVL(CADO.CADO_VIGENTE, '1') = '1'

                AND EXISTS (
                    SELECT 1
                    FROM RVDIES.PERFILESTADO PEES

                    INNER JOIN RVDIES.PERFILES PERF
                        ON PERF.PERF_ID = PEES.PERF_ID

                    WHERE PEES.ESTA_ID = CADO.ESTA_ID
                        AND UPPER(TRIM(PERF.PERF_CODIGO)) = UPPER(TRIM(:codigoPerfil))
                        AND NVL(PEES.PEES_ESTADO, '1') = '1'
                )
            """, nativeQuery = true)
    List<Long> findCoordinationIdsByCallAndProfile(
            @Param("idConvocatoria") Long idConvocatoria,
            @Param("codigoPerfil") String codigoPerfil);

}
