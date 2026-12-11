package co.edu.unipamplona.ciadti.rvd.model.dto;

public record CruceHorarioDTO(
        String dia,
        String horarioNuevo,
        String materiaNueva,
        String grupoNuevo,
        String horarioExistente,
        String materiaExistente,
        String grupoExistente,
        String mensaje) {
}
