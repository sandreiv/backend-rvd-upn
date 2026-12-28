package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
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
        summary = "Lista los tipos de vinculación con docentes del perfil Decano",
        description = """
            Une RVDIES.TIPOVINCULACIONCONVOCATORIA con RVDIES.TIPOVINCULACION por CONV_ID
            y trae ACADEMICO.CLASIFICACIONDOCENTE y ACADEMICO.DEDICACIONDOCENTE.
            Solo incluye los tipos que tengan docentes en RVDIES.CARGADOCENTE
            cuyo CADO.ESTA_ID esté asociado al perfil Decano en RVDIES.PERFILESTADO.
            En cada tipo incluye esos docentes: persona, categoría, coordinación,
            ESTA_ID de la carga (idEstado), estado de RVDIES.ESTADOS, fechas, valores,
            horas, puntos, semanas y si tiene actividades en RVDIES.DETALLECARGADOCENTE.
            El perfil usado es Decano.
            La respuesta es TipoVinculacionConDocentesListadoDTO.
            Si la convocatoria o el perfil no existen, responde 404.
            Si el perfil no tiene estados activos, la lista va vacía.
            """
    )
    @GetMapping("/list-linkage-types-with-professors")
    public ResponseEntity<TipoVinculacionConDocentesListadoDTO> listLinkageTypesWithProfessors(
            @RequestParam Long idConvocatoria,
            @RequestParam(required = false) Long idCoordinacion) {
        return ResponseEntity.ok(
                decanoService.findLinkageTypesWithProfessorsByCall(idConvocatoria, idCoordinacion));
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

    @Operation(
        summary = "Lista los estados siguientes de un estado",
        description = """
            Recibe el ESTA_ID actual de la carga, el mismo idEstado del listado de docentes.
            Usa el perfil Decano y el PEGE_ID de la persona autenticada.
            Devuelve los destinos de RVDIES.ESTADOSIGUIENTE cuyo permiso en
            RVDIES.PERMISOS pertenece a ese perfil y la persona lo tiene activo
            en RVDIES.PERFILPERSONA.
            Cada estado trae id, nombre, descripción, tipo y orden.
            Si no hay persona autenticada, responde 401.
            Si el estado no existe, responde 404.
            Si no hay transiciones para ese origen, o la persona no tiene
            el perfil Decano activo, responde una lista vacía.
            """
    )
    @GetMapping("/next-states")
    public ResponseEntity<List<EstadoDTO>> listNextLoadStates(@RequestParam Long idEstado) {
        return ResponseEntity.ok(decanoService.listNextLoadStates(idEstado));
    }

    @Operation(
        summary = "Cambia el estado de una carga docente",
        description = """
            Recibe idCargaDocente, el idEstado actual del listado de docentes y el
            idEstadoDestino elegido entre las salidas de GET /configuration/dean/next-states.
            El idEstado enviado debe coincidir con el ESTA_ID actual de RVDIES.CARGADOCENTE.
            RVDIES.ESTADOCARGA de esa carga.
            La carga debe pertenecer a una coordinación hija del decano autenticado.
            La pareja origen-destino debe existir en RVDIES.ESTADOSIGUIENTE.
            Inserta un historial nuevo con ESTA_IDANTERIOR en el estado actual,
            ESTA_IDNUEVO en el destino elegido, PEGE_ID de la persona autenticada
            y ESCA_FECHA del momento del cambio.
            comentario es opcional: si viene, se guarda en ESCA_COMENTARIO.
            Si viene vacío, esa columna queda nula.
            Actualiza ESTA_ID de RVDIES.CARGADOCENTE con ese destino.
            Si la carga o alguno de los estados no existen, responde 404.
            Si el estado enviado no es el actual, la carga ya está en el destino
            o la transición no está permitida, responde 409.
            Si no hay persona autenticada, responde 401. Si la carga no pertenece
            al decano, la persona no tiene el perfil Decano activo o ese perfil
            no autoriza la transición, responde 403. Si el perfil Decano no existe,
            responde 404.
            """
    )
    @PostMapping("/change-professor-load-state")
    public ResponseEntity<Void> changeProfessorLoadState(@RequestBody CambioEstadoCargaFormularioDTO dto) {
        decanoService.changeProfessorLoadState(dto);
        return ResponseEntity.ok().build();
    }
}
