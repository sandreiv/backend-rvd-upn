package co.edu.unipamplona.ciadti.rvd.model.dto;

public record EscalafonDTO(
    Long id,
    Long idCategoriaCatedratico,
    Long idCategoriaEscalafon,
    Long idModalidadContratacion,
    Long idPersonaGeneral,
    String puntos
) {}
