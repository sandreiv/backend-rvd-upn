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
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;


import co.edu.unipamplona.ciadti.rvd.model.dto.CodigoPerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilEstadoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilPersonaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilPersonaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PermisoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProcesoPerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.PerfilService;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/configuration/administration/profiles")
public class PerfilController {

    private final PerfilService perfilService;

    // Con alias en la columna porque el ordenado usa projection
    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "nombre" -> "PERF_NOMBRE";
            case "codigo" -> "PERF_CODIGO";
            case "descripcion" -> "PERF_DESCRIPCION";
            default -> "PERF_NOMBRE";
        };
    }

    @Operation(
            summary = "Lista todos los perfiles",
            description = "Obtiene los perfiles registrados "
                    + "en el sistema"
    )
    @GetMapping({"", "/list"})
    public ResponseEntity<List<PerfilDTO>> listProfiles() {

        return ResponseEntity.ok(
                perfilService.listProfiles()
        );
    }

    @Operation(
            summary = "Lista todos los perfiles mediante paginación",
            description = "Obtiene los perfiles registrados en el sistema mediante paginación"
    )
    @GetMapping("/list-paginated")
    public ResponseEntity<PageResponseDTO<PerfilDTO>> listProfilesPaginated(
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
        return ResponseEntity.ok(perfilService.listProfilesPaginated(pageable, searchTerm));
    }

    @Operation(
            summary = "Lista los procesos disponibles para perfiles de proceso",
            description = "Obtiene el catálogo controlado de procesos definidos en el backend"
    )
    @GetMapping("/processes")
    public ResponseEntity<List<ProcesoPerfilDTO>> listAvailableProcesses() {
        return ResponseEntity.ok(perfilService.listAvailableProcesses());
    }

    @Operation(
            summary = "Lista los códigos de perfil disponibles",
            description = "Obtiene el catálogo controlado de códigos de perfil definidos en el backend"
    )
    @GetMapping("/codes")
    public ResponseEntity<List<CodigoPerfilDTO>> listAvailableCodes() {
        return ResponseEntity.ok(perfilService.listAvailableCodes());
    }

    @Operation(
            summary = "Obtiene un perfil por ID"
    )
    @GetMapping("/{id}")
    public ResponseEntity<PerfilDTO> getProfileById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                perfilService.getProfileById(id)
        );
    }

    @Operation(
            summary = "Crea un nuevo perfil"
    )
    @PostMapping
    public ResponseEntity<Void> saveProfile(
            @RequestBody PerfilFormularioDTO dto
    ) {

        perfilService.saveProfile(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .build();
    }

    @Operation(
            summary = "Actualiza un perfil"
    )
    @PutMapping("/{id}")
    public ResponseEntity<Void> updateProfile(
            @PathVariable Long id,
            @RequestBody PerfilFormularioDTO dto
    ) {

        perfilService.updateProfile(id, dto);

        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Elimina un perfil"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(
            @PathVariable Long id
    ) {

        perfilService.deleteProfile(id);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Elimina varios perfiles"
    )
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteProfiles(
            @RequestBody List<Long> ids
    ) {

        perfilService.deleteProfiles(ids);

        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Lista los estados asociados al perfil",
            description = "Obtiene los estados relacionados "
                    + "con el perfil seleccionado"
    )
    @GetMapping("/{id}/states")
    public ResponseEntity<List<EstadoDTO>> listProfileStates(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                perfilService.listProfileStates(id)
        );
    }

    @Operation(
            summary = "Guarda los estados asociados al perfil",
            description = "Actualiza las relaciones entre "
                    + "el perfil y los estados seleccionados"
    )
    @PutMapping("/{id}/states")
    public ResponseEntity<Void> saveProfileStates(
            @PathVariable Long id,
            @RequestBody PerfilEstadoFormularioDTO dto
    ) {

        perfilService.saveProfileStates(id, dto);

        return ResponseEntity.ok().build();
    }

    @Operation(

            summary = "Busca personas para asociar a perfiles",

            description = "Permite buscar personas institucionales "
                    + "por documento de identidad o nombre"

    )
    @GetMapping("/persons/search")
    public ResponseEntity<List<PerfilPersonaDTO>> searchPersons(

            @RequestParam(
                    name = "term",
                    required = false
            ) String term

    ) {

        return ResponseEntity.ok(

                perfilService.searchPersons(term)

        );
    }

    @Operation(

            summary = "Lista las personas asociadas al perfil"

    )
    @GetMapping("/{id}/persons")
    public ResponseEntity<List<PerfilPersonaDTO>> listProfilePersons(

            @PathVariable Long id

    ) {

        return ResponseEntity.ok(

                perfilService.listProfilePersons(id)

        );
    }

    @Operation(

            summary = "Guarda las personas asociadas al perfil",

            description = "Actualiza las relaciones entre "
                    + "el perfil y las personas seleccionadas"

    )
    @PutMapping("/{id}/persons")
    public ResponseEntity<Void> saveProfilePersons(

            @PathVariable Long id,

            @RequestBody PerfilPersonaFormularioDTO dto

    ) {

        perfilService.saveProfilePersons(

                id,

                dto

        );

        return ResponseEntity.ok().build();
    }


    @Operation(

                summary = "Lista las transiciones disponibles",

                description = "Obtiene los estados siguientes "
                        + "disponibles para configurar permisos"

        )
        @GetMapping("/transitions")
        public ResponseEntity<List<PermisoDTO>> listAvailableTransitions() {

        return ResponseEntity.ok(

                perfilService.listAvailableTransitions()

        );
   }


   @Operation(

                summary = "Lista los permisos asociados al perfil",

                description = "Obtiene las transiciones autorizadas "
                        + "para el perfil seleccionado"

        )
        @GetMapping("/{id}/permissions")
        public ResponseEntity<List<PermisoDTO>> listProfilePermissions(

                @PathVariable Long id

        ) {

        return ResponseEntity.ok(

                perfilService.listProfilePermissions(id)

        );
   }

}