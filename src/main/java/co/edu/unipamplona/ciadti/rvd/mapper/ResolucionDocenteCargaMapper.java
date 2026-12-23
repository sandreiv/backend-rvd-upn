package co.edu.unipamplona.ciadti.rvd.mapper;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.mapstruct.Mapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionDocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ResolucionDocenteCargaProjection;

@Mapper(componentModel = "spring")
public interface ResolucionDocenteCargaMapper {

    default List<ResolucionDocenteCargaDTO> toDtoList(List<ResolucionDocenteCargaProjection> projections) {
        if (projections == null || projections.isEmpty()) {
            return List.of();
        }

        return projections.stream()
                .map(this::toDto)
                .toList();
    }

    default ResolucionDocenteCargaDTO toDto(ResolucionDocenteCargaProjection projection) {

        return new ResolucionDocenteCargaDTO(
                projection.getIdPersonaGeneral(),
                projection.getDocumentoIdentidad(),
                projection.getNombreCompleto(),
                projection.getIdCargaDocente(),
                projection.getIdTipoVinculacionConvocatoria(),
                projection.getIdCategoriaCatedratico(),
                projection.getCategoriaCatedratico(),
                projection.getIdCategoriaEscalafon(),
                projection.getCategoriaEscalafon(),
                projection.getIdCoordinacion(),
                projection.getNombreCoordinacion(),
                projection.getIdEstado(),
                toEstadoCarga(projection),
                toLocalDate(projection.getCargaFechaInicio()),
                toLocalDate(projection.getCargaFechaFin()),
                projection.getValorContrato(),
                projection.getValorPrestaciones(),
                projection.getAsignacionSalarial(),
                projection.getTotalContrato(),
                projection.getHoras(),
                projection.getValorHora(),
                projection.getPuntos(),
                projection.getValorPunto(),
                projection.getSemanas(),
                projection.getOnceMeses(),
                projection.getTieneActividades(),
                projection.getIdsCoordinacionesDetalle(),
                projection.getNumeroResolucion()
        );
    }

    private static EstadoCargaDTO toEstadoCarga(ResolucionDocenteCargaProjection projection) {
        if (projection.getIdEstado() == null) {
            return null;
        }
        return new EstadoCargaDTO(
                projection.getIdEstado(),
                projection.getNombreEstado(),
                projection.getDescripcionEstado(),
                projection.getOrdenEstado(),
                projection.getTipoEstado());
    }

    private static LocalDate toLocalDate(Date fecha) {
        if (fecha == null) {
            return null;
        }
        if (fecha instanceof java.sql.Date fechaSql) {
            return fechaSql.toLocalDate();
        }
        return new java.sql.Date(fecha.getTime()).toLocalDate();
    }
}