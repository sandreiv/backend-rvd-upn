package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;
import java.util.Map;

public record PublicActivitiesDTO(

        List<ActividadHorasResumenDTO> actividades,

        List<TipoActividadListadoDTO> tiposActividades,

        List<RestriccionActividadListadoDTO> restricciones,

        List<DetalleCargaDocenteDTO> detalles,

        List<PersonaProyectoDTO> proyectos,

        Map<Long, Long> proyectosPorDetalle,

        String minimoHoras,

        String maximoHoras,

        String tipoHoras

) {}