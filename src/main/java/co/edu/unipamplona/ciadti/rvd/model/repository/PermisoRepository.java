/**
 * Aplicación: rvd
 * Archivo: PermisoRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Creación inicial
 */

package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.Collection;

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

    List<PermisoEntity> findAllByIdEstadoSiguienteIn(Collection<Long> idsEstadoSiguiente);

    boolean existsByIdPerfilAndIdEstadoSiguiente(Long idPerfil, Long idEstadoSiguiente);

}