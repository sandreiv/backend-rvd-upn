package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import co.edu.unipamplona.ciadti.rvd.model.entity.MateriaParticularEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.MateriaParticularListadoProjection;

public interface MateriaParticularRepository
        extends JpaRepository<MateriaParticularEntity, Long> {

    @Query(value = """
            SELECT
                MAPA.MAPA_ID AS id,
                MAPA.MATE_CODIGOMATERIA AS codigoMateria,
                MATE.MATE_NOMBRE AS nombreMateria,
                MAPA.PROG_ID AS idPrograma,
                PROG.PROG_NOMBRE AS nombrePrograma,
                MAPA.MAPA_TIPOMATERIA AS tipoMateria,
                MAPA.MAPA_DOCENTESXGRUPO AS docentesXgrupo
            FROM RVDIES.MATERIAPARTICULAR MAPA
            LEFT JOIN ACADEMICO.MATERIA MATE
                ON MATE.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = MAPA.PROG_ID
            ORDER BY MAPA.MAPA_ID ASC
            """, nativeQuery = true)
    List<MateriaParticularListadoProjection> findAllListado();

    @Query(value = """
            SELECT
                MAPA.MAPA_ID AS id,
                MAPA.MATE_CODIGOMATERIA AS codigoMateria,
                MATE.MATE_NOMBRE AS nombreMateria,
                MAPA.PROG_ID AS idPrograma,
                PROG.PROG_NOMBRE AS nombrePrograma,
                MAPA.MAPA_TIPOMATERIA AS tipoMateria,
                MAPA.MAPA_DOCENTESXGRUPO AS docentesXgrupo
            FROM RVDIES.MATERIAPARTICULAR MAPA
            LEFT JOIN ACADEMICO.MATERIA MATE
                ON MATE.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = MAPA.PROG_ID
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.MATERIAPARTICULAR MAPA
        """, nativeQuery = true)
    Page<MateriaParticularListadoProjection> findAllListadoPaginated(Pageable pageable);

    @Query(value = """
            SELECT
                MAPA.MAPA_ID AS id,
                MAPA.MATE_CODIGOMATERIA AS codigoMateria,
                MATE.MATE_NOMBRE AS nombreMateria,
                MAPA.PROG_ID AS idPrograma,
                PROG.PROG_NOMBRE AS nombrePrograma,
                MAPA.MAPA_TIPOMATERIA AS tipoMateria,
                MAPA.MAPA_DOCENTESXGRUPO AS docentesXgrupo
            FROM RVDIES.MATERIAPARTICULAR MAPA
            LEFT JOIN ACADEMICO.MATERIA MATE
                ON MATE.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = MAPA.PROG_ID
            WHERE (
                UPPER(MATE.MATE_NOMBRE) LIKE UPPER('%' || :texto || '%')
                OR UPPER(PROG.PROG_NOMBRE) LIKE UPPER('%' || :texto || '%')
                OR UPPER(MAPA.MAPA_TIPOMATERIA) LIKE UPPER('%' || :texto || '%')
            )
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.MATERIAPARTICULAR MAPA
            LEFT JOIN ACADEMICO.MATERIA MATE
                ON MATE.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG
                ON PROG.PROG_ID = MAPA.PROG_ID
            WHERE (
                UPPER(MATE.MATE_NOMBRE) LIKE UPPER('%' || :texto || '%')
                OR UPPER(PROG.PROG_NOMBRE) LIKE UPPER('%' || :texto || '%')
                OR UPPER(MAPA.MAPA_TIPOMATERIA) LIKE UPPER('%' || :texto || '%')
            )
        """, nativeQuery = true)
    Page<MateriaParticularListadoProjection> findAllListadoPaginatedWithText(@Param("texto") String texto, Pageable pageable);

    List<MateriaParticularEntity> findAllByOrderByIdAsc();

    List<MateriaParticularEntity> findAllByIdPrograma(
            Long idPrograma
    );

    List<MateriaParticularEntity> findAllByTipoMateria(
            TipoMateriaEnum tipoMateria
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT mp
            FROM MateriaParticularEntity mp
            WHERE mp.id = :id
            """)
    Optional<MateriaParticularEntity> findByIdForUpdate(
                @Param("id") Long id
        );

        boolean existsByCodigoMateriaAndIdProgramaAndTipoMateria(
            String codigoMateria,
            Long idPrograma,
            TipoMateriaEnum tipoMateria
    );

    boolean existsByCodigoMateriaAndIdProgramaAndTipoMateriaAndIdNot(
            String codigoMateria,
            Long idPrograma,
            TipoMateriaEnum tipoMateria,
            Long id
    );

    @Query("""
            SELECT COUNT(p)
            FROM ProyectosEntity p
            WHERE p.idMateriaParticular = :id
            """)
    long countAssociatedProjects(
            @Param("id") Long id
    );

    @Procedure(name = "MateriaParticularEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
        @Param("P_MAPA_ID") Long id,
        @Param("P_MAPA_REGISTRADOPOR") String registradoPor
    );
    

}