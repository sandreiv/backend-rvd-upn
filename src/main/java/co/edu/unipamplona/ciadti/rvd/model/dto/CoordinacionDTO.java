package co.edu.unipamplona.ciadti.rvd.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

public record CoordinacionDTO(
    Long id,
    Long idCoordinacionPadre,
    UnidadDTO unidadRegional,
    UnidadDTO unidadArea,
    UnidadDTO unidadAreaPadre,
    String esAcademica,
    ConvocatoriaListadoDTO convocatoria,
    @JsonInclude(JsonInclude.Include.NON_NULL)
    ResumenCoordinacionVerificacionDTO resumenVerificacion
) {
    public CoordinacionDTO withResumenVerificacion(ResumenCoordinacionVerificacionDTO resumen) {
        return new CoordinacionDTO(
                id,
                idCoordinacionPadre,
                unidadRegional,
                unidadArea,
                unidadAreaPadre,
                esAcademica,
                convocatoria,
                resumen);
    }
}
