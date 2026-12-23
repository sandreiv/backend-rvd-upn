/**
 * Aplicación: rvd
 * Archivo: CoordinacionAdministracionService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 25/11/2026
 * Modificaciones:
 * 25/11/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.CatalogoAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionAdministracionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionAdministracionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;

public interface CoordinacionAdministracionService {

    List<CatalogoAdministracionDTO> searchUnits(String term);

    List<CoordinacionAdministracionListadoDTO> listParentCoordinations();

    PageResponseDTO<CoordinacionAdministracionListadoDTO> listParentCoordinationsPaginated(Pageable pageable, String searchTerm);

    List<CoordinacionAdministracionListadoDTO> listChildCoordinations(Long idPadre);

    PageResponseDTO<CoordinacionAdministracionListadoDTO> listChildCoordinationsPaginated(Long idPadre, Pageable pageable, String searchTerm);

    void saveParentCoordination(CoordinacionAdministracionFormularioDTO dto);

    void saveChildCoordination(Long idPadre, CoordinacionAdministracionFormularioDTO dto);

    void updateCoordination(Long id, CoordinacionAdministracionFormularioDTO dto);

    void deleteCoordination(Long id);

    void deleteBulkCoordinations(List<Long> ids);
}
