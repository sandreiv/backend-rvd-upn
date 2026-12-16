package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import co.edu.unipamplona.ciadti.rvd.model.entity.RestriccionProgramasEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.RestriccionProgramaListadoProjection;

public interface RestriccionProgramasRepository extends JpaRepository<RestriccionProgramasEntity, Long> {

    boolean existsByIdProgramaCoordinacionAndIdPersonaCoordinacion(
            Long idProgramaCoordinacion,
            Long idPersonaCoordinacion);

    boolean existsByIdProgramaCoordinacionAndIdPersonaCoordinacionAndIdNot(
            Long idProgramaCoordinacion,
            Long idPersonaCoordinacion,
            Long id);

    void deleteByIdProgramaCoordinacion(Long idProgramaCoordinacion);

    void deleteByIdPersonaCoordinacion(Long idPersonaCoordinacion);

    @Query(value = """
            SELECT
                REPR.REPR_ID AS id,
                PRCO.COOR_ID AS idCoordinacion,
                UNID_AREA.UNID_NOMBRE AS coordinacion,
                REPR.PRCO_ID AS idProgramaCoordinacion,
                PROG.PROG_ID AS idPrograma,
                PROG.PROG_CODIGOPROGRAMA AS codigoPrograma,
                PROG.PROG_NOMBRE AS programa,
                REPR.PECO_ID AS idPersonaCoordinacion,
                PECO.PEGE_ID AS idPersonaGeneral,
                COALESCE(
                    NULLIF(TRIM(
                        NVL(PENG.PENG_PRIMERAPELLIDO, '') || ' ' ||
                        NVL(PENG.PENG_SEGUNDOAPELLIDO, '') || ' ' ||
                        NVL(PENG.PENG_PRIMERNOMBRE, '') || ' ' ||
                        NVL(PENG.PENG_SEGUNDONOMBRE, '')
                    ), ''),
                    'Persona ' || PECO.PEGE_ID
                ) AS persona,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS documentoIdentidad,
                TO_CHAR(REPR.REPR_ESTADO) AS estado
            FROM RVDIES.RESTRICCIONPROGRAMAS REPR
            INNER JOIN RVDIES.PROGRAMACOORDINACION PRCO
                ON PRCO.PRCO_ID = REPR.PRCO_ID
            INNER JOIN RVDIES.PERSONACOORDINACION PECO
                ON PECO.PECO_ID = REPR.PECO_ID
            LEFT JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = PRCO.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            LEFT JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = PRCO.PROG_ID
            LEFT JOIN GENERAL.PERSONAGENERAL PEGE
                ON PEGE.PEGE_ID = PECO.PEGE_ID
            LEFT JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PECO.PEGE_ID
            ORDER BY UNID_AREA.UNID_NOMBRE, PROG.PROG_NOMBRE, persona
            """, nativeQuery = true)
    List<RestriccionProgramaListadoProjection> findAdministrationList();
}
