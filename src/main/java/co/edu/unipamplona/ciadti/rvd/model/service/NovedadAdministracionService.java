/**
 * Aplicación: rvd
 * Archivo: NovedadAdministracionService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/11/2026
 * Modificaciones:
 * 24/11/2026 - Creación inicial para administración de tablas básicas (NOVEDADES)
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.NovedadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NovedadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;

public interface NovedadAdministracionService {

    List<NovedadListadoDTO> listNovedades();

    PageResponseDTO<NovedadListadoDTO> listNovedadesPaginated(Pageable pageable, String searchTerm);

    void saveNovedad(NovedadFormularioDTO dto);

    void updateNovedad(Long id, NovedadFormularioDTO dto);

    void deleteNovedad(Long id);

    void deleteBulkNovedades(List<Long> ids);
}
