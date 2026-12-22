package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.GrupoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.GrupoCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.GrupoListadoProjection;

public interface GrupoRepository extends JpaRepository<GrupoEntity, Long> {

    @Query(value = """
            SELECT
                grup.GRUP_ID AS id,
                grup.GRUP_NOMBRE AS nombre,
                grup.GRUP_CAPACIDAD AS capacidad
            FROM ACADEMICO.GRUPO grup
            WHERE grup.MATE_CODIGOMATERIA = :codigoMateria
                AND grup.PEUN_ID = :idPeriodoUniversidad
            ORDER BY grup.GRUP_NOMBRE
            """, nativeQuery = true)
    List<GrupoListadoProjection> findByCodigoMateriaAndIdPeriodoUniversidad(
            @Param("codigoMateria") String codigoMateria,
            @Param("idPeriodoUniversidad") Long idPeriodoUniversidad);

    @Query(value = """
            SELECT DISTINCT grup.MATE_CODIGOMATERIA
            FROM ACADEMICO.GRUPO grup
            WHERE grup.MATE_CODIGOMATERIA IN (:codigosMateria)
            """, nativeQuery = true)
    List<String> findCodigosMateriaConGrupo(
            @Param("codigosMateria") List<String> codigosMateria);

    @Query(value = """
            SELECT
                GRUP.GRUP_ID AS id,
                GRUP.GRUP_NOMBRE AS nombre,
                GRUP.GRUP_CAPACIDAD AS capacidad,
                PEUN.PEUN_ID AS idPeriodoUniversidad,
                PEUN.PEUN_ANO AS anio,
                PEUN.PEUN_PERIODO AS periodo,
                PEUN.PEUN_CODIGOPERIODO AS codigoPeriodo,
                TPPA.TPPA_ID AS idTipoPeriodo,
                TPPA.TPPA_DESCRIPCION AS tipoPeriodo,
                UNID.UNID_ID AS idUnidadRegional,
                UNID.UNID_NOMBRE AS nombreUnidadRegional
            FROM ACADEMICO.GRUPO GRUP
            INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = GRUP.PEUN_ID
            LEFT JOIN ACADEMICO.TIPOPERIODOACADEMICO TPPA
                ON TPPA.TPPA_ID = PEUN.TPPA_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID
                ON UNID.UNID_ID = GRUP.UNID_IDREGIONAL
            WHERE GRUP.MATE_CODIGOMATERIA = :codigoMateria
                AND GRUP.PEUN_ID IN (
                    SELECT CONV.PEUN_ID
                    FROM RVDIES.CONVOCATORIA CONV
                    WHERE CONV.CONV_ID = :idConvocatoria
                    UNION
                    SELECT PEEX.PEUN_ID
                    FROM RVDIES.PERIODOEXTENSION PEEX
                    WHERE PEEX.CONV_ID = :idConvocatoria
                )
                AND GRUP.GRUP_IDPADRE IS NULL
            ORDER BY PEUN.PEUN_ANO, PEUN.PEUN_PERIODO, GRUP.GRUP_NOMBRE
            """, nativeQuery = true)
    List<GrupoCargaProjection> findByMateriaAndConvocatoria(
            @Param("codigoMateria") String codigoMateria,
            @Param("idConvocatoria") Long idConvocatoria);

    @Query(value = """
            SELECT
                GRUP.GRUP_ID AS id,
                GRUP.GRUP_NOMBRE AS nombre,
                GRUP.GRUP_CAPACIDAD AS capacidad,
                PEUN.PEUN_ID AS idPeriodoUniversidad,
                PEUN.PEUN_ANO AS anio,
                PEUN.PEUN_PERIODO AS periodo,
                PEUN.PEUN_CODIGOPERIODO AS codigoPeriodo,
                TPPA.TPPA_ID AS idTipoPeriodo,
                TPPA.TPPA_DESCRIPCION AS tipoPeriodo,
                UNID.UNID_ID AS idUnidadRegional,
                UNID.UNID_NOMBRE AS nombreUnidadRegional
            FROM ACADEMICO.GRUPO GRUP
            INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = GRUP.PEUN_ID
            LEFT JOIN ACADEMICO.TIPOPERIODOACADEMICO TPPA
                ON TPPA.TPPA_ID = PEUN.TPPA_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID
                ON UNID.UNID_ID = GRUP.UNID_IDREGIONAL
            WHERE GRUP.MATE_CODIGOMATERIA = :codigoMateria
                AND GRUP.GRUP_ACTIVO = :estadoActivo
                AND GRUP.GRUP_IDPADRE IS NULL
                AND GRUP.PEUN_ID IN (
                    SELECT CONV.PEUN_ID
                    FROM RVDIES.GRUPOCONVOCATORIA GRCO
                    INNER JOIN RVDIES.CONVOCATORIA CONV
                        ON CONV.CONV_ID = GRCO.CONV_ID
                    WHERE GRCO.PRGR_ID = :idProyectoGrupo
                        AND GRCO.GRCO_ESTADO = :estadoActivo
                    UNION
                    SELECT PEEX.PEUN_ID
                    FROM RVDIES.GRUPOCONVOCATORIA GRCO
                    INNER JOIN RVDIES.PERIODOEXTENSION PEEX
                        ON PEEX.CONV_ID = GRCO.CONV_ID
                    WHERE GRCO.PRGR_ID = :idProyectoGrupo
                        AND GRCO.GRCO_ESTADO = :estadoActivo
                )
            ORDER BY UNID.UNID_NOMBRE NULLS LAST, PEUN.PEUN_ANO DESC, PEUN.PEUN_PERIODO DESC, GRUP.GRUP_NOMBRE
            """, nativeQuery = true)
    List<GrupoCargaProjection> findByMateriaAndProyectoGrupo(
            @Param("codigoMateria") String codigoMateria,
            @Param("idProyectoGrupo") Long idProyectoGrupo,
            @Param("estadoActivo") String estadoActivo);

    @Query(value = """
            SELECT
                GRUP.GRUP_ID AS id,
                GRUP.GRUP_NOMBRE AS nombre,
                GRUP.GRUP_CAPACIDAD AS capacidad,
                PEUN.PEUN_ID AS idPeriodoUniversidad,
                PEUN.PEUN_ANO AS anio,
                PEUN.PEUN_PERIODO AS periodo,
                PEUN.PEUN_CODIGOPERIODO AS codigoPeriodo,
                TPPA.TPPA_ID AS idTipoPeriodo,
                TPPA.TPPA_DESCRIPCION AS tipoPeriodo,
                UNID.UNID_ID AS idUnidadRegional,
                UNID.UNID_NOMBRE AS nombreUnidadRegional
            FROM ACADEMICO.GRUPO GRUP
            INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = GRUP.PEUN_ID
            LEFT JOIN ACADEMICO.TIPOPERIODOACADEMICO TPPA
                ON TPPA.TPPA_ID = PEUN.TPPA_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID
                ON UNID.UNID_ID = GRUP.UNID_IDREGIONAL
            WHERE GRUP.MATE_CODIGOMATERIA = :codigoMateria
                AND GRUP.GRUP_ACTIVO = :estadoActivo
                AND GRUP.GRUP_IDPADRE IS NULL
                AND GRUP.PEUN_ID IN (
                    SELECT CONV.PEUN_ID
                    FROM RVDIES.CONVOCATORIA CONV
                    WHERE CONV.CONV_ESTADO = :estadoActivo
                    UNION
                    SELECT PEEX.PEUN_ID
                    FROM RVDIES.PERIODOEXTENSION PEEX
                    INNER JOIN RVDIES.CONVOCATORIA CONV
                        ON CONV.CONV_ID = PEEX.CONV_ID
                    WHERE CONV.CONV_ESTADO = :estadoActivo
                )
            ORDER BY UNID.UNID_NOMBRE NULLS LAST, PEUN.PEUN_ANO DESC, PEUN.PEUN_PERIODO DESC, GRUP.GRUP_NOMBRE
            """, nativeQuery = true)
    List<GrupoCargaProjection> findByMateriaAndActiveCalls(
            @Param("codigoMateria") String codigoMateria,
            @Param("estadoActivo") String estadoActivo);

    @Query(value = """
            SELECT
                GRUP.GRUP_ID AS id,
                GRUP.GRUP_NOMBRE AS nombre,
                GRUP.GRUP_CAPACIDAD AS capacidad,
                PEUN.PEUN_ID AS idPeriodoUniversidad,
                PEUN.PEUN_ANO AS anio,
                PEUN.PEUN_PERIODO AS periodo,
                PEUN.PEUN_CODIGOPERIODO AS codigoPeriodo,
                TPPA.TPPA_ID AS idTipoPeriodo,
                TPPA.TPPA_DESCRIPCION AS tipoPeriodo,
                UNID.UNID_ID AS idUnidadRegional,
                UNID.UNID_NOMBRE AS nombreUnidadRegional
            FROM ACADEMICO.GRUPO GRUP
            INNER JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = GRUP.PEUN_ID
            LEFT JOIN ACADEMICO.TIPOPERIODOACADEMICO TPPA
                ON TPPA.TPPA_ID = PEUN.TPPA_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID
                ON UNID.UNID_ID = GRUP.UNID_IDREGIONAL
            WHERE GRUP.MATE_CODIGOMATERIA = :codigoMateria
                AND GRUP.GRUP_ACTIVO = :estadoActivo
                AND GRUP.GRUP_IDPADRE IS NULL
            ORDER BY UNID.UNID_NOMBRE NULLS LAST, PEUN.PEUN_ANO DESC, PEUN.PEUN_PERIODO DESC, GRUP.GRUP_NOMBRE
            """, nativeQuery = true)
    List<GrupoCargaProjection> findActiveByMateria(
            @Param("codigoMateria") String codigoMateria,
            @Param("estadoActivo") String estadoActivo);

    @Query(value = """
            SELECT
                GRUP.GRUP_ID AS id,
                GRUP.GRUP_NOMBRE AS nombre,
                GRUP.GRUP_CAPACIDAD AS capacidad,
                PEUN.PEUN_ID AS idPeriodoUniversidad,
                PEUN.PEUN_ANO AS anio,
                PEUN.PEUN_PERIODO AS periodo,
                PEUN.PEUN_CODIGOPERIODO AS codigoPeriodo,
                TPPA.TPPA_ID AS idTipoPeriodo,
                TPPA.TPPA_DESCRIPCION AS tipoPeriodo,
                UNID.UNID_ID AS idUnidadRegional,
                UNID.UNID_NOMBRE AS nombreUnidadRegional
            FROM ACADEMICO.GRUPO GRUP
            LEFT JOIN ACADEMICO.PERIODOUNIVERSIDAD PEUN
                ON PEUN.PEUN_ID = GRUP.PEUN_ID
            LEFT JOIN ACADEMICO.TIPOPERIODOACADEMICO TPPA
                ON TPPA.TPPA_ID = PEUN.TPPA_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID
                ON UNID.UNID_ID = GRUP.UNID_IDREGIONAL
            WHERE GRUP.GRUP_ID IN (:ids)
            """, nativeQuery = true)
    List<GrupoCargaProjection> findByIdsWithPeriodo(
            @Param("ids") List<Long> ids);

    @Query(value = """
            SELECT COUNT(1)
            FROM ACADEMICO.GRUPO GRUP
            WHERE GRUP.GRUP_ID = :idGrupo
                AND GRUP.MATE_CODIGOMATERIA = :codigoMateria
            """, nativeQuery = true)
    long countByIdAndCodigoMateria(
            @Param("idGrupo") Long idGrupo,
            @Param("codigoMateria") String codigoMateria);
}
