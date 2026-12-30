package co.edu.unipamplona.ciadti.rvd.controller;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import co.edu.unipamplona.ciadti.rvd.model.dto.AsignarResolucionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FileDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GenerateResolutionDocumentRequestDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionCatalogosDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.ConvocatoriaPrecargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.PeriodoUniversidadService;
import co.edu.unipamplona.ciadti.rvd.model.service.ResolucionFirmaRectorService;
import co.edu.unipamplona.ciadti.rvd.model.service.ResolucionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/resolutions")
public class ResolucionesController {
    
    private final PeriodoUniversidadService periodoUniversidadService;
    private final ConvocatoriaPrecargaService convocatoriaPrecargaService;
    private final ResolucionService resolucionService;
    private final ResolucionFirmaRectorService resolucionFirmaRectorService;

    @Operation(
        summary = "Obtiene la lista de periodos de universidad",
        description = "Obtiene la lista de periodos de universidad"
    )
    @GetMapping("/list-university-period")
    public ResponseEntity<List<PeriodoUniversidadDTO>> listUniversityPeriod() {
        List<PeriodoUniversidadDTO> periods = periodoUniversidadService.findUniversityPeriodList();
        return new ResponseEntity<>(periods, HttpStatus.OK);
    }
    
    @Operation(
        summary = "Obtiene las convocatorias activas",
        description = "Obtiene las convocatorias."
    )
    @GetMapping("/list-active-calls")
    public ResponseEntity<List<ConvocatoriaDTO>> listActivePreloadCalls(@RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(convocatoriaPrecargaService.findActivePreloadCalls(idPeriodoUniversidad));
    }

    @Operation(
        summary = "Obtiene las coordinaciones padres",
        description = """
            Devuelve todas las coordinaciones padres registradas en el sistema.
            unidadAreaPadre es NULL porque no tienen padre.
            idPeriodoUniversidad es obligatorio. idConvocatoria, si se envía, debe pertenecer a ese periodo.
            """
    )
    @GetMapping("/list-faculties")
    public ResponseEntity<List<CoordinacionDTO>> listCoordinations(
            @RequestParam(required = true) Long idConvocatoria,
            @RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(resolucionService.findParentCoordinations(idConvocatoria, idPeriodoUniversidad));
    }

    @Operation  (
        summary = "Obtiene catálogos para la generación de la norma",
        description = "Lista tipos de norma y entidades emisoras para el formulario de generación"
    )
    @GetMapping("/catalogs")
    public ResponseEntity<ResolucionCatalogosDTO> getCatalogs() {
        return ResponseEntity.ok(resolucionService.getCatalogs());
    }

    @Operation(
        summary = "Lista los tipos de vinculación con docentes en toda la coordinación padre indicada",
        description = """
            Une RVDIES.TIPOVINCULACIONCONVOCATORIA con RVDIES.TIPOVINCULACION por CONV_ID
            y trae ACADEMICO.CLASIFICACIONDOCENTE y ACADEMICO.DEDICACIONDOCENTE.
            Solo incluye los tipos que tengan docentes en RVDIES.CARGADOCENTE
            cuyo CADO.ESTA_ID esté asociado al perfil Admin resoluciones en RVDIES.PERFILESTADO.
            En cada tipo incluye esos docentes: persona, categoría, coordinación,
            ESTA_ID de la carga (idEstado), estado de RVDIES.ESTADOS, fechas, valores,
            horas, puntos, semanas y si tiene actividades en RVDIES.DETALLECARGADOCENTE.
            El perfil usado es Admin resoluciones.
            La respuesta es TipoVinculacionConDocentesListadoDTO.
            Si la convocatoria o el perfil no existen, responde 404.
            Si el perfil no tiene estados activos, la lista va vacía.
            """
    )
    @GetMapping("/list-linkage-types-with-professors")
    public ResponseEntity<ResolucionTipoVinculacionListadoDTO> listLinkageTypesWithProfessors(
            @RequestParam Long idConvocatoria,
            @RequestParam List<Long> idsCoordinacion) {
        return ResponseEntity.ok(resolucionService.findLinkageTypesWithProfessorsByCallAndCoordination(idConvocatoria, idsCoordinacion));
    }

    @Operation(
        summary = "Obtiene el resumen completo de una carga docente",
        description = "Devuelve valores de contratación, horas por actividad, centros de costo e historial de comentarios."
    )
    @GetMapping("/professor-load-summary")
    public ResponseEntity<ResumenCargaDocenteDTO> getProfessorLoadSummary(@RequestParam Long idCargaDocente) {
        return ResponseEntity.ok(resolucionService.getProfessorLoadSummary(idCargaDocente));
    }

    @Operation(
        summary = "Asigna un número de resolución a una carga docente con sus respectivas fechas",
        description = """
            Crea un registro en RVDIES.DOCUMENTOCONTRATOCARGADOCENTE con las fechas y número de resolución
            para cada uno de los docentes enviados
        """
    )
    @PostMapping("/assign-resolutions-number")
    public ResponseEntity<Void> assignResolutionsNumbers(@RequestBody AsignarResolucionFormularioDTO dto) {
        resolucionService.assignResolutionsNumbers(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza una carga docente para eliminar su numero de resolución",
        description = "Actualiza una carga docente para eliminar su numero de resolución"
    )
    @PutMapping("/remove-resolution-number/{idCargaDocente}")
    public ResponseEntity<Void> removeResolutionNumber(@PathVariable Long idCargaDocente) {
        resolucionService.removeResolutionNumber(idCargaDocente);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Crea la tabla de norma y relaciona con las entidades necesarias para completar la generación del documento",
        description = """
            Crea registros en TALENTOV3.DOCUMENTOVINCULACION, GENERAL.NORMAGENERAL y GENERAL.PERSONANORMADOCUMENTOGENERAL,
            y actualiza el registro en RVDIES.DOCUMENTOCONTRATOCARGADOCENTE del docente con los nuevos datos de la plantilla para cada uno de los docentes enviados
        """
    )
    @PostMapping("/generate-norm-document")
    public ResponseEntity<byte[]> generateNormDocument(@RequestBody GenerateResolutionDocumentRequestDTO dto) {
        FileDTO file = resolucionService.generateNormDocument(dto.norma(), dto.cambioEstado());

        return ResponseEntity.ok()
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename(file.fileName(), StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .contentType(MediaType.APPLICATION_PDF)
            .body(file.content());
    }

    @Operation(
        summary = "Actualiza una carga docente para eliminar su documento de norma",
        description = """
            Actualiza una carga docente para eliminar su documento de norma, revisando registros en TALENTOV3.DOCUMENTOVINCULACION,
            GENERAL.NORMAGENERAL, GENERAL.PERSONANORMADOCUMENTOGENERAL, y actualizando el registro en RVDIES.DOCUMENTOCONTRATOCARGADOCENTE del docente
        """
    )
    @PutMapping("/remove-norm-document/{idCargaDocente}")
    public ResponseEntity<Void> removeNormDocument(@PathVariable Long idCargaDocente, @RequestBody CambioEstadoCargaFormularioDTO cambioEstadoDto) {
        resolucionService.removeNormDocument(idCargaDocente, cambioEstadoDto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Lista los estados siguientes de un estado",
        description = """
            Recibe el ESTA_ID actual de la carga, el mismo idEstado del listado de docentes.
            Usa el perfil Admin resoluciones y el PEGE_ID de la persona autenticada.
            Devuelve los destinos de RVDIES.ESTADOSIGUIENTE cuyo permiso en
            RVDIES.PERMISOS pertenece a ese perfil y la persona lo tiene activo
            en RVDIES.PERFILPERSONA.
            Cada estado trae id, nombre, descripción, tipo y orden.
            Si no hay persona autenticada, responde 401.
            Si el estado no existe, responde 404.
            Si no hay transiciones para ese origen, o la persona no tiene
            el perfil Admin restricciones activo, responde una lista vacía.
            """
    )
    @GetMapping("/next-states")
    public ResponseEntity<List<EstadoDTO>> listNextLoadStates(@RequestParam Long idEstado) {
        return ResponseEntity.ok(resolucionService.listNextLoadStates(idEstado));
    }


    @Operation(
        summary = "Carga la imagen de firma de una resolución",
        description = "Almacena físicamente la imagen y devuelve su ruta relativa"
    )
    @PostMapping(
        value = "/signature-file",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, String>> agregarFirmaArchivo(@RequestParam("archivo") MultipartFile archivo) {
        String rutaArchivo = resolucionFirmaRectorService.agregarFirmaArchivo(archivo);
        return ResponseEntity.ok(Map.of("rutaArchivo", rutaArchivo));
    }

    @Operation(
        summary = "Elimina la imagen de firma de una resolución",
        description = "Elimina físicamente la imagen identificada por su ruta relativa"
    )
    @DeleteMapping("/signature-file")
    public ResponseEntity<Void> eliminarFirmaArchivo(@RequestParam String rutaArchivo) {
        resolucionFirmaRectorService.eliminarFirmaArchivo(rutaArchivo);
        return ResponseEntity.noContent().build();
    }
}
