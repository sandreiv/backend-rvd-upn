package co.edu.unipamplona.ciadti.rvd.controller.publicView;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.unipamplona.ciadti.rvd.config.security.docente.DocenteSecurity;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicHiringRecordDTO;
import co.edu.unipamplona.ciadti.rvd.model.service.CargaService;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/public/work-plan")
public class PublicWorkPlanController {

    private final CargaService cargaService;

    @Operation(
            summary = "Lista las contrataciones del docente autenticado",
            description = """
                    Consulta las contrataciones correspondientes
                    al docente autenticado mediante la sesión pública,
                    teniendo en cuenta los estados y permisos
                    configurados para el perfil DOCENTE.
                    """
    )
    @GetMapping("/hiring-records")
    public ResponseEntity<List<PublicHiringRecordDTO>> listHiringRecords() {

        Long idPersonaGeneral =
                DocenteSecurity.requireIdPersonaGeneral();

        List<PublicHiringRecordDTO> records =
                cargaService.findPublicHiringRecords(
                        idPersonaGeneral
                );

        return ResponseEntity.ok(records);
    }
}