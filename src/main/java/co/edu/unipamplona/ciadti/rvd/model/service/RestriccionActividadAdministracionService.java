/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadAdministracionService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Juan Diego Florez Vera - Creación inicial para administración de tablas básicas
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.OpcionAgrupadaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionListadoDTO;

public interface RestriccionActividadAdministracionService {

    List<RestriccionActividadAdministracionListadoDTO> listRestricciones();

    PageResponseDTO<RestriccionActividadAdministracionListadoDTO> listRestriccionesPaginated(Pageable pageable, String searchTerm);

    List<OpcionAgrupadaDTO> listTiposVinculacion();

    List<OpcionAgrupadaDTO> listTiposActividadPrimerNivel();

    void saveRestriccion(
            RestriccionActividadAdministracionFormularioDTO dto);

    void updateRestriccion(
            Long id,
            RestriccionActividadAdministracionFormularioDTO dto);

    void deleteRestriccion(Long id);

    void deleteBulkRestricciones(List<Long> ids);
}
