/**
 * Aplicación: rvd
 * Archivo: CategoryPointsController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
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
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaCatalogoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.PuntosCategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/administration/category-points")
public class CategoryPointsController {
    
    private final PuntosCategoriaService service;

    // Con alias en la columna porque el ordenado usa projection
    private Sort resolveSort(String sortBy, String sortDirection) {
        Sort.Direction direction = Sort.Direction.fromString(sortDirection);

        return switch (sortBy) {
            case "nivelEducativo" -> Sort.by(direction, "nivelEducativo");
            case "categoriaCatedratico" -> Sort.by(direction, "categoriaCatedratico");
            case "estado" -> Sort.by(direction, "estado");
            default -> Sort.by(
                Sort.Order.asc("nivelEducativo"),
                Sort.Order.asc("categoriaCatedratico")
            );
        };
    }

    @Operation(
        summary = "Obtiene catálogos para los puntos por categoría",
        description = "Lista niveles educativos y categorías de catedráticos para el formulario"
    )
    @GetMapping("/catalogs")
    public ResponseEntity<PuntosCategoriaCatalogoDTO> getCatalogs() {
        return ResponseEntity.ok(service.getCatalogs());
    }

    
    @Operation(
        summary = "Lista puntos por categoría",
        description = "Lista los puntos por categoría configurados"
    )
    @GetMapping("/list")
    public ResponseEntity<List<PuntosCategoriaListadoDTO>> list() {
        return ResponseEntity.ok(service.listCategoryPoints());
    }

    @Operation(
        summary = "Lista puntos por categoría mediante paginación",
        description = "Lista los puntos por categoría configurados mediante paginación"
    )
    @GetMapping("/list-paginated")
    public ResponseEntity<PageResponseDTO<PuntosCategoriaListadoDTO>> listPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            resolveSort(sortBy, sortDirection)
        );
        return ResponseEntity.ok(service.listCategoryPointsPaginated(pageable, searchTerm));
    }

    @Operation(
        summary = "Guarda puntos por categoría",
        description = "Registra los puntos por categoría"
    )
    @PostMapping("/save")
    public ResponseEntity<Void> save(@RequestBody PuntosCategoriaFormularioDTO dto) {
        service.saveCategoryPoints(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza puntos por categoría",
        description = "Actualiza los puntos por categoría configurados"
    )
    @PutMapping("/update/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @RequestBody PuntosCategoriaFormularioDTO dto) {
        service.updateCategoryPoints(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina puntos por categoría",
        description = "Elimina un punto por categoría registrado"
    )
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteCategoryPoints(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina varios puntos por categoría",
        description = "Elimina uno o varios puntos por categoría registrados"
    )
    @PostMapping("/delete-bulk")
    public ResponseEntity<Void> deleteBulk(@RequestBody EliminacionMasivaDTO dto) {
        service.deleteBulkCategoryPoints(dto.ids());
        return ResponseEntity.ok().build();
    }
}
