/**
 * Aplicación: rvd
 * Archivo: NormaGeneralRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/12/2026
 * Modificaciones:
 * 24/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.NormaGeneralEntity;

public interface NormaGeneralRepository extends JpaRepository<NormaGeneralEntity, Long> {
    
    @Query(value = """
        SELECT NORG.*
        FROM GENERAL.NORMAGENERAL NORG
        WHERE NORG.ENEG_ID = :idEntidadEmisoraGeneral
            AND NORG.TING_ID = :idTipoNormaGeneral
            AND NORG.NORG_NUMERO = :numero
            AND NORG.NORG_FECHAEXPEDICION = :fechaExpedicion
            AND NORG.NORG_FECHAINICIOVIGENCIA = :fechaInicioVigencia
            AND NORG.NORG_FECHAFINVIGENCIA = :fechaFinVigencia
            AND NORG.NORG_VIGENTE IN ('1', 'S', 'A')
        FETCH FIRST 1 ROWS ONLY
    """, nativeQuery = true)
    Optional<NormaGeneralEntity> findNormForResolutionByUniqueGroup(
        @Param("idEntidadEmisoraGeneral") Long idEntidadEmisoraGeneral,
        @Param("idTipoNormaGeneral") Long idTipoNormaGeneral,
        @Param("numero") String numero,
        @Param("fechaExpedicion") Date fechaExpedicion,
        @Param("fechaInicioVigencia") Date fechaInicioVigencia,
        @Param("fechaFinVigencia") Date fechaFinVigencia
    );
}
