package co.edu.unipamplona.ciadti.rvd.mapper;

import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.ClasificacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DedicacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionesDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoVinculacionListaProjection;

@Mapper(componentModel = "spring")
public interface TipoVinculacionMapper {

    default TipoVinculacionListadoDTO toListadoDto(List<TipoVinculacionListaProjection> projections) {
        if (projections == null || projections.isEmpty()) {
            return new TipoVinculacionListadoDTO(List.of());
        }
        return new TipoVinculacionListadoDTO(projections.stream().map(this::toDto).toList());
    }

    default TipoVinculacionConDocentesListadoDTO toConDocentesListadoDto(
            List<TipoVinculacionListaProjection> projections,
            Map<Long, List<DocenteCargaDTO>> docentesPorTipo) {
        if (projections == null || projections.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }
        Map<Long, List<DocenteCargaDTO>> docentes =
                docentesPorTipo != null ? docentesPorTipo : Map.of();
        return new TipoVinculacionConDocentesListadoDTO(
                projections.stream()
                        .map(projection -> toConDocentesDto(projection, docentes))
                        .toList());
    }

    default TipoVinculacionesDTO toDto(TipoVinculacionListaProjection projection) {
        return new TipoVinculacionesDTO(
                projection.getId(),
                projection.getIdTipoVinculacionConvocatoria(),
                toClasificacionDocente(projection),
                toDedicacionDocente(projection),
                projection.getMinimo(),
                projection.getMaximo(),
                projection.getFormaPago(),
                projection.getTipoContrato(),
                projection.getEsPlanta(),
                projection.getEsMedioTiempo(),
                projection.getTipoHoras());
    }

    default TipoVinculacionConDocentesDTO toConDocentesDto(
            TipoVinculacionListaProjection projection,
            Map<Long, List<DocenteCargaDTO>> docentesPorTipo) {
        Long idTipoVinculacionConvocatoria = projection.getIdTipoVinculacionConvocatoria();
        List<DocenteCargaDTO> docentes = docentesPorTipo != null
                ? docentesPorTipo.getOrDefault(idTipoVinculacionConvocatoria, List.of())
                : List.of();
        return new TipoVinculacionConDocentesDTO(
                projection.getId(),
                idTipoVinculacionConvocatoria,
                toClasificacionDocente(projection),
                toDedicacionDocente(projection),
                projection.getMinimo(),
                projection.getMaximo(),
                projection.getFormaPago(),
                projection.getTipoContrato(),
                projection.getEsPlanta(),
                projection.getEsMedioTiempo(),
                projection.getTipoHoras(),
                docentes);
    }

    private static ClasificacionDocenteDTO toClasificacionDocente(TipoVinculacionListaProjection projection) {
        if (projection.getIdClasificacionDocente() == null) {
            return null;
        }
        return new ClasificacionDocenteDTO(
                projection.getIdClasificacionDocente(),
                projection.getDescripcionClasificacionDocente());
    }

    private static DedicacionDocenteDTO toDedicacionDocente(TipoVinculacionListaProjection projection) {
        if (projection.getIdDedicacionDocente() == null) {
            return null;
        }
        return new DedicacionDocenteDTO(
                projection.getIdDedicacionDocente(),
                projection.getDescripcionDedicacionDocente());
    }
}
