/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaCatalogoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaListadoDTO;

public interface PuntosCategoriaService {

    PuntosCategoriaCatalogoDTO getCatalogs();
    
    List<PuntosCategoriaListadoDTO> listCategoryPoints();

    PageResponseDTO<PuntosCategoriaListadoDTO> listCategoryPointsPaginated(Pageable pageable, String searchTerm);

    void saveCategoryPoints(PuntosCategoriaFormularioDTO dto);

    void updateCategoryPoints(Long id, PuntosCategoriaFormularioDTO dto);

    void deleteCategoryPoints(Long id);

    void deleteBulkCategoryPoints(List<Long> ids);
}
