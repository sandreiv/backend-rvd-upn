/**
 * Aplicación: rvd
 * Archivo: BasicTablesController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 24/11/2026
 * Modificaciones:
 * 24/11/2026 - Creación inicial para administración de tablas básicas (NOVEDADES)
 * 30/11/2026 - Juan Diego Florez Vera - Catálogo de actividades como árbol jerárquico
 * 26/11/2026 - Se agrega VINCULACIONACTIVIDADES al mismo controlador: el mapping de
 * 02/12/2026 - Juan Diego Florez Vera - Se agrega RESTRICCIONACTIVIDADES al mismo
 *              controlador: tabla básica de restricciones de actividades por
 *              tipo de vinculación
 *              clase baja a /basic-tables y cada tabla queda como subruta
 * 18/12/2026 - Andrés Hernández - Implementación de paginación
 */
package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

import co.edu.unipamplona.ciadti.rvd.model.dto.EliminacionMasivaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NovedadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NovedadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.OpcionAgrupadaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.OpcionArbolDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.VinculacionActividadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.VinculacionActividadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.NovedadAdministracionService;
import co.edu.unipamplona.ciadti.rvd.model.service.RestriccionActividadAdministracionService;
import co.edu.unipamplona.ciadti.rvd.model.service.VinculacionActividadAdministracionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

/**
 * Administración de tablas básicas.
 *
 * Todas las tablas cuelgan de /configuration/administration/basic-tables/<tabla>
 * para que el padre 03 (/configuration/administration/**) siga cubriendo la
 * autorización por METHOD:URL. Cada tabla expone el mismo contrato:
 * /list, /save, /update/{id}, /delete/{id} y /delete-bulk.
 */
@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/administration/basic-tables")
public class BasicTablesController {

    private final NovedadAdministracionService novedadAdministracionService;

    private final VinculacionActividadAdministracionService
            vinculacionActividadAdministracionService;

    private final RestriccionActividadAdministracionService
            restriccionActividadAdministracionService;

    private String resolveSortColumnNovedades(String sortBy) {
        return switch (sortBy) {
            case "tipo" -> "NOVE_TIPO";
            case "descripcion" -> "NOVE_DESCRIPCION";
            default -> "NOVE_TIPO";
        };
    }

    private Sort resolveSortRestriccionActividades(String sortBy, String sortDirection) {
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);

        return switch (sortBy) {
            case "tipoVinculacion" -> Sort.by(direction, "tipoVinculacion");
            case "tipoActividad" -> Sort.by(direction, "tipoActividad");
            default -> Sort.by(
                Sort.Order.asc("tipoVinculacion"),
                Sort.Order.asc("tipoActividad"),
                Sort.Order.asc("id")
            );
        };
    }

    private Sort resolveSortVinculacionActividades(String sortBy, String sortDirection) {
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);

        return switch (sortBy) {
            case "tipoVinculacion" -> Sort.by(direction, "tipoVinculacion");
            case "tipoActividad" -> Sort.by(direction, "tipoActividad");
            case "estado" -> Sort.by(direction, "estado");
            default -> Sort.by(
                Sort.Order.asc("tipoVinculacion"),
                Sort.Order.asc("tipoActividad"),
                Sort.Order.asc("id")
            );
        };
    }

    // =====================================================================
    // NOVEDADES (RVDIES.NOVEDADES)
    // =====================================================================

    @Operation(
            summary = "Lista las novedades",
            description = "Lista las novedades registradas en RVDIES.NOVEDADES"
    )
    @GetMapping("/novedades/list")
    public ResponseEntity<List<NovedadListadoDTO>> listNovedades() {
        return ResponseEntity.ok(
                novedadAdministracionService.listNovedades()
        );
    }

    @Operation(
            summary = "Lista las novedades mediante paginación",
            description = "Lista las novedades registradas en RVDIES.NOVEDADES mediante paginación"
    )
    @GetMapping("/novedades/list-paginated")
    public ResponseEntity<PageResponseDTO<NovedadListadoDTO>> listNovedadesPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "tipo") String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.fromString(sortDirection), resolveSortColumnNovedades(sortBy))
        );
        return ResponseEntity.ok(novedadAdministracionService.listNovedadesPaginated(pageable, searchTerm));
    }

    @Operation(
            summary = "Registra una novedad",
            description = "Crea una novedad en el catálogo de tablas básicas"
    )
    @PostMapping("/novedades/save")
    public ResponseEntity<Void> saveNovedad(
            @RequestBody NovedadFormularioDTO dto
    ) {
        novedadAdministracionService.saveNovedad(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Actualiza una novedad",
            description = "Actualiza una novedad existente del catálogo"
    )
    @PutMapping("/novedades/update/{id}")
    public ResponseEntity<Void> updateNovedad(
            @PathVariable Long id,
            @RequestBody NovedadFormularioDTO dto
    ) {
        novedadAdministracionService.updateNovedad(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina una novedad",
            description = "Elimina una novedad del catálogo tras validar que no esté en uso"
    )
    @DeleteMapping("/novedades/delete/{id}")
    public ResponseEntity<Void> deleteNovedad(
            @PathVariable Long id
    ) {
        novedadAdministracionService.deleteNovedad(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina masivamente novedades",
            description = "Elimina varias novedades según los identificadores indicados"
    )
    @PostMapping("/novedades/delete-bulk")
    public ResponseEntity<Void> deleteBulkNovedades(
            @RequestBody EliminacionMasivaDTO dto
    ) {
        novedadAdministracionService.deleteBulkNovedades(dto.ids());
        return ResponseEntity.ok().build();
    }

    // =====================================================================
    // VINCULACIÓN DE ACTIVIDADES (RVDIES.VINCULACIONACTIVIDADES)
    // =====================================================================

    @Operation(
            summary = "Lista las vinculaciones de actividades",
            description = "Lista RVDIES.VINCULACIONACTIVIDADES con el tipo de vinculación y la actividad"
    )
    @GetMapping("/vinculacion-actividades/list")
    public ResponseEntity<List<VinculacionActividadListadoDTO>> listVinculacionActividades() {
        return ResponseEntity.ok(
                vinculacionActividadAdministracionService
                        .listVinculacionActividades()
        );
    }

    @Operation(
            summary = "Lista las vinculaciones de actividades mediante paginación",
            description = "Lista RVDIES.VINCULACIONACTIVIDADES con el tipo de vinculación y la actividad mediante paginación"
    )
    @GetMapping("/vinculacion-actividades/list-paginated")
    public ResponseEntity<PageResponseDTO<VinculacionActividadListadoDTO>> listVinculacionActividadesPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            resolveSortVinculacionActividades(sortBy, sortDirection)
        );
        return ResponseEntity.ok(vinculacionActividadAdministracionService.listVinculacionActividadesPaginated(pageable, searchTerm));
    }

    @Operation(
            summary = "Catálogo de tipos de vinculación",
            description = "Tipos de vinculación disponibles para el formulario"
    )
    @GetMapping("/vinculacion-actividades/catalogs/tipos-vinculacion")
    public ResponseEntity<List<OpcionAgrupadaDTO>> listTiposVinculacion() {
        return ResponseEntity.ok(
                vinculacionActividadAdministracionService
                        .listTiposVinculacion()
        );
    }

    @Operation(
            summary = "Árbol de actividades",
            description = "Actividades con su jerarquía completa (idPadre) para el selector jerárquico"
    )
    @GetMapping("/vinculacion-actividades/catalogs/arbol-actividades")
    public ResponseEntity<List<OpcionArbolDTO>> listArbolTiposActividad() {
        return ResponseEntity.ok(
                vinculacionActividadAdministracionService
                        .listArbolTiposActividad()
        );
    }

    @Operation(
            summary = "Registra una vinculación de actividad",
            description = "Crea la relación entre un tipo de vinculación y una actividad"
    )
    @PostMapping("/vinculacion-actividades/save")
    public ResponseEntity<Void> saveVinculacionActividad(
            @RequestBody VinculacionActividadFormularioDTO dto
    ) {
        vinculacionActividadAdministracionService
                .saveVinculacionActividad(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Actualiza una vinculación de actividad",
            description = "Actualiza la relación entre un tipo de vinculación y una actividad"
    )
    @PutMapping("/vinculacion-actividades/update/{id}")
    public ResponseEntity<Void> updateVinculacionActividad(
            @PathVariable Long id,
            @RequestBody VinculacionActividadFormularioDTO dto
    ) {
        vinculacionActividadAdministracionService
                .updateVinculacionActividad(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina una vinculación de actividad",
            description = "Elimina el registro por su identificador"
    )
    @DeleteMapping("/vinculacion-actividades/delete/{id}")
    public ResponseEntity<Void> deleteVinculacionActividad(
            @PathVariable Long id
    ) {
        vinculacionActividadAdministracionService
                .deleteVinculacionActividad(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina masivamente vinculaciones de actividad",
            description = "Elimina varios registros según los identificadores indicados"
    )
    @PostMapping("/vinculacion-actividades/delete-bulk")
    public ResponseEntity<Void> deleteBulkVinculacionActividades(
            @RequestBody EliminacionMasivaDTO dto
    ) {
        vinculacionActividadAdministracionService
                .deleteBulkVinculacionActividades(dto.ids());
        return ResponseEntity.ok().build();
    }

    // =====================================================================
    // RESTRICCIONES DE ACTIVIDADES (RVDIES.RESTRICCIONACTIVIDADES)
    // =====================================================================

    @Operation(
            summary = "Lista las restricciones de actividades",
            description = "Lista RVDIES.RESTRICCIONACTIVIDADES con el tipo de vinculación y la actividad"
    )
    @GetMapping("/restricciones-actividades/list")
    public ResponseEntity<List<RestriccionActividadAdministracionListadoDTO>>
            listRestricciones() {
        return ResponseEntity.ok(
                restriccionActividadAdministracionService.listRestricciones()
        );
    }

    @Operation(
            summary = "Lista las restricciones de actividades mediante paginación",
            description = "Lista RVDIES.RESTRICCIONACTIVIDADES con el tipo de vinculación y la actividad mediante paginación"
    )
    @GetMapping("/restricciones-actividades/list-paginated")
    public ResponseEntity<PageResponseDTO<RestriccionActividadAdministracionListadoDTO>> listRestriccionesPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            resolveSortRestriccionActividades(sortBy, sortDirection)
        );
        return ResponseEntity.ok(restriccionActividadAdministracionService.listRestriccionesPaginated(pageable, searchTerm));
    }

    @Operation(
            summary = "Catálogo de tipos de vinculación",
            description = "Tipos de vinculación disponibles para el formulario de restricciones"
    )
    @GetMapping("/restricciones-actividades/catalogs/tipos-vinculacion")
    public ResponseEntity<List<OpcionAgrupadaDTO>> listTiposVinculacionRestricciones() {
        return ResponseEntity.ok(
                restriccionActividadAdministracionService
                        .listTiposVinculacion()
        );
    }

    @Operation(
            summary = "Catálogo de actividades de primer nivel",
            description = "Actividades de RVDIES.TIPOACTIVIDADES sin TIAC_IDPADRE: las únicas que se pueden restringir"
    )
    @GetMapping("/restricciones-actividades/catalogs/actividades-primer-nivel")
    public ResponseEntity<List<OpcionAgrupadaDTO>>
            listActividadesPrimerNivel() {
        return ResponseEntity.ok(
                restriccionActividadAdministracionService
                        .listTiposActividadPrimerNivel()
        );
    }

    @Operation(
            summary = "Registra una restricción de actividad",
            description = "Crea la restricción de una actividad de primer nivel para un tipo de vinculación"
    )
    @PostMapping("/restricciones-actividades/save")
    public ResponseEntity<Void> saveRestriccion(
            @RequestBody RestriccionActividadAdministracionFormularioDTO dto
    ) {
        restriccionActividadAdministracionService.saveRestriccion(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Actualiza una restricción de actividad",
            description = "Actualiza la relación entre un tipo de vinculación y una actividad de primer nivel"
    )
    @PutMapping("/restricciones-actividades/update/{id}")
    public ResponseEntity<Void> updateRestriccion(
            @PathVariable Long id,
            @RequestBody RestriccionActividadAdministracionFormularioDTO dto
    ) {
        restriccionActividadAdministracionService.updateRestriccion(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina una restricción de actividad",
            description = "Elimina el registro por su identificador"
    )
    @DeleteMapping("/restricciones-actividades/delete/{id}")
    public ResponseEntity<Void> deleteRestriccion(
            @PathVariable Long id
    ) {
        restriccionActividadAdministracionService.deleteRestriccion(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina masivamente restricciones de actividad",
            description = "Elimina varios registros según los identificadores indicados"
    )
    @PostMapping("/restricciones-actividades/delete-bulk")
    public ResponseEntity<Void> deleteBulkRestricciones(
            @RequestBody EliminacionMasivaDTO dto
    ) {
        restriccionActividadAdministracionService
                .deleteBulkRestricciones(dto.ids());
        return ResponseEntity.ok().build();
    }
}
