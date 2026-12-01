package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import co.edu.unipamplona.ciadti.rvd.model.entity.PermisoEntity;

public interface PermisoRepository
        extends JpaRepository<PermisoEntity, Long> {

    List<PermisoEntity> findAllByIdPerfil(
            Long idPerfil
    );

    boolean existsByIdPerfil(
            Long idPerfil
    );

    boolean existsByIdEstadoSiguiente(
            Long idEstadoSiguiente
    );

}