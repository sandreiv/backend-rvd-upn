/**
 * Aplicación: rvd
 * Archivo: TipoNormaGeneralRepository.java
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

import co.edu.unipamplona.ciadti.rvd.model.entity.TipoNormaGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;

public interface TipoNormaGeneralRepository extends JpaRepository<TipoNormaGeneralEntity, Long> {

    @Query(value = """
            SELECT
                TING.TING_ID AS id,
                TING.TING_DESCRIPCION AS label
            FROM GENERAL.TIPONORMAGENERAL TING
            ORDER BY TING_DESCRIPCION
            """, nativeQuery = true)
    List<CatalogoAdministracionProjection> findAdministrationOptions();
}
