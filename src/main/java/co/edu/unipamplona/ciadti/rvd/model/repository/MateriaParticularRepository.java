package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import co.edu.unipamplona.ciadti.rvd.model.entity.MateriaParticularEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;

public interface MateriaParticularRepository
        extends JpaRepository<MateriaParticularEntity, Long> {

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
            Long codigoMateria,
            Long idPrograma,
            TipoMateriaEnum tipoMateria
    );

    boolean existsByCodigoMateriaAndIdProgramaAndTipoMateriaAndIdNot(
            Long codigoMateria,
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