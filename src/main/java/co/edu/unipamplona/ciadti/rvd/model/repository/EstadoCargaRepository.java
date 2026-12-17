/**
 * Aplicación: rvd
 * Archivo: EstadoCargaRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/11/2026
 * Modificaciones:
 * 30/11/2026 - Último historial de la carga.
 * 01/12/2026 - Historial completo por carga docente.
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoCargaEntity;

public interface EstadoCargaRepository extends JpaRepository<EstadoCargaEntity, Long> {

    Optional<EstadoCargaEntity> findFirstByIdCargaDocenteOrderByIdDesc(Long idCargaDocente);

    List<EstadoCargaEntity> findAllByIdCargaDocenteOrderByIdAsc(Long idCargaDocente);

    @Modifying(clearAutomatically = true)
    @Query("DELETE FROM EstadoCargaEntity esca WHERE esca.idCargaDocente = :idCargaDocente")
    int deleteByIdCargaDocente(@Param("idCargaDocente") Long idCargaDocente);
}
