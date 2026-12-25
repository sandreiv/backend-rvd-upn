package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;

public interface ResolucionService {
    List<CoordinacionDTO> findParentCoordinations(Long idConvocatoria, Long idPeriodoUniversidad);

    ResolucionTipoVinculacionListadoDTO findLinkageTypesWithProfessorsByCallAndCoordination(Long idConvocatoria, List<Long> idsCoordinacion);

    ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente);

    void removeResolutionNumber(Long idCargaDocente);

    List<EstadoDTO> listNextLoadStates(Long idEstado);
}
