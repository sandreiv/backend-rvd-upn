package co.edu.unipamplona.ciadti.rvd.controller;

import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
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

import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularMateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoMateriaDTO;

import co.edu.unipamplona.ciadti.rvd.model.service.MateriaParticularService;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/configuration/administration/particular-subjects")
public class MateriaParticularController {

    private final MateriaParticularService materiaParticularService;

    // Con alias en la columna porque el ordenado usa projection
    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "id" -> "id";
            case "materia" -> "nombreMateria";
            case "programa" -> "nombrePrograma";
            case "tipoMateria" -> "tipoMateria";
            default -> "id";
        };
    }


    @Operation(
            summary = "Lista todas las materias particulares"
    )
    @GetMapping({"", "/list"})
    public ResponseEntity<List<MateriaParticularAdministracionDTO>>
            listSubjects() {

        return ResponseEntity.ok(

                materiaParticularService.listSubjects()

        );
    }

    @Operation(
            summary = "Lista todas las materias particulares mediante paginación"
    )
    @GetMapping("/list-paginated")
    public ResponseEntity<PageResponseDTO<MateriaParticularAdministracionDTO>> listSubjectsPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "id") String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.fromString(sortDirection), resolveSortColumn(sortBy))
        );
        return ResponseEntity.ok(materiaParticularService.listSubjectsPaginated(pageable, searchTerm));
    }


    @Operation(
            summary = "Obtiene una materia particular por ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<MateriaParticularAdministracionDTO>
            getSubjectById(

                    @PathVariable Long id

            ) {

        return ResponseEntity.ok(

                materiaParticularService.getSubjectById(id)

        );
    }


    @Operation(
            summary = "Crea una nueva materia particular"
    )
    @PostMapping
    public ResponseEntity<Void> saveSubject(

            @RequestBody MateriaParticularFormularioDTO dto

    ) {

        materiaParticularService.saveSubject(dto);

        return ResponseEntity

                .status(HttpStatus.CREATED)

                .build();
    }


    @Operation(
            summary = "Actualiza una materia particular"
    )
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateSubject(

            @PathVariable Long id,

            @RequestBody MateriaParticularFormularioDTO dto

    ) {

        materiaParticularService.updateSubject(

                id,

                dto

        );

        return ResponseEntity.ok().build();
    }


    @Operation(
            summary = "Elimina una materia particular"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(

            @PathVariable Long id

    ) {

        materiaParticularService.deleteSubject(id);

        return ResponseEntity.noContent().build();
    }


    @Operation(
            summary = "Elimina varias materias particulares"
    )
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteSubjects(

            @RequestBody List<Long> ids

    ) {

        materiaParticularService.deleteSubjects(ids);

        return ResponseEntity.noContent().build();
    }


    @Operation(
            summary = "Lista los tipos de materia disponibles"
    )
    @GetMapping("/types")
    public ResponseEntity<List<TipoMateriaDTO>>
            listSubjectTypes() {

        return ResponseEntity.ok(

                materiaParticularService.listSubjectTypes()

        );
    }


    @Operation(
            summary = "Busca programas académicos"
    )
    @GetMapping("/programs")
    public ResponseEntity<List<MateriaParticularProgramaDTO>>
            searchPrograms(

                    @RequestParam(
                            defaultValue = ""
                    ) String term

            ) {

        return ResponseEntity.ok(

                materiaParticularService.searchPrograms(term)

        );
    }


    @Operation(
                summary = "Busca materias académicas"
        )
        @GetMapping("/subjects")
        public ResponseEntity<List<MateriaParticularMateriaDTO>>
                searchSubjects(

                        @RequestParam(required = false)
                        Long idPrograma,

                        @RequestParam(defaultValue = "")
                        String term

                ) {

        return ResponseEntity.ok(

                materiaParticularService.searchSubjects(

                        idPrograma,

                        term

                )

        );
   }

}