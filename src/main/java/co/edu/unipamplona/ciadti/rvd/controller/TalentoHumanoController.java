package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RevisionDocumentosThFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.TalentoHumanoService;
import co.edu.unipamplona.ciadti.rvd.util.SoporteDocumentalMediaUtils;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/th")
public class TalentoHumanoController {

    private final TalentoHumanoService talentoHumanoService;

    @Operation(
            summary = "Lista los periodos universitarios para TH",
            description = "Consulta los periodos universitarios disponibles."
    )
    @GetMapping("/list-university-period")
    public ResponseEntity<List<PeriodoUniversidadDTO>> listUniversityPeriod() {
        return ResponseEntity.ok(talentoHumanoService.findUniversityPeriods());
    }

    @Operation(
            summary = "Lista las convocatorias activas para TH",
            description = "Consulta las convocatorias activas del periodo indicado."
    )
    @GetMapping("/list-active-calls")
    public ResponseEntity<List<ConvocatoriaDTO>> listActiveCalls(
            @RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(
                talentoHumanoService.findActiveCalls(idPeriodoUniversidad));
    }

    @Operation(
            summary = "Lista las coordinaciones para TH",
            description = "Consulta las coordinaciones por periodo y convocatoria."
    )
    @GetMapping("/list")
    public ResponseEntity<List<CoordinacionDTO>> listCoordinations(
            @RequestParam Long idPeriodoUniversidad,
            @RequestParam Long idConvocatoria) {
        return ResponseEntity.ok(
                talentoHumanoService.findCoordinations(
                        idConvocatoria,
                        idPeriodoUniversidad));
    }

    @Operation(summary = "Lista los tipos de vinculación con docentes para TH")
    @GetMapping("/list-linkage-types-with-professors")
    public ResponseEntity<TipoVinculacionConDocentesListadoDTO> listLinkageTypesWithProfessors(
            @RequestParam Long idConvocatoria,
            @RequestParam(required = false) Long idCoordinacion) {
        return ResponseEntity.ok(
                talentoHumanoService.findLinkageTypesWithProfessorsByCall(
                        idConvocatoria,
                        idCoordinacion));
    }

    @Operation(
            summary = "Consulta los documentos de soporte para TH",
            description = "Obtiene los documentos asociados a una contratación visible para Talento Humano."
    )
    @GetMapping("/hiring-records/{idCargaDocente}/support-documents")
    public ResponseEntity<PublicSupportDocumentsDTO> getSupportDocuments(
            @PathVariable Long idCargaDocente) {
        return ResponseEntity.ok(
                talentoHumanoService.getSupportDocuments(idCargaDocente));
    }

    @Operation(summary = "Consulta un archivo de soporte desde TH")
    @GetMapping("/hiring-records/{idCargaDocente}/support-documents/{fileId}/file")
    public ResponseEntity<Resource> getSupportDocumentFile(
            @PathVariable Long idCargaDocente,
            @PathVariable String fileId) {
        CargaDocumentoArchivoDescargaDTO documento =
                talentoHumanoService.getSupportDocumentFile(idCargaDocente, fileId);
        return SoporteDocumentalMediaUtils.buildInlineResponse(documento);
    }

    @Operation(
            summary = "Lista los estados siguientes permitidos para TH",
            description = "Consulta los estados destino permitidos desde el estado actual para el perfil TH."
    )
    @GetMapping("/next-states")
    public ResponseEntity<List<EstadoDTO>> listNextLoadStates(
            @RequestParam Long idEstado) {
        return ResponseEntity.ok(
                talentoHumanoService.listNextLoadStates(idEstado));
    }

    @Operation(
            summary = "Registra la revisión documental de TH y cambia el estado de la carga",
            description = "Actualiza el estado de los documentos en revisión y ejecuta la transición de estado de la carga docente de forma atómica."
    )
    @PostMapping("/hiring-records/{idCargaDocente}/review-support-documents")
    public ResponseEntity<Void> reviewSupportDocuments(
            @PathVariable Long idCargaDocente,
            @RequestBody RevisionDocumentosThFormularioDTO dto) {
        talentoHumanoService.reviewSupportDocuments(idCargaDocente, dto);
        return ResponseEntity.ok().build();
    }
}
