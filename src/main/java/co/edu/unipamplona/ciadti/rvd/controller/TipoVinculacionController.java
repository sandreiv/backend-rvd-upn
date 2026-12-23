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

import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ClasificacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DedicacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoHorasDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoContratoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FormaPagoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.TipoVinculacionService;

import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/configuration/administration/linkage-types")
public class TipoVinculacionController {

    private final TipoVinculacionService tipoVinculacionService;

    // Con alias en la columna porque el ordenado usa projection
    private String resolveSortColumn(String sortBy) {
        return switch (sortBy) {
            case "id" -> "TIVI_ID";
            case "clasificacionDocente" -> "CLDO_ID";
            case "dedicacionDocente" -> "DEDO_ID";
            case "tipoContrato" -> "TIVI_TIPOCONTRATO";
            case "formaPago" -> "TIVI_FORMAPAGO";
            case "tipoHoras" -> "TIVI_TIPOHORAS";
            case "esPlanta" -> "TIVI_ESPLANTA";
            case "esMedioTiempo" -> "TIVI_ESMEDIOTIEMPO";
            default -> "CLDO_ID";
        };
    }


    /*
     * LISTAR TIPOS DE VINCULACION
     */

    @Operation(summary = "Lista los tipos de vinculación registrados")
    @GetMapping({"", "/list"})
    public ResponseEntity<List<TipoVinculacionDTO>> listLinkageTypes() {

        return ResponseEntity.ok(
                tipoVinculacionService.listActive()
        );
    }

    @Operation(summary = "Lista los tipos de vinculación registrados mediante paginación")
    @GetMapping("/list-paginated")
    public ResponseEntity<PageResponseDTO<TipoVinculacionDTO>> listLinkageTypesPaginated(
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
        return ResponseEntity.ok(tipoVinculacionService.listActivePaginated(pageable, searchTerm));
    }


    /*
     * CONSULTAR POR ID
     */

    @Operation(summary = "Consulta un tipo de vinculación por ID")
    @GetMapping("/{id}")
    public ResponseEntity<TipoVinculacionDTO> getLinkageType(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                tipoVinculacionService.getById(id)
        );
    }


    /*
     * CREAR TIPO DE VINCULACION
     */

    @Operation(summary = "Crea un nuevo tipo de vinculación")
    @PostMapping
    public ResponseEntity<TipoVinculacionDTO> createLinkageType(
            @RequestBody TipoVinculacionDTO dto
    ) {

        TipoVinculacionDTO created =
                tipoVinculacionService.create(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(created);
    }


    /*
     * ACTUALIZAR TIPO DE VINCULACION
     */

    @Operation(summary = "Actualiza un tipo de vinculación")
    @PutMapping("/{id}")
    public ResponseEntity<TipoVinculacionDTO> updateLinkageType(
            @PathVariable Long id,
            @RequestBody TipoVinculacionDTO dto
    ) {

        return ResponseEntity.ok(
                tipoVinculacionService.update(id, dto)
        );
    }


    /*
     * ELIMINAR TIPO DE VINCULACION
     */

    @Operation(summary = "Elimina un tipo de vinculación")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLinkageType(
            @PathVariable Long id
    ) {

        tipoVinculacionService.delete(id);

        return ResponseEntity.noContent().build();
    }


    /*
     * ELIMINAR VARIOS TIPOS DE VINCULACION
     */

    @Operation(summary = "Elimina varios tipos de vinculación")
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteLinkageTypes(
            @RequestBody List<Long> ids
    ) {

        tipoVinculacionService.deleteBatch(ids);

        return ResponseEntity.noContent().build();
    }


    /*
     * CATALOGO DE CLASIFICACIONES DOCENTES
     */

    @Operation(summary = "Lista las clasificaciones docentes")
    @GetMapping("/classifications")
    public ResponseEntity<List<ClasificacionDocenteDTO>>
            listClassifications() {

        return ResponseEntity.ok(
                tipoVinculacionService.listClasificacionesDocente()
        );
    }


    /*
     * CATALOGO DE DEDICACIONES DOCENTES
     */

    @Operation(summary = "Lista las dedicaciones docentes")
    @GetMapping("/dedications")
    public ResponseEntity<List<DedicacionDocenteDTO>>
            listDedications() {

        return ResponseEntity.ok(
                tipoVinculacionService.listDedicacionesDocente()
        );
    }


    /*
     * CATALOGO DE TIPOS DE HORAS
     */

    @Operation(summary = "Lista los tipos de horas permitidos")
    @GetMapping("/hour-types")
    public ResponseEntity<List<TipoHorasDTO>> listHourTypes() {

        return ResponseEntity.ok(
                tipoVinculacionService.listTiposHoras()
        );
    }


    /*
     * CATALOGO DE TIPOS DE CONTRATO
     */

    @Operation(summary = "Lista los tipos de contrato permitidos")
    @GetMapping("/contract-types")
    public ResponseEntity<List<TipoContratoDTO>>
            listContractTypes() {

        return ResponseEntity.ok(
                tipoVinculacionService.listTiposContrato()
        );
    }


    /*
     * CATALOGO DE FORMAS DE PAGO
     */

    @Operation(summary = "Lista las formas de pago permitidas")
    @GetMapping("/payment-types")
    public ResponseEntity<List<FormaPagoDTO>>
            listPaymentTypes() {

        return ResponseEntity.ok(
                tipoVinculacionService.listFormasPago()
        );
    }

}