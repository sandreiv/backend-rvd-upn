package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RevisionDocumentosThFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;

public interface TalentoHumanoService {

    List<PeriodoUniversidadDTO> findUniversityPeriods();

    List<ConvocatoriaDTO> findActiveCalls(
            Long idPeriodoUniversidad);

    List<CoordinacionDTO> findCoordinations(
            Long idConvocatoria,
            Long idPeriodoUniversidad);

    TipoVinculacionConDocentesListadoDTO
            findLinkageTypesWithProfessorsByCall(
                    Long idConvocatoria,
                    Long idCoordinacion);

    PublicSupportDocumentsDTO getSupportDocuments(
            Long idCargaDocente);

    CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
            Long idCargaDocente,
            String fileId);

    List<EstadoDTO> listNextLoadStates(
            Long idEstado);

    void reviewSupportDocuments(
            Long idCargaDocente,
            RevisionDocumentosThFormularioDTO dto);
}