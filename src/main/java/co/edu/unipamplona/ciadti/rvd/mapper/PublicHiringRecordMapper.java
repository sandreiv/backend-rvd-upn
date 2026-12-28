package co.edu.unipamplona.ciadti.rvd.mapper;

import org.mapstruct.Mapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.PublicHiringRecordDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PublicHiringRecordProjection;

@Mapper(componentModel = "spring")
public interface PublicHiringRecordMapper {

    default PublicHiringRecordDTO toDto(
            PublicHiringRecordProjection projection,
            boolean puedeGestionar,
            boolean puedeAceptar,
            boolean puedeRechazar
    ) {

        if (projection == null) {
            return null;
        }

        return new PublicHiringRecordDTO(
                projection.getIdCargaDocente(),
                projection.getIdConvocatoria(),
                projection.getIdTipoVinculacionConvocatoria(),
                projection.getIdTipoVinculacion(),
                projection.getIdCoordinacion(),
                projection.getIdUnidadRegional(),
                projection.getIdEstado(),

                projection.getConvocatoria(),
                projection.getUnidadRegional(),
                projection.getCoordinacion(),
                projection.getTipoVinculacion(),

                projection.getFechaInicio(),
                projection.getFechaFin(),

                projection.getEstadoCategorizacion(),
                projection.getNombreEstado(),

                puedeGestionar,
                puedeAceptar,
                puedeRechazar
        );
    }
}