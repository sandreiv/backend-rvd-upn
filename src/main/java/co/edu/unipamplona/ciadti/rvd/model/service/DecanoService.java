package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;

public interface DecanoService {
    List<CoordinacionDTO> findChildCoordinationsByDean(Long idConvocatoria, Long idPeriodoUniversidad);

    TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria);

    TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria,
            Long idCoordinacion);

    TotalCargaDTO getCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria);

    List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria, String nombrePerfil);

    ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente);

    List<EstadoDTO> listNextLoadStates(Long idEstado);

    void changeProfessorLoadState(CambioEstadoCargaFormularioDTO dto);
}
