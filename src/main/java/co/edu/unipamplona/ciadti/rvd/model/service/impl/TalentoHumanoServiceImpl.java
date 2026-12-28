package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.List;


import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.ConvocatoriaPrecargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.PeriodoUniversidadService;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.TalentoHumanoService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TalentoHumanoServiceImpl
        implements TalentoHumanoService {

    private static final String PERFIL_TH = "TH";

    private final VerificacionCargaHelper verificacionCargaHelper;

    private final DocumentosContratacionHelper documentosContratacionHelper;

    private final PeriodoUniversidadService periodoUniversidadService;

    private final ConvocatoriaPrecargaService convocatoriaPrecargaService;


     @Override
     @Transactional(readOnly = true)
        public List<PeriodoUniversidadDTO> findUniversityPeriods() {

        verificacionCargaHelper.requireActiveProfile(PERFIL_TH);

        return periodoUniversidadService.findUniversityPeriodList();
     }

     @Override
     @Transactional(readOnly = true)
        public List<ConvocatoriaDTO> findActiveCalls(
                Long idPeriodoUniversidad) {

        verificacionCargaHelper.requireActiveProfile(PERFIL_TH);

        return convocatoriaPrecargaService
                .findActivePreloadCalls(idPeriodoUniversidad);
    }
    
    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO
            findLinkageTypesWithProfessorsByCall(
                    Long idConvocatoria) {

        verificacionCargaHelper.requireActiveProfile(
                PERFIL_TH);

        return verificacionCargaHelper
                .findLinkageTypesWithProfessorsByCall(
                        idConvocatoria,
                        PERFIL_TH);

    }

    @Override
    @Transactional(readOnly = true)
        public PublicSupportDocumentsDTO getSupportDocuments(
                Long idCargaDocente) {

        verificacionCargaHelper.requireVisibleLoad(
                idCargaDocente,
                PERFIL_TH);

        return documentosContratacionHelper
                .listarDocumentosParaRevision(
                        idCargaDocente);

   }

   @Override
   @Transactional(readOnly = true)
        public CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
                Long idCargaDocente,
                String fileId) {

        verificacionCargaHelper.requireVisibleLoad(
                idCargaDocente,
                PERFIL_TH);

        return documentosContratacionHelper
                .getSupportDocumentFile(
                        idCargaDocente,
                        fileId);

   }
}