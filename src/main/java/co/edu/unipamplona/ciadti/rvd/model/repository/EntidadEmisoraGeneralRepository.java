/**
 * Aplicación: rvd
 * Archivo: EntidadEmisoraGeneralRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/12/2026
 * Modificaciones:
 * 24/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import co.edu.unipamplona.ciadti.rvd.model.entity.EntidadEmisoraGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;

public interface EntidadEmisoraGeneralRepository extends JpaRepository<EntidadEmisoraGeneralEntity, Long> {
    
    @Query(value = """
            SELECT
                ENEG.ENEG_ID AS id,
                ENEG.ENEG_DESCRIPCION AS label
            FROM GENERAL.ENTIDADEMISORAGENERAL ENEG
            ORDER BY ENEG_DESCRIPCION
            """, nativeQuery = true)
    List<CatalogoAdministracionProjection> findAdministrationOptions();
}
