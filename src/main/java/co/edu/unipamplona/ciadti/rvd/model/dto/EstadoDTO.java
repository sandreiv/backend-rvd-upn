package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record EstadoDTO(

        Long id,

        String nombre,

        String descripcion,

        String tipo,

        String orden,

        List<EstadoSiguienteDTO> estadosSiguientes

) {

    public EstadoDTO(

            Long id,

            String nombre,

            String descripcion,

            String tipo,

            String orden

    ) {

        this(
                id,
                nombre,
                descripcion,
                tipo,
                orden,
                List.of()
        );
    }

}