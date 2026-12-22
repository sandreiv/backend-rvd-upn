package co.edu.unipamplona.ciadti.rvd.model.dto;

public record GrupoDTO(
    Long id,
    String nombre,
    Long capacidad,
    PeriodoUniversidadDTO periodo,
    UnidadDTO unidadRegional
) {
    public GrupoDTO(Long id, String nombre, Long capacidad, PeriodoUniversidadDTO periodo) {
        this(id, nombre, capacidad, periodo, null);
    }
}
