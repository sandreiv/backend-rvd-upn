package co.edu.unipamplona.ciadti.rvd.mapper;

import java.util.List;
import java.util.Map;

import org.mapstruct.Mapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.ClasificacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DedicacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionDocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionConDocentesDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoVinculacionListaProjection;

@Mapper(componentModel = "spring")
public interface ResolucionTipoVinculacionMapper {

    default ResolucionTipoVinculacionListadoDTO toListadoDto(
            List<TipoVinculacionListaProjection> projections,
            Map<Long, List<ResolucionDocenteCargaDTO>> docentesPorTipo) {

        if (projections == null || projections.isEmpty()) {
            return new ResolucionTipoVinculacionListadoDTO(List.of());
        }

        Map<Long, List<ResolucionDocenteCargaDTO>> docentes =
                docentesPorTipo != null ? docentesPorTipo : Map.of();

        return new ResolucionTipoVinculacionListadoDTO(
                projections.stream()
                        .map(projection -> toConDocentesDto(projection, docentes))
                        .toList()
        );
    }

    default ResolucionTipoVinculacionConDocentesDTO toConDocentesDto(
            TipoVinculacionListaProjection projection,
            Map<Long, List<ResolucionDocenteCargaDTO>> docentesPorTipo) {

        Long idTipo = projection.getIdTipoVinculacionConvocatoria();

        List<ResolucionDocenteCargaDTO> docentes =
                docentesPorTipo.getOrDefault(idTipo, List.of());

        return new ResolucionTipoVinculacionConDocentesDTO(
                projection.getId(),
                idTipo,
                toClasificacionDocente(projection),
                toDedicacionDocente(projection),
                projection.getMinimo(),
                projection.getMaximo(),
                projection.getFormaPago(),
                projection.getTipoContrato(),
                projection.getEsPlanta(),
                projection.getEsMedioTiempo(),
                projection.getTipoHoras(),
                docentes
        );
    }

    private static ClasificacionDocenteDTO toClasificacionDocente(
            TipoVinculacionListaProjection projection) {

        if (projection.getIdClasificacionDocente() == null) {
            return null;
        }

        return new ClasificacionDocenteDTO(
                projection.getIdClasificacionDocente(),
                projection.getDescripcionClasificacionDocente()
        );
    }

    private static DedicacionDocenteDTO toDedicacionDocente(
            TipoVinculacionListaProjection projection) {

        if (projection.getIdDedicacionDocente() == null) {
            return null;
        }

        return new DedicacionDocenteDTO(
                projection.getIdDedicacionDocente(),
                projection.getDescripcionDedicacionDocente()
        );
    }
}