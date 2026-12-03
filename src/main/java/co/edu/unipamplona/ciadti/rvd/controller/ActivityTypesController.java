/**
 * Aplicación: rvd
 * Archivo: ActivityTypesController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 10/11/2026
 * Modificaciones:
 * 10/11/2026 - Leonel Antonio Perez Rios - Creación inicial de endpoints para administración de tipos de actividad
 * 10/11/2026 - Leonel Antonio Perez Rios - Adición de endpoint /all para listado jerárquico
 */
package co.edu.unipamplona.ciadti.rvd.controller;

import co.edu.unipamplona.ciadti.rvd.model.dto.EliminacionMasivaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadComponenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadDetalleDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.TipoActividadesService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/administration/activity-types")
public class ActivityTypesController {

    private final TipoActividadesService tipoActividadesService;

    @Operation(summary = "Lista los componentes de tipos de actividad", description = "Lista los componentes disponibles definidos en TipoActividadComponenteEnum")
    @GetMapping("/components")
    public ResponseEntity<List<TipoActividadComponenteDTO>> listActivityComponents() {
        return ResponseEntity.ok(tipoActividadesService.listActivityComponents());
    }

    @Operation(
            summary = "Lista todos los tipos de actividad",
            description = "Lista todos los tipos de actividad en estructura jerárquica completa"
    )
    @GetMapping("/all")
    public ResponseEntity<List<TipoActividadDetalleDTO>> listAllActivityTypes() {
        return ResponseEntity.ok(tipoActividadesService.listAllActivityTypes());
    }

    @Operation(
            summary = "Lista tipos de actividad padre",
            description = "Lista los tipos de actividad principales de administración"
    )
    @GetMapping("/list")
    public ResponseEntity<List<TipoActividadDetalleDTO>> listActivityTypes() {
        return ResponseEntity.ok(tipoActividadesService.listParentActivityTypes());
    }

    @Operation(
            summary = "Lista tipos de actividad hijas",
            description = "Lista los tipos de actividad hijas correspondientes al tipo padre indicado"
    )
    @GetMapping("/{idPadre}/children/list")
    public ResponseEntity<List<TipoActividadDetalleDTO>> listChildActivityTypes(@PathVariable Long idPadre) {
        return ResponseEntity.ok(tipoActividadesService.listChildActivityTypes(idPadre));
    }

    @Operation(
            summary = "Registra un tipo de actividad padre",
            description = "Crea un nuevo tipo de actividad principal"
    )
    @PostMapping("/save")
    public ResponseEntity<Void> saveActivityType(@RequestBody TipoActividadFormularioDTO dto) {
        tipoActividadesService.saveActivityType(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Registra un tipo de actividad hija",
            description = "Crea un nuevo tipo de actividad asociado a un tipo de actividad padre"
    )
    @PostMapping("/{idPadre}/children/save")
    public ResponseEntity<Void> saveChildActivityType(
            @PathVariable Long idPadre,
            @RequestBody TipoActividadFormularioDTO dto
    ) {
        tipoActividadesService.saveChildActivityType(idPadre, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Actualiza un tipo de actividad",
            description = "Actualiza la información de un tipo de actividad existente"
    )
    @PutMapping("/update/{id}")
    public ResponseEntity<Void> updateActivityType(
            @PathVariable Long id,
            @RequestBody TipoActividadFormularioDTO dto
    ) {
        tipoActividadesService.updateActivityType(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina un tipo de actividad",
            description = "Elimina un tipo de actividad por identificador"
    )
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteActivityType(@PathVariable Long id) {
        tipoActividadesService.deleteActivityType(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina masivamente tipos de actividad",
            description = "Elimina varios tipos de actividad según los identificadores indicados"
    )
    @PostMapping("/delete-bulk")
    public ResponseEntity<Void> deleteBulkActivityTypes(@RequestBody EliminacionMasivaDTO dto) {
        tipoActividadesService.deleteBulkActivityTypes(dto.ids());
        return ResponseEntity.ok().build();
    }
}
