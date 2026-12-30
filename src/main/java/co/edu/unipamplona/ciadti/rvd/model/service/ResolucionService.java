/**
 * Aplicación: rvd
 * Archivo: ResolucionService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 23/12/2026
 * Modificaciones:
 * 23/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.AsignarResolucionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaMasivoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FileDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GenerarNormaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionCatalogosDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;

public interface ResolucionService {
    ResolucionCatalogosDTO getCatalogs();

    List<CoordinacionDTO> findParentCoordinations(Long idConvocatoria, Long idPeriodoUniversidad);

    ResolucionTipoVinculacionListadoDTO findLinkageTypesWithProfessorsByCallAndCoordination(Long idConvocatoria, List<Long> idsCoordinacion);

    ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente);

    void assignResolutionsNumbers(AsignarResolucionFormularioDTO dto);

    void removeResolutionNumber(Long idCargaDocente);

    FileDTO generateNormDocument(GenerarNormaFormularioDTO dto, CambioEstadoCargaMasivoFormularioDTO cambioEstadoDto);

    void removeNormDocument(Long idCargaDocente, CambioEstadoCargaFormularioDTO cambioEstadoDto);

    List<EstadoDTO> listNextLoadStates(Long idEstado);
}
