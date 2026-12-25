package co.edu.unipamplona.ciadti.rvd.mapper;

import java.sql.Clob;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import org.mapstruct.Mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionDocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ResolucionDocenteCargaProjection;

@Mapper(componentModel = "spring")
public interface ResolucionDocenteCargaMapper {

    ObjectMapper JSON = new ObjectMapper();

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
                projection.getIdDocumentoContrato(),
                projection.getIdDocumentoVinculacion(),
                extraerNumeroResolucion(readClob(projection.getData()))
        );
    }

    private static String extraerNumeroResolucion(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }

        try {
            JsonNode resolucion = JSON.readTree(json).path("resolucion");
            JsonNode numero = resolucion.path("numero");

            if (numero.isMissingNode() || numero.isNull()) {
                return null;
            }

            return numero.asText().isBlank() ? null : numero.asText().trim();
        } catch (Exception ex) {
            return null;
        }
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

    public static String readClob(Clob clob) {
        if (clob == null) {
            return null;
        }
        try {
            long length = clob.length();
            if (length == 0) {
                return "";
            }
            int size = length > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) length;
            return clob.getSubString(1, size);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo leer DCCD_DATA.", ex);
        }
    }
}