package co.edu.unipamplona.ciadti.rvd.model.dto;

public record PermisoDTO(

        Long idEstadoSiguiente,

        Long idEstadoOrigen,

        Long idEstadoDestino,

        String nombreEstadoDestino

) {
}