/**
 * Aplicación: rvd
 * Archivo: DocumentoContratoCargaDocenteRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/12/2026
 * Modificaciones:
 * 24/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoContratoCargaDocenteEntity;

public interface DocumentoContratoCargaDocenteRepository extends JpaRepository<DocumentoContratoCargaDocenteEntity, Long> {
    
    Optional<DocumentoContratoCargaDocenteEntity> findByIdCargaDocente(Long idCargaDocente);

    List<DocumentoContratoCargaDocenteEntity> findAllByIdCargaDocenteIn(List<Long> idsCargaDocente);

    boolean existsByIdCargaDocenteIn(List<Long> idsCargaDocente);

    long countByIdDocumentoVinculacion(Long idDocumentoVinculacion);
}
