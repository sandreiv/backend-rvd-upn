package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.Date;

public record PublicHiringRecordDTO(

        Long idCargaDocente,
        Long idConvocatoria,
        Long idTipoVinculacionConvocatoria,
        Long idTipoVinculacion,
        Long idCoordinacion,
        Long idUnidadRegional,
        Long idEstado,

        String convocatoria,
        String unidadRegional,
        String coordinacion,
        String tipoVinculacion,

        Date fechaInicio,
        Date fechaFin,
        String estadoCategorizacion,
        String nombreEstado,
        String ordenEstado,
        String ultimoComentario,

        boolean puedeGestionar

) {}