package co.edu.unipamplona.ciadti.rvd.controller.publicView;

import java.util.List;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;

import co.edu.unipamplona.ciadti.rvd.config.security.docente.DocenteSecurity;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicHiringRecordDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicBasicInformationDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicActivitiesDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentCategoryDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.CargaService;


import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/work-plan")
public class PublicWorkPlanController {

    private final CargaService cargaService;

    @Operation(
            summary = "Lista las contrataciones del docente autenticado",
            description = """
                    Consulta las contrataciones correspondientes
                    al docente autenticado mediante la sesión pública,
                    teniendo en cuenta los estados y permisos
                    configurados para el perfil DOCENTE.
                    """
    )
    @GetMapping("/hiring-records")
    public ResponseEntity<List<PublicHiringRecordDTO>> listHiringRecords() {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        List<PublicHiringRecordDTO> records =
                cargaService.findPublicHiringRecords(
                        idPersonaGeneral
                );

        return ResponseEntity.ok(records);
    }

    @Operation(
            summary = "Consulta la información básica del docente",
            description = """
                    Obtiene la información personal del docente
                    autenticado, verificando que la contratación
                    seleccionada esté disponible para su consulta.
                    """
    )
    @GetMapping("/hiring-records/{idCargaDocente}/basic-information")
    public ResponseEntity<PublicBasicInformationDTO> getBasicInformation(
            @PathVariable Long idCargaDocente) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        PublicBasicInformationDTO information =
                cargaService.getBasicInformation(
                        idCargaDocente,
                        idPersonaGeneral);

        return ResponseEntity.ok(information);
    }

    @Operation(
            summary = "Consulta las actividades del docente",
            description = """
                    Obtiene las actividades correspondientes
                    a la contratación seleccionada por el
                    docente autenticado.
                    """
    )
    @GetMapping("/hiring-records/{idCargaDocente}/activities")
    public ResponseEntity<PublicActivitiesDTO> getActivities(
            @PathVariable Long idCargaDocente) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        PublicActivitiesDTO activities =
                cargaService.getActivities(
                        idCargaDocente,
                        idPersonaGeneral
                );

        return ResponseEntity.ok(activities);
    }

    @Operation(
            summary = "Lista los tipos de documentos de soporte activos",
            description = """
                    Consulta los tipos de documentos de contratación
                    habilitados para la vista pública del docente.
                    """
    )
    @GetMapping("/support-documents/categories")
    public ResponseEntity<List<PublicSupportDocumentCategoryDTO>>
            getSupportDocumentCategories() {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        return ResponseEntity.ok(

                cargaService.getSupportDocumentCategories(
                        idPersonaGeneral
                )

        );
    }

    @Operation(
            summary = "Consulta los documentos de soporte registrados",
            description = """
                    Obtiene los documentos de soporte asociados
                    a la contratación del docente autenticado.
                    """
    )
    @GetMapping("/hiring-records/{idCargaDocente}/support-documents")
    public ResponseEntity<PublicSupportDocumentsDTO> getSupportDocuments(
            @PathVariable Long idCargaDocente) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        return ResponseEntity.ok(

                cargaService.getSupportDocuments(
                        idCargaDocente,
                        idPersonaGeneral
                )

        );
    }

    @Operation(
        summary = "Carga documentos de soporte de la contratación")
    @PostMapping(
            value = "/hiring-records/{idCargaDocente}/support-documents",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PublicSupportDocumentsDTO> uploadSupportDocuments(

            @PathVariable Long idCargaDocente,

            @RequestParam("codigoCategoria")
            String codigoCategoria,

            @RequestParam("archivos")
            List<MultipartFile> archivos) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        return ResponseEntity.ok(
                cargaService.uploadSupportDocuments(
                        idCargaDocente,
                        idPersonaGeneral,
                        codigoCategoria,
                        archivos));
    }


    @Operation(
            summary = "Consulta un archivo de soporte de la contratación")
    @GetMapping(
            "/hiring-records/{idCargaDocente}/support-documents/{fileId}/file")
    public ResponseEntity<Resource> getSupportDocumentFile(
            @PathVariable Long idCargaDocente,
            @PathVariable String fileId) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        CargaDocumentoArchivoDescargaDTO documento =
                cargaService.getSupportDocumentFile(
                        idCargaDocente,
                        idPersonaGeneral,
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
            summary = "Elimina un documento de soporte de la contratación")
    @DeleteMapping(
            "/hiring-records/{idCargaDocente}/support-documents/{fileId}")
    public ResponseEntity<PublicSupportDocumentsDTO> deleteSupportDocumentFile(
            @PathVariable Long idCargaDocente,
            @PathVariable String fileId) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        return ResponseEntity.ok(
                cargaService.deleteSupportDocumentFile(
                        idCargaDocente,
                        idPersonaGeneral,
                        fileId));
    }

    @Operation(
                summary = "Consulta los estados siguientes de la contratación",
                description = """
                        Obtiene las transiciones autorizadas para
                        el docente autenticado, según el estado
                        actual de la contratación y el cumplimiento
                        de la documentación obligatoria.
                        """
        )
        @GetMapping("/hiring-records/{idCargaDocente}/next-states")
        public ResponseEntity<List<EstadoDTO>> listPublicNextStates(
                @PathVariable Long idCargaDocente) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        return ResponseEntity.ok(
                cargaService.listPublicNextStates(
                        idCargaDocente,
                        idPersonaGeneral));
        }

        @Operation(
                summary = "Cambia el estado de la contratación docente",
                description = """
                        Ejecuta una transición autorizada para el
                        docente autenticado, verificando la
                        contratación, los permisos y la documentación
                        obligatoria.
                        """
        )
        @PostMapping("/hiring-records/change-state")
        public ResponseEntity<Void> changePublicProfessorLoadState(
                @RequestBody CambioEstadoCargaFormularioDTO dto) {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        cargaService.changePublicProfessorLoadState(
                dto,
                idPersonaGeneral);

        return ResponseEntity.noContent().build();
        }        
}