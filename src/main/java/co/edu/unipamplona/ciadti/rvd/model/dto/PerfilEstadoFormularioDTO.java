package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record PerfilEstadoFormularioDTO(

        List<Long> estadosIds,

        List<Long> estadosSiguientesIds

) {
}