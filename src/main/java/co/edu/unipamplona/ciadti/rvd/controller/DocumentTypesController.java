/**
 * Aplicación: rvd
 * Archivo: DocumentTypesController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 27/11/2026
 * Modificaciones:
 * 27/11/2026 - Andrés Hernández - Creación inicial
 * 16/12/2026 - Andrés Hernández - Adición método de paginación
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
import co.edu.unipamplona.ciadti.rvd.model.dto.TiposDocumentoContratacionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TiposDocumentoContratacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.TiposDocumentoContratacionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/administration/document-types")
public class DocumentTypesController {
    
    private final TiposDocumentoContratacionService service;

    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "nombre" -> "TIDC_NOMBRE";
            case "descripcion" -> "TIDC_DESCRIPCION";
            case "esObligatorio" -> "TIDC_OBLIGATORIO";
            default -> "TIDC_NOMBRE";
        };
    }

    @Operation(
        summary = "Lista tipos de documentos",
        description = "Lista los tipos de documentos configurados para la contratación"
    )
    @GetMapping("/list")
    public ResponseEntity<List<TiposDocumentoContratacionListadoDTO>> list() {
        return ResponseEntity.ok(service.listDocumentTypes());
    }

    @Operation(
        summary = "Lista tipos de documentos mediante paginación",
        description = "Lista los tipos de documentos configurados para la contratación mediante paginación"
    )
    @GetMapping("/list-paginated")
    public ResponseEntity<PageResponseDTO<TiposDocumentoContratacionListadoDTO>> listPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "nombre") String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.fromString(sortDirection), resolveSortColumn(sortBy))
        );
        return ResponseEntity.ok(service.listDocumentTypesPaginated(pageable, searchTerm));
    }

    @Operation(
        summary = "Guarda tipos de documentos",
        description = "Registra los tipos de documentos para la contratación"
    )
    @PostMapping("/save")
    public ResponseEntity<Void> save(@RequestBody TiposDocumentoContratacionFormularioDTO dto) {
        service.saveDocumentType(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza tipos de documentos",
        description = "Actualiza los tipos de documentos configurados para la contratación"
    )
    @PutMapping("/update/{id}")
    public ResponseEntity<Void> update(@PathVariable Long id, @RequestBody TiposDocumentoContratacionFormularioDTO dto) {
        service.updateDocumentType(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina tipos de documentos",
        description = "Elimina un tipo de documento registrado para la contratación"
    )
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteDocumentType(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina varios tipos de documentos",
        description = "Elimina uno o varios tipos de documentos registrados para la contratación"
    )
    @PostMapping("/delete-bulk")
    public ResponseEntity<Void> deleteBulk(@RequestBody EliminacionMasivaDTO dto) {
        service.deleteBulkDocumentTypes(dto.ids());
        return ResponseEntity.ok().build();
    }

}
