package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;

public interface PerfilEstadoRepository
        extends JpaRepository<PerfilEstadoEntity, Long> {

    List<PerfilEstadoEntity> findAllByIdPerfil(Long idPerfil);

    List<PerfilEstadoEntity> findAllByIdEstado(Long idEstado);

    boolean existsByIdPerfil(Long idPerfil);

    boolean existsByIdEstado(Long idEstado);

    @Procedure(name = "PerfilEstadoEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
            @Param("P_PEES_ID") Long id,
            @Param("P_PEES_REGISTRADOPOR") String registradoPor
    );

}