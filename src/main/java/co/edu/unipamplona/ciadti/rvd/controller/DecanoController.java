package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.ConvocatoriaPrecargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.DecanoService;
import co.edu.unipamplona.ciadti.rvd.model.service.PeriodoUniversidadService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/dean")
public class DecanoController {

    private final PeriodoUniversidadService periodoUniversidadService;
    private final DecanoService decanoService;
    private final ConvocatoriaPrecargaService convocatoriaPrecargaService;

    @Operation(
        summary = "Obtiene las convocatorias activas",
        description = "Obtiene las convocatorias."
    )
    @GetMapping("/list-active-calls")
    public ResponseEntity<List<ConvocatoriaDTO>> listActivePreloadCalls(@RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(convocatoriaPrecargaService.findActivePreloadCalls(idPeriodoUniversidad));
    }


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
        summary = "Obtiene las coordinaciones hijas del decano",
        description = """
            idPersona sale del JWT. Un decano es quien tiene PERSONACOORDINACION activa
            sobre una coordinación sin padre (COOR_IDPADRE IS NULL).
            Devuelve las coordinaciones hijas (COOR_IDPADRE = coordinación del decano).
            unidadAreaPadre es el área de esa coordinación padre.
            idPeriodoUniversidad es obligatorio. idConvocatoria, si se envía, debe pertenecer a ese periodo.
            """
    )
    @GetMapping("/list")
    public ResponseEntity<List<CoordinacionDTO>> listCoordinations(
            @RequestParam(required = true) Long idConvocatoria,
            @RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(
                decanoService.findChildCoordinationsByDean(idConvocatoria, idPeriodoUniversidad));
    }
    
    /*@Operation(
        summary = "Lista los tipos de vinculación de una convocatoria",
        description = """
            Une RVDIES.TIPOVINCULACIONCONVOCATORIA con RVDIES.TIPOVINCULACION por CONV_ID
            y trae ACADEMICO.CLASIFICACIONDOCENTE y ACADEMICO.DEDICACIONDOCENTE.
            La respuesta es TipoVinculacionListadoDTO. Cada ítem es TipoVinculacionesDTO:
            id es TIVI_ID e idTipoVinculacionConvocatoria es TIVC_ID.
            clasificacionDocente y dedicacionDocente incluyen id y descripcion, además de
            mínimos, máximos, forma de pago, tipo de contrato, si es de planta y tipo de horas.
            """
    )
    @GetMapping("/list-linkage-types")
    public ResponseEntity<TipoVinculacionListadoDTO> listLinkageTypes(@RequestParam Long idConvocatoria) {
        return ResponseEntity.ok(cargaService.findLinkageTypesByCall(idConvocatoria));
    }

    @Operation(
        summary = "Lista los docentes de un tipo de vinculación de la convocatoria",
        description = """
            Solo docentes con registro en RVDIES.CARGADOCENTE para ese TIVC_ID.
            Incluye persona, categoría, coordinación, ESTA_ID de la carga (idEstado),
            el estado de RVDIES.ESTADOS, fechas, valores, horas,
            puntos, semanas y si tiene actividades en RVDIES.DETALLECARGADOCENTE.
            Si el tipo de vinculación no existe, responde 404.
            """
    )
    @GetMapping("/list-professors")
    public ResponseEntity<List<DocenteCargaDTO>> listProfessors(
            @RequestParam Long idTipoVinculacionConvocatoria) {
        return ResponseEntity.ok(cargaService.listProfessors(idTipoVinculacionConvocatoria));
    }*/
}
