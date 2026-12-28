package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;

public interface TalentoHumanoService {

    List<PeriodoUniversidadDTO> findUniversityPeriods();

    List<ConvocatoriaDTO> findActiveCalls(
            Long idPeriodoUniversidad);

    TipoVinculacionConDocentesListadoDTO
            findLinkageTypesWithProfessorsByCall(
                    Long idConvocatoria);
    PublicSupportDocumentsDTO getSupportDocuments(
        Long idCargaDocente);  
        
    CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
        Long idCargaDocente,
        String fileId);    

}