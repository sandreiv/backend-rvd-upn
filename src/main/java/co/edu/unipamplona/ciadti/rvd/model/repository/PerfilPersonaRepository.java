package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilPersonaEntity;

public interface PerfilPersonaRepository
        extends JpaRepository<PerfilPersonaEntity, Long> {

    List<PerfilPersonaEntity> findAllByIdPerfil(
            Long idPerfil
    );

    boolean existsByIdPerfil(
            Long idPerfil
    );

    boolean existsByIdPersonaGeneral(
            Long idPersonaGeneral
    );

    @Query("""
            SELECT p
            FROM PerfilPersonaEntity pp
            JOIN pp.perfil p
            WHERE pp.idPersonaGeneral = :idPersonaGeneral
              AND pp.estado = :estado
            ORDER BY p.nombre ASC
            """)
    List<PerfilEntity> findPerfilesByPersonaAndEstado(
            @Param("idPersonaGeneral") Long idPersonaGeneral,
            @Param("estado") String estado
    );

    @Procedure(name = "PerfilPersonaEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
                @Param("P_PEPE_ID") Long id,
                @Param("P_PEPE_REGISTRADOPOR") String registradoPor
    );

}