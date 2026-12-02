package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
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
        return ResponseEntity.ok(decanoService.findChildCoordinationsByDean(idConvocatoria, idPeriodoUniversidad));
    }
    
    @Operation(
        summary = "Lista los tipos de vinculación con docentes registrados",
        description = """
            Une RVDIES.TIPOVINCULACIONCONVOCATORIA con RVDIES.TIPOVINCULACION por CONV_ID
            y solo incluye los TIVC que tengan al menos un registro en RVDIES.CARGADOCENTE.
            Trae ACADEMICO.CLASIFICACIONDOCENTE y ACADEMICO.DEDICACIONDOCENTE.
            La respuesta es TipoVinculacionListadoDTO. Cada ítem es TipoVinculacionesDTO:
            id es TIVI_ID e idTipoVinculacionConvocatoria es TIVC_ID.
            clasificacionDocente y dedicacionDocente incluyen id y descripcion, además de
            mínimos, máximos, forma de pago, tipo de contrato, si es de planta y tipo de horas.
            """
    )
    @GetMapping("/list-linkage-types")
    public ResponseEntity<TipoVinculacionListadoDTO> listLinkageTypes(@RequestParam Long idConvocatoria) {
        return ResponseEntity.ok(decanoService.findLinkageTypesByCall(idConvocatoria));
    }

    @Operation(
        summary = "Obtiene el total de la carga de una coordinación hija del decano",
        description = """
            Recibe idCoordinacion e idConvocatoria. idPersona sale del JWT.
            La coordinación debe ser hija de una coordinación del decano (sin padre).
            Suma las cargas vigentes de RVDIES.CARGADOCENTE de esa coordinación
            cuyo tipo de vinculación pertenece a la convocatoria.
            Excluye las marcadas como novedad.
            Retorna la cantidad de cargas, prestaciones, contratos y total,
            además de las horas en árbol según el padre de RVDIES.TIPOACTIVIDADES.
            Cada nodo trae sus hijos. Las horas del nodo suman las de su subárbol.
            totalHoras es la suma de las raíces.
            Si la coordinación o la convocatoria no existen, responde 404.
            Si la coordinación no pertenece al decano, responde 403.
            Si no hay cargas, los totales van en cero y la lista de horas vacía.
            """
    )
    @GetMapping("/total-coordination")
    public ResponseEntity<TotalCargaDTO> getCoordinationLoadTotal(
            @RequestParam Long idCoordinacion,
            @RequestParam Long idConvocatoria) {
        return ResponseEntity.ok(decanoService.getCoordinationLoadTotal(idCoordinacion, idConvocatoria));
    }

    @Operation(
        summary = "Lista los docentes visibles para el perfil del decano",
        description = """
            Solo docentes con registro en RVDIES.CARGADOCENTE para ese TIVC_ID
            cuyo CADO.ESTA_ID esté asociado al perfil indicado en RVDIES.PERFILESTADO.
            nombrePerfil identifica el perfil (ej. Decano) y determina los estados válidos.
            Incluye persona, categoría, coordinación, ESTA_ID de la carga (idEstado),
            el estado de RVDIES.ESTADOS, fechas, valores, horas,
            puntos, semanas y si tiene actividades en RVDIES.DETALLECARGADOCENTE.
            Si el tipo de vinculación o el perfil no existen, responde 404.
            """
    )
    @GetMapping("/list-professors")
    public ResponseEntity<List<DocenteCargaDTO>> listProfessors(
            @RequestParam Long idTipoVinculacionConvocatoria,
            @RequestParam String nombrePerfil) {
        return ResponseEntity.ok(
                decanoService.listProfessors(idTipoVinculacionConvocatoria, nombrePerfil));
    }

    @Operation(
        summary = "Obtiene el resumen completo de una carga docente",
        description = """
            Recibe idCargaDocente. La carga debe pertenecer a una coordinación hija del decano.
            valorContratacion sale de CADO_VALORPRESTACIONES, CADO_SALARIO y CADO_TOTALCONTRATO.
            horasActividades y centrosCosto se arman desde RVDIES.DETALLECARGADOCENTE
            (el centro de costo es DECD.CECO_ID).
            comentarios salen de RVDIES.ESTADOCARGA.ESCA_COMENTARIO.
            Si la carga no existe responde 404; si no pertenece al decano, 403.
            """
    )
    @GetMapping("/professor-load-summary")
    public ResponseEntity<ResumenCargaDocenteDTO> getProfessorLoadSummary(
            @RequestParam Long idCargaDocente) {
        return ResponseEntity.ok(decanoService.getProfessorLoadSummary(idCargaDocente));
    }
}
