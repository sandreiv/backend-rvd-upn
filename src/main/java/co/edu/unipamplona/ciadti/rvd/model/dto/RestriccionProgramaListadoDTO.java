package co.edu.unipamplona.ciadti.rvd.model.dto;

public record RestriccionProgramaListadoDTO(
        Long id,
        Long idCoordinacion,
        String coordinacion,
        Long idProgramaCoordinacion,
        Long idPrograma,
        String codigoPrograma,
        String programa,
        Long idPersonaCoordinacion,
        Long idPersonaGeneral,
        String persona,
        String documentoIdentidad,
        String estado) {
}
