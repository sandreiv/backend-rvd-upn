/**
 * Aplicación: rvd
 * Archivo: ViceacadController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 22/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaMasivoFormularioDTO;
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
import co.edu.unipamplona.ciadti.rvd.model.service.PeriodoUniversidadService;
import co.edu.unipamplona.ciadti.rvd.model.service.ViceacadService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/viceacad")
public class ViceacadController {

    private final PeriodoUniversidadService periodoUniversidadService;
    private final ViceacadService viceacadService;
    private final ConvocatoriaPrecargaService convocatoriaPrecargaService;

    @Operation(
        summary = "Obtiene las convocatorias activas",
        description = "Obtiene las convocatorias activas del periodo universitario indicado."
    )
    @GetMapping("/list-active-calls")
    public ResponseEntity<List<ConvocatoriaDTO>> listActivePreloadCalls(@RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(convocatoriaPrecargaService.findActivePreloadCalls(idPeriodoUniversidad));
    }

    @Operation(
        summary = "Obtiene la lista de periodos de universidad",
        description = "Obtiene la lista de periodos universitarios disponibles."
    )
    @GetMapping("/list-university-period")
    public ResponseEntity<List<PeriodoUniversidadDTO>> listUniversityPeriod() {
        List<PeriodoUniversidadDTO> periods = periodoUniversidadService.findUniversityPeriodList();
        return new ResponseEntity<>(periods, HttpStatus.OK);
    }

    @Operation(
        summary = "Obtiene todas las coordinaciones para verificación de Vicerrectoría Académica",
        description = "Valida el perfil activo VICEACADEMICA y lista todas las coordinaciones de la convocatoria y periodo indicados."
    )
    @GetMapping("/list")
    public ResponseEntity<List<CoordinacionDTO>> listCoordinations(@RequestParam Long idConvocatoria, @RequestParam Long idPeriodoUniversidad) {
        return ResponseEntity.ok(viceacadService.findCoordinations(idConvocatoria, idPeriodoUniversidad));
    }

    @Operation(
        summary = "Lista los tipos de vinculación con docentes registrados",
        description = "Lista los tipos de vinculación de la convocatoria que tienen docentes registrados en CARGADOCENTE."
    )
    @GetMapping("/list-linkage-types")
    public ResponseEntity<TipoVinculacionListadoDTO> listLinkageTypes(@RequestParam Long idConvocatoria) {
        return ResponseEntity.ok(viceacadService.findLinkageTypesByCall(idConvocatoria));
    }

    @Operation(
        summary = "Lista los tipos de vinculación con docentes del perfil Viceacadémica",
        description = "Incluye los tipos de vinculación y docentes cuyos estados están asociados al perfil VICEACADEMICA en PERFILESTADO, filtrados por coordinación cuando se indica."
    )
    @GetMapping("/list-linkage-types-with-professors")
    public ResponseEntity<TipoVinculacionConDocentesListadoDTO> listLinkageTypesWithProfessors(
            @RequestParam Long idConvocatoria,
            @RequestParam(required = false) Long idCoordinacion) {
        return ResponseEntity.ok(
                viceacadService.findLinkageTypesWithProfessorsByCall(idConvocatoria, idCoordinacion));
    }

    @Operation(
        summary = "Obtiene el total de la carga de una coordinación",
        description = "Calcula totales de docentes, contratación y árbol de horas para la coordinación y convocatoria indicadas."
    )
    @GetMapping("/total-coordination")
    public ResponseEntity<TotalCargaDTO> getCoordinationLoadTotal(@RequestParam Long idCoordinacion, @RequestParam Long idConvocatoria) {
        return ResponseEntity.ok(viceacadService.getCoordinationLoadTotal(idCoordinacion, idConvocatoria));
    }

    @Operation(
        summary = "Lista los docentes visibles para el perfil indicado",
        description = "Filtra los docentes del tipo de vinculación convocatoria por los estados activos del perfil en PERFILESTADO."
    )
    @GetMapping("/list-professors")
    public ResponseEntity<List<DocenteCargaDTO>> listProfessors(@RequestParam Long idTipoVinculacionConvocatoria, @RequestParam String nombrePerfil) {
        return ResponseEntity.ok(viceacadService.listProfessors(idTipoVinculacionConvocatoria, nombrePerfil));
    }

    @Operation(
        summary = "Obtiene el resumen completo de una carga docente",
        description = "Devuelve valores de contratación, horas por actividad, centros de costo e historial de comentarios."
    )
    @GetMapping("/professor-load-summary")
    public ResponseEntity<ResumenCargaDocenteDTO> getProfessorLoadSummary(@RequestParam Long idCargaDocente) {
        return ResponseEntity.ok(viceacadService.getProfessorLoadSummary(idCargaDocente));
    }

    @Operation(
        summary = "Lista los estados siguientes permitidos para Viceacadémica",
        description = "Consulta los estados destino permitidos desde el estado actual para el perfil VICEACADEMICA."
    )
    @GetMapping("/next-states")
    public ResponseEntity<List<EstadoDTO>> listNextLoadStates(@RequestParam Long idEstado) {
        return ResponseEntity.ok(viceacadService.listNextLoadStates(idEstado));
    }

    @Operation(
        summary = "Cambia el estado de una carga docente como Viceacadémica",
        description = "Valida el perfil VICEACADEMICA y la transición en ESTADOSIGUIENTE/PERMISOS, registra historial y actualiza CARGADOCENTE."
    )
    @PostMapping("/change-professor-load-state")
    public ResponseEntity<Void> changeProfessorLoadState(@RequestBody CambioEstadoCargaFormularioDTO dto) {
        viceacadService.changeProfessorLoadState(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Cambia el estado de múltiples cargas docentes de forma atómica como Viceacadémica",
        description = "Valida el perfil VICEACADEMICA y aplica la transición configurada en ESTADOSIGUIENTE/PERMISOS a todas las cargas seleccionadas dentro de una misma transacción."
    )
    @PostMapping("/change-professor-load-state-bulk")
    public ResponseEntity<Void> changeProfessorLoadStateBulk(@RequestBody CambioEstadoCargaMasivoFormularioDTO dto) {
        viceacadService.changeProfessorLoadStateBulk(dto);
        return ResponseEntity.ok().build();
    }
}
