/**
 * Aplicación: rvd
 * Archivo: PersonaNormaDocumentoGeneralRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/12/2026
 * Modificaciones:
 * 24/12/2026 - Andrés Hernández - Creación inicial
 */

package co.edu.unipamplona.ciadti.rvd.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaNormaDocumentoGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaNormaDocumentoGeneralEntityId;

public interface PersonaNormaDocumentoGeneralRepository extends JpaRepository<PersonaNormaDocumentoGeneralEntity, PersonaNormaDocumentoGeneralEntityId> {
    
}