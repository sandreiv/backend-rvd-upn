/**
 * Aplicación: rvd
 * Archivo: CoordinationManagementController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 25/11/2026
 * Modificaciones:
 * 25/11/2026 - Andrés Hernández - Creación inicial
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

import co.edu.unipamplona.ciadti.rvd.model.dto.AsociacionCoordinacionCatalogosDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProgramaCoordinacionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProgramaCoordinacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CatalogoAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoAsignadoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoAsignadoListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionAdministracionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionAdministracionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EliminacionMasivaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaCoordinacionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaCoordinacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionProgramaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionProgramaListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.AdministracionService;
import co.edu.unipamplona.ciadti.rvd.model.service.CoordinacionAdministracionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@RestController
@RequestMapping("/configuration/administration/coordination-management")
public class CoordinationManagementController {

    private final AdministracionService administracionService;
    private final CoordinacionAdministracionService coordinacionAdministracionService;

    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "unidadRegional" -> "unidadRegional";
            case "unidad" -> "unidad";
            case "esAcademica" -> "esAcademica";
            default -> "unidad";
        };
    }

    @Operation  (
        summary = "Obtiene catálogos para asociación de coordinaciones",
        description = "Lista coordinaciones, programas y centros de costo para el formulario de administración"
    )
    @GetMapping("/coordination-associations/catalogs")
    public ResponseEntity<AsociacionCoordinacionCatalogosDTO> getCoordinationAssociationCatalogs() {
        return ResponseEntity.ok(administracionService.getAssociationCatalogs());
    }

    @Operation(
        summary = "Lista asociaciones de coordinaciones",
        description = "Lista las asociaciones de coordinación con programa y centro de costo"
    )
    @GetMapping("/coordination-associations/list")
    public ResponseEntity<List<ProgramaCoordinacionListadoDTO>> listCoordinationAssociations() {
        return ResponseEntity.ok(administracionService.listCoordinationAssociations());
    }

    @Operation(
        summary = "Guarda una asociación de coordinación",
        description = "Crea una asociación de coordinación con programa y centro de costo"
    )
    @PostMapping("/coordination-associations/save")
    public ResponseEntity<Void> saveCoordinationAssociation(@RequestBody ProgramaCoordinacionFormularioDTO dto) {
        administracionService.saveCoordinationAssociation(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza una asociación de coordinación",
        description = "Actualiza la asociación de coordinación seleccionada"
    )
    @PutMapping("/coordination-associations/update/{id}")
    public ResponseEntity<Void> updateCoordinationAssociation(@PathVariable Long id, @RequestBody ProgramaCoordinacionFormularioDTO dto) {
        administracionService.updateCoordinationAssociation(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina una asociación de coordinación",
        description = "Elimina la asociación de coordinación seleccionada"
    )
    @DeleteMapping("/coordination-associations/delete/{id}")
    public ResponseEntity<Void> deleteCoordinationAssociation(@PathVariable Long id) {
        administracionService.deleteCoordinationAssociation(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina asociaciones de coordinación",
        description = "Elimina varias asociaciones de coordinación seleccionadas"
    )
    @PostMapping("/coordination-associations/delete-bulk")
    public ResponseEntity<Void> deleteBulkCoordinationAssociations(@RequestBody EliminacionMasivaDTO dto) {
        administracionService.deleteBulkCoordinationAssociations(dto.ids());
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Lista centros de costo asignados",
        description = "Lista las asignaciones de centro de costo por coordinación"
    )
    @GetMapping("/cost-centers/list")
    public ResponseEntity<List<CentroCostoAsignadoListadoDTO>> listCostCenterAssignments() {
        return ResponseEntity.ok(administracionService.listCostCenterAssignments());
    }

    @Operation(
        summary = "Guarda centro de costo asignado",
        description = "Crea una asignación entre coordinación y centro de costo"
    )
    @PostMapping("/cost-centers/save")
    public ResponseEntity<Void> saveCostCenterAssignment(@RequestBody CentroCostoAsignadoFormularioDTO dto) {
        administracionService.saveCostCenterAssignment(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza centro de costo asignado",
        description = "Actualiza una asignación entre coordinación y centro de costo"
    )
    @PutMapping("/cost-centers/update/{id}")
    public ResponseEntity<Void> updateCostCenterAssignment(@PathVariable Long id, @RequestBody CentroCostoAsignadoFormularioDTO dto) {
        administracionService.updateCostCenterAssignment(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina centro de costo asignado",
        description = "Elimina una asignación entre coordinación y centro de costo"
    )
    @DeleteMapping("/cost-centers/delete/{id}")
    public ResponseEntity<Void> deleteCostCenterAssignment(@PathVariable Long id) {
        administracionService.deleteCostCenterAssignment(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina centros de costo asignados",
        description = "Elimina varias asignaciones entre coordinación y centro de costo"
    )
    @PostMapping("/cost-centers/delete-bulk")
    public ResponseEntity<Void> deleteBulkCostCenterAssignments(@RequestBody EliminacionMasivaDTO dto) {
        administracionService.deleteBulkCostCenterAssignments(dto.ids());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/people/list")
    public ResponseEntity<List<PersonaCoordinacionListadoDTO>> listPeopleCoordinations() {
        return ResponseEntity.ok(administracionService.listPeopleCoordinations());
    }

    @PostMapping("/people/save")
    public ResponseEntity<Void> savePeopleCoordination(@RequestBody PersonaCoordinacionFormularioDTO dto) {
        administracionService.savePeopleCoordination(dto);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/people/update/{id}")
    public ResponseEntity<Void> updatePeopleCoordination(@PathVariable Long id, @RequestBody PersonaCoordinacionFormularioDTO dto) {
        administracionService.updatePeopleCoordination(id, dto);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/people/delete/{id}")
    public ResponseEntity<Void> deletePeopleCoordination(@PathVariable Long id) {
        administracionService.deletePeopleCoordination(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/people/delete-bulk")
    public ResponseEntity<Void> deleteBulkPeopleCoordinations(@RequestBody EliminacionMasivaDTO dto) {
        administracionService.deleteBulkPeopleCoordinations(dto.ids());
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Lista restricciones de programas",
        description = "Lista las restricciones de acceso por programa y persona dentro de cada coordinación"
    )
    @GetMapping("/program-restrictions/list")
    public ResponseEntity<List<RestriccionProgramaListadoDTO>> listProgramRestrictions() {
        return ResponseEntity.ok(administracionService.listProgramRestrictions());
    }

    @Operation(
        summary = "Guarda restricciones de programas",
        description = "Crea una o varias restricciones de acceso para un programa de una coordinación"
    )
    @PostMapping("/program-restrictions/save")
    public ResponseEntity<Void> saveProgramRestriction(@RequestBody RestriccionProgramaFormularioDTO dto) {
        administracionService.saveProgramRestriction(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza una restricción de programa",
        description = "Actualiza la relación programa-persona y su estado"
    )
    @PutMapping("/program-restrictions/update/{id}")
    public ResponseEntity<Void> updateProgramRestriction(
            @PathVariable Long id,
            @RequestBody RestriccionProgramaFormularioDTO dto) {
        administracionService.updateProgramRestriction(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina una restricción de programa",
        description = "Elimina la restricción de programa seleccionada"
    )
    @DeleteMapping("/program-restrictions/delete/{id}")
    public ResponseEntity<Void> deleteProgramRestriction(@PathVariable Long id) {
        administracionService.deleteProgramRestriction(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina restricciones de programas",
        description = "Elimina varias restricciones de programas seleccionadas"
    )
    @PostMapping("/program-restrictions/delete-bulk")
    public ResponseEntity<Void> deleteBulkProgramRestrictions(@RequestBody EliminacionMasivaDTO dto) {
        administracionService.deleteBulkProgramRestrictions(dto.ids());
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Busca unidades",
        description = "Busca unidades por nombre o código para el formulario de coordinaciones"
    )
    @GetMapping("/coordinations/units/search")
    public ResponseEntity<List<CatalogoAdministracionDTO>> searchUnits(@RequestParam (required = false) String term) {
        return ResponseEntity.ok(coordinacionAdministracionService.searchUnits(term));
    }

    @Operation(
        summary = "Lista coordinaciones padre",
        description = "Lista únicamente coordinaciones con COOR_IDPADRE NULL"
    )
    @GetMapping("/coordinations/parents/list")
    public ResponseEntity<List<CoordinacionAdministracionListadoDTO>> listParentCoordinations() {
        return ResponseEntity.ok(coordinacionAdministracionService.listParentCoordinations());
    }

    @Operation(
        summary = "Lista coordinaciones padre mediante paginación",
        description = "Lista únicamente coordinaciones con COOR_IDPADRE NULL mediante paginación"
    )
    @GetMapping("/coordinations/parents/list-paginated")
    public ResponseEntity<PageResponseDTO<CoordinacionAdministracionListadoDTO>> listParentCoordinationsPaginated(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "unidad") String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.fromString(sortDirection), resolveSortColumn(sortBy))
        );
        return ResponseEntity.ok(coordinacionAdministracionService.listParentCoordinationsPaginated(pageable, searchTerm));
    }

    @Operation(
        summary = "Lista coordinaciones hijas",
        description = "Lista las coordinaciones hijas de la coordinación padre seleccionada"
    )
    @GetMapping("/coordinations/{idPadre}/children/list")
    public ResponseEntity<List<CoordinacionAdministracionListadoDTO>> listChildCoordinations(
            @PathVariable Long idPadre) {
        return ResponseEntity.ok(coordinacionAdministracionService.listChildCoordinations(idPadre));
    }

    @Operation(
        summary = "Lista coordinaciones hijas mediante paginación",
        description = "Lista las coordinaciones hijas de la coordinación padre seleccionada mediante paginación"
    )
    @GetMapping("/coordinations/{idPadre}/children/list-paginated")
    public ResponseEntity<PageResponseDTO<CoordinacionAdministracionListadoDTO>> listChildCoordinationsPaginated(
        @PathVariable Long idPadre,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size,
        @RequestParam(defaultValue = "unidad") String sortBy,
        @RequestParam(defaultValue = "ASC") String sortDirection,
        @RequestParam(required = false) String searchTerm
    ) {
        Pageable pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Direction.fromString(sortDirection), resolveSortColumn(sortBy))
        );
        return ResponseEntity.ok(coordinacionAdministracionService.listChildCoordinationsPaginated(idPadre, pageable, searchTerm));
    }

    @Operation(
        summary = "Guarda coordinación padre",
        description = "Crea una coordinación padre con COOR_IDPADRE NULL"
    )
    @PostMapping("/coordinations/parents/save")
    public ResponseEntity<Void> saveParentCoordination(
            @RequestBody CoordinacionAdministracionFormularioDTO dto) {
        coordinacionAdministracionService.saveParentCoordination(dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Guarda coordinación hija",
        description = "Crea una coordinación hija asociada a la coordinación padre seleccionada"
    )
    @PostMapping("/coordinations/{idPadre}/children/save")
    public ResponseEntity<Void> saveChildCoordination(
            @PathVariable Long idPadre,
            @RequestBody CoordinacionAdministracionFormularioDTO dto) {
        coordinacionAdministracionService.saveChildCoordination(idPadre, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Actualiza coordinación",
        description = "Actualiza una coordinación sin cambiar su COOR_IDPADRE"
    )
    @PutMapping("/coordinations/update/{id}")
    public ResponseEntity<Void> updateCoordination(
            @PathVariable Long id,
            @RequestBody CoordinacionAdministracionFormularioDTO dto) {
        coordinacionAdministracionService.updateCoordination(id, dto);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina coordinación",
        description = "Elimina una coordinación si no tiene coordinaciones hijas asociadas"
    )
    @DeleteMapping("/coordinations/delete/{id}")
    public ResponseEntity<Void> deleteCoordination(@PathVariable Long id) {
        coordinacionAdministracionService.deleteCoordination(id);
        return ResponseEntity.ok().build();
    }

    @Operation(
        summary = "Elimina coordinaciones",
        description = "Elimina varias coordinaciones seleccionadas"
    )
    @PostMapping("/coordinations/delete-bulk")
    public ResponseEntity<Void> deleteBulkCoordinations(@RequestBody EliminacionMasivaDTO dto) {
        coordinacionAdministracionService.deleteBulkCoordinations(dto.ids());
        return ResponseEntity.ok().build();
    }
}