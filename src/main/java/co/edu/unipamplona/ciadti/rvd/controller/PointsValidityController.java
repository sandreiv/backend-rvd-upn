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
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosVigenciaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosVigenciaListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.PuntosVigenciaAdministracionService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping(
    "/configuration/administration/points-validity"
)
public class PointsValidityController {

    private final PuntosVigenciaAdministracionService
            service;

    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "anio" -> "PUVI_ANIO";
            case "valorPunto" -> "PUVI_VALORPUNTO";
            default -> "PUVI_ANIO";
        };
    }

    @Operation(
        summary = "Lista puntos por vigencia"
    )
    @GetMapping("/list")
    public ResponseEntity<List<PuntosVigenciaListadoDTO>>
            list() {

        return ResponseEntity.ok(
                service.listPointsValidity()
        );
    }

    @Operation(
        summary = "Lista puntos por vigencia mediante paginación"
    )
    @GetMapping("/list-paginated")
    public ResponseEntity<PageResponseDTO<PuntosVigenciaListadoDTO>> listPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "valorPunto") String sortBy,
        @RequestParam(defaultValue = "DESC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.fromString(sortDirection), resolveSortColumn(sortBy))
        );
        return ResponseEntity.ok(service.listPointsValidityPaginated(pageable, searchTerm));
    }

    @Operation(
        summary = "Guarda puntos por vigencia"
    )
    @PostMapping("/save")
    public ResponseEntity<Void> save(
            @RequestBody
            PuntosVigenciaFormularioDTO dto
    ) {

        service.savePointsValidity(dto);

        return ResponseEntity
                .ok()
                .build();
    }

    @Operation(
        summary = "Actualiza puntos por vigencia"
    )
    @PutMapping("/update/{id}")
    public ResponseEntity<Void> update(
            @PathVariable Long id,
            @RequestBody
            PuntosVigenciaFormularioDTO dto
    ) {

        service.updatePointsValidity(
                id,
                dto
        );

        return ResponseEntity
                .ok()
                .build();
    }

    @Operation(
        summary = "Elimina puntos por vigencia"
    )
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        service.deletePointsValidity(id);

        return ResponseEntity
                .ok()
                .build();
    }

    @Operation(
        summary = "Elimina varios puntos por vigencia"
    )
    @PostMapping("/delete-bulk")
    public ResponseEntity<Void> deleteBulk(
            @RequestBody
            EliminacionMasivaDTO dto
    ) {

        service.deleteBulkPointsValidity(
                dto.ids()
        );

        return ResponseEntity
                .ok()
                .build();
    }
}