package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.ProgramaEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ProgramaCentroCostoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ProgramaListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;

public interface ProgramaRepository extends JpaRepository<ProgramaEntity, Long> {

    @Query(value = """
            SELECT DISTINCT
                prog.PROG_ID AS id,
                prog.PROG_CODIGOPROGRAMA AS codigo,
                prog.PROG_NOMBRE AS nombre,
                ceco.CECO_ID AS idCentroCosto,
                ceco.CECO_DESCRIPCION AS descripcionCentroCosto
            FROM RVD.ASOCIACIONCOORDINACION asco
            INNER JOIN ACADEMICO.PROGRAMA prog
                ON prog.PROG_ID = asco.PROG_ID
            INNER JOIN ACADEMICO.UNIDADPROGRAMA unpr
                ON prog.PROG_ID = unpr.PROG_ID
            INNER JOIN ACADEMICO.MODALIDAD moda
                ON prog.MODA_ID = moda.MODA_ID
            INNER JOIN ACADEMICO.NIVELEDUCATIVO nied
                ON moda.NIED_ID = nied.NIED_ID
            LEFT JOIN CONTABLEV3.CENTROCOSTO ceco
                ON ceco.CECO_ID = asco.CECO_ID
            WHERE asco.COOR_ID = :idCoordinacion
                AND asco.MATE_CODIGOMATERIA IS NULL
                AND asco.PROG_ID IS NOT NULL
                AND unpr.UNID_ID = :idUnidadRegional
                AND nied.NIED_ID = :idNivelEducativo
            ORDER BY prog.PROG_NOMBRE
            """, nativeQuery = true)
    List<ProgramaListadoProjection> findByCoordinacionUnidadRegionalAndNivelEducativo(
            @Param("idCoordinacion") Long idCoordinacion,
            @Param("idUnidadRegional") Long idUnidadRegional,
            @Param("idNivelEducativo") Long idNivelEducativo);

    @Query(value = """
            SELECT DISTINCT
                prog.PROG_ID AS id,
                prog.PROG_CODIGOPROGRAMA AS codigo,
                prog.PROG_NOMBRE AS nombre,
                CAST(NULL AS NUMBER) AS idCentroCosto,
                CAST(NULL AS VARCHAR2(255)) AS descripcionCentroCosto
            FROM ACADEMICO.UNIDADPROGRAMA unpr
            INNER JOIN ACADEMICO.PROGRAMA prog
                ON prog.PROG_ID = unpr.PROG_ID
            INNER JOIN ACADEMICO.MODALIDAD moda
                ON prog.MODA_ID = moda.MODA_ID
            INNER JOIN ACADEMICO.NIVELEDUCATIVO nied
                ON moda.NIED_ID = nied.NIED_ID
            WHERE unpr.UNID_ID = :idUnidadRegional
                AND nied.NIED_ID = :idNivelEducativo
            ORDER BY prog.PROG_NOMBRE
            """, nativeQuery = true)
    List<ProgramaListadoProjection> findByUnidadRegionalAndNivelEducativo(
            @Param("idUnidadRegional") Long idUnidadRegional,
            @Param("idNivelEducativo") Long idNivelEducativo);

    @Query(value = """
            SELECT DISTINCT
                PROG.PROG_ID AS id,
                PROG.PROG_CODIGOPROGRAMA AS codigo,
                PROG.PROG_NOMBRE AS nombre,
                CECO.CECO_ID AS idCentroCosto,
                CECO.CECO_DESCRIPCION AS descripcionCentroCosto
            FROM RVDIES.PROGRAMACOORDINACION PRCO
            INNER JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = PRCO.COOR_ID
            INNER JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = PRCO.PROG_ID
            INNER JOIN ACADEMICO.UNIDADPROGRAMA UNPR
                ON UNPR.PROG_ID = PROG.PROG_ID
                AND UNPR.UNID_ID = :idUnidadRegional
            LEFT JOIN CONTABLEV3.CENTROCOSTO CECO
                ON CECO.CECO_ID = PRCO.CECO_ID
            WHERE PRCO.COOR_ID = :idCoordinacion
                AND COOR.UNID_IDREGIONAL = :idUnidadRegional
                AND PRCO.PROG_ID IS NOT NULL
                AND NVL(PRCO.PRCO_ESTADO, '1') = '1'
                AND (
                    NOT EXISTS (
                        SELECT 1
                        FROM RVDIES.RESTRICCIONPROGRAMAS REPR
                        WHERE REPR.PRCO_ID = PRCO.PRCO_ID
                            AND REPR.REPR_ESTADO = '1'
                    )
                    OR EXISTS (
                        SELECT 1
                        FROM RVDIES.RESTRICCIONPROGRAMAS REPR
                        INNER JOIN RVDIES.PERSONACOORDINACION PECO
                            ON PECO.PECO_ID = REPR.PECO_ID
                        WHERE REPR.PRCO_ID = PRCO.PRCO_ID
                            AND REPR.REPR_ESTADO = '1'
                            AND PECO.PEGE_ID = :idPersona
                            AND PECO.COOR_ID = PRCO.COOR_ID
                            AND NVL(PECO.PECO_ESTADO, '1') = '1'
                    )
                )
            ORDER BY PROG.PROG_NOMBRE
            """, nativeQuery = true)
    List<ProgramaListadoProjection> findByCoordinacionAndUnidadRegional(
            @Param("idCoordinacion") Long idCoordinacion,
            @Param("idUnidadRegional") Long idUnidadRegional,
            @Param("idPersona") Long idPersona);



    @Query(value = """
            SELECT
                PROG.PROG_ID AS id,
                PROG.PROG_NOMBRE AS label,
                PROG.PROG_CODIGOPROGRAMA AS codigo
            FROM ACADEMICO.PROGRAMA PROG
            WHERE PROG.PROG_NOMBRE IS NOT NULL
            ORDER BY PROG.PROG_NOMBRE
            """, nativeQuery = true)
    List<CatalogoAdministracionProjection> findAdministrationOptions();

    @Query(value = """
            SELECT DISTINCT
                PROG.PROG_ID AS idPrograma,
                PROG.PROG_NOMBRE AS nombrePrograma,
                CECO.CECO_ID AS idCentroCosto,
                CECO.CECO_DESCRIPCION AS descripcionCentroCosto
            FROM RVDIES.PROGRAMACOORDINACION PRCO
            INNER JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = PRCO.PROG_ID
            LEFT JOIN CONTABLEV3.CENTROCOSTO CECO
                ON CECO.CECO_ID = PRCO.CECO_ID
            WHERE PRCO.COOR_ID = :idCoordinacion
                AND PRCO.PROG_ID IS NOT NULL
                AND NVL(PRCO.PRCO_ESTADO, '1') = '1'
            ORDER BY PROG.PROG_NOMBRE, CECO.CECO_DESCRIPCION
            """, nativeQuery = true)
    List<ProgramaCentroCostoProjection> findCentrosCostoByIdCoordinacion(@Param("idCoordinacion") Long idCoordinacion);

    @Query(value = """
            SELECT DISTINCT
                PROG.PROG_ID AS idPrograma,
                PROG.PROG_NOMBRE AS nombrePrograma,
                CECO.CECO_ID AS idCentroCosto,
                CECO.CECO_DESCRIPCION AS descripcionCentroCosto,
                NVL(UNID_AREA.UNID_NOMBRE, 'Programas de la coordinación') AS nombreGrupo
            FROM RVDIES.PROGRAMACOORDINACION PRCO
            INNER JOIN RVDIES.COORDINACIONES COOR ON COOR.COOR_ID = PRCO.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            INNER JOIN ACADEMICO.PROGRAMA PROG ON PROG.PROG_ID = PRCO.PROG_ID
            LEFT JOIN CONTABLEV3.CENTROCOSTO CECO ON CECO.CECO_ID = PRCO.CECO_ID
            WHERE :idCoordinacion IS NOT NULL
                AND PRCO.COOR_ID IN (
                    SELECT C.COOR_ID
                    FROM RVDIES.COORDINACIONES C
                    START WITH C.COOR_ID = :idCoordinacion
                    CONNECT BY PRIOR C.COOR_ID = C.COOR_IDPADRE
                )
                AND PRCO.PROG_ID IS NOT NULL
                AND (PRCO.PRCO_ESTADO = '1' OR PRCO.PRCO_ESTADO IS NULL)

            UNION

            SELECT DISTINCT
                PROG.PROG_ID AS idPrograma,
                PROG.PROG_NOMBRE AS nombrePrograma,
                CECO.CECO_ID AS idCentroCosto,
                CECO.CECO_DESCRIPCION AS descripcionCentroCosto,
                'Estudiantes del proyecto' AS nombreGrupo
            FROM RVDIES.ESTUDIANTES ESTU
            INNER JOIN ACADEMICO.ESTUDIANTEPENSUM ESTP ON (ESTP.ESTP_ID = ESTU.ESTP_ID OR (ESTU.ESTP_ID IS NULL AND ESTP.PEGE_ID = ESTU.PEGE_ID))
            INNER JOIN ACADEMICO.UNIDADPROGRAMA UNPR ON UNPR.UNPR_ID = ESTP.UNPR_ID
            INNER JOIN ACADEMICO.PROGRAMA PROG ON PROG.PROG_ID = UNPR.PROG_ID
            LEFT JOIN RVDIES.PROGRAMACOORDINACION PRCO ON PRCO.PROG_ID = PROG.PROG_ID AND (PRCO.PRCO_ESTADO = '1' OR PRCO.PRCO_ESTADO IS NULL)
            LEFT JOIN CONTABLEV3.CENTROCOSTO CECO ON CECO.CECO_ID = PRCO.CECO_ID
            WHERE :idProyecto IS NOT NULL AND ESTU.PROY_ID = :idProyecto
            ORDER BY nombreGrupo, nombrePrograma, descripcionCentroCosto
            """, nativeQuery = true)
    List<ProgramaCentroCostoProjection> findCentrosCostoByCoordinacionAndProyecto(@Param("idCoordinacion") Long idCoordinacion, @Param("idProyecto") Long idProyecto);
}
