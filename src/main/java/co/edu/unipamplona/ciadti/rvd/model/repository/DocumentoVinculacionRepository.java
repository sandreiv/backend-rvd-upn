/**
 * Aplicación: rvd
 * Archivo: DocumentoVinculacionRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/12/2026
 * Modificaciones:
 * 24/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoVinculacionEntity;


public interface DocumentoVinculacionRepository extends JpaRepository<DocumentoVinculacionEntity, Long> {
    
    Optional<DocumentoVinculacionEntity> findByIdNormaGeneral(Long idNormaGeneral);

    boolean existsByIdNormaGeneral(Long idNormaGeneral);
}
