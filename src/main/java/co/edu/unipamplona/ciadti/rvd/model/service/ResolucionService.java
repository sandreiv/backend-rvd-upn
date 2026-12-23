package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;

public interface ResolucionService {
    List<CoordinacionDTO> findParentCoordinations(Long idConvocatoria, Long idPeriodoUniversidad);

    ResolucionTipoVinculacionListadoDTO findLinkageTypesWithProfessorsByCallAndCoordination(Long idConvocatoria, Long idCoordinacion);
}
