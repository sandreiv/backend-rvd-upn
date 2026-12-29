package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.Locale;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;


import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.TalentoHumanoService;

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
        public ResponseEntity<List<PeriodoUniversidadDTO>>
                listUniversityPeriod() {

        return ResponseEntity.ok(
                talentoHumanoService.findUniversityPeriods());
     }

    @Operation(
        summary = "Lista las convocatorias activas para TH",
        description = "Consulta las convocatorias activas del periodo indicado."
        )
    @GetMapping("/list-active-calls")
        public ResponseEntity<List<ConvocatoriaDTO>>
                listActiveCalls(
                        @RequestParam Long idPeriodoUniversidad) {

        return ResponseEntity.ok(
                talentoHumanoService.findActiveCalls(
                        idPeriodoUniversidad));
     }

    @Operation(
        summary = "Lista los tipos de vinculación con docentes para TH"
        )
    @GetMapping("/list-linkage-types-with-professors")
        public ResponseEntity<TipoVinculacionConDocentesListadoDTO>
                listLinkageTypesWithProfessors(
                        @RequestParam Long idConvocatoria,
                        @RequestParam(required = false)
                        Long idCoordinacion) {

        return ResponseEntity.ok(
                talentoHumanoService
                        .findLinkageTypesWithProfessorsByCall(
                                idConvocatoria,
                                idCoordinacion));
    }


    @Operation(
        summary = "Consulta los documentos de soporte para TH",
        description = """
                Obtiene los documentos asociados a una
                contratación visible para Talento Humano.
                """
        )
    @GetMapping("/hiring-records/{idCargaDocente}/support-documents")
        public ResponseEntity<PublicSupportDocumentsDTO>
                getSupportDocuments(

                        @PathVariable Long idCargaDocente) {

        return ResponseEntity.ok(
                talentoHumanoService
                        .getSupportDocuments(
                                idCargaDocente));

    }


    @Operation(
        summary = "Consulta un archivo de soporte desde TH"
        )
        @GetMapping(
        "/hiring-records/{idCargaDocente}/support-documents/{fileId}/file"
        )
        public ResponseEntity<Resource> getSupportDocumentFile(

                @PathVariable Long idCargaDocente,

                @PathVariable String fileId) {

        CargaDocumentoArchivoDescargaDTO documento =
                talentoHumanoService.getSupportDocumentFile(
                        idCargaDocente,
                        fileId);

        MediaType contentType = switch (
                documento.extension().toLowerCase(Locale.ROOT)) {

                case "pdf" -> MediaType.APPLICATION_PDF;

                case "png" -> MediaType.IMAGE_PNG;

                case "jpg", "jpeg" -> MediaType.IMAGE_JPEG;

                default -> MediaType.APPLICATION_OCTET_STREAM;

        };

        String nombreSeguro = documento.nombre()
                .replaceAll("\\p{Cntrl}", "");

        ContentDisposition disposition =
                ContentDisposition.inline()
                        .filename(
                                nombreSeguro,
                                StandardCharsets.UTF_8)
                        .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        disposition.toString())
                .header(
                        "X-Content-Type-Options",
                        "nosniff")
                .contentType(contentType)
                .body(documento.resource());

        }


        @Operation(
        summary = "Lista las coordinaciones para TH",
        description = "Consulta las coordinaciones por periodo y convocatoria."
        )
        @GetMapping("/list")
        public ResponseEntity<List<CoordinacionDTO>>
                listCoordinations(
                        @RequestParam Long idPeriodoUniversidad,
                        @RequestParam Long idConvocatoria) {

        return ResponseEntity.ok(
                talentoHumanoService.findCoordinations(
                        idConvocatoria,
                        idPeriodoUniversidad));
        }


}