package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record RestriccionProgramaFormularioDTO(
        Long idProgramaCoordinacion,
        Long idPersonaCoordinacion,
        List<Long> idsPersonasCoordinacion,
        String estado) {
}
