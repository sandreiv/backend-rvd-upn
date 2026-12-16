package co.edu.unipamplona.ciadti.rvd.model.dto;

public record ProgramaDTO(
    Long id,
    String codigo,
    String nombre,
    CentroCostoDTO centroCosto
) {
    public ProgramaDTO(Long id, String nombre, CentroCostoDTO centroCosto) {
        this(id, null, nombre, centroCosto);
    }
}
