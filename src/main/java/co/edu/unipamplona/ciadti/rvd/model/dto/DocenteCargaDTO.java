/**
 * Aplicación: rvd
 * Archivo: DocenteCargaDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 09/11/2026
 * Modificaciones:
 * 09/11/2026 - Creación inicial
 * 09/11/2026 - Estado de la carga como objeto de RVDIES.ESTADOS.
 * 30/11/2026 - Se incluye ESTA_ID de RVDIES.CARGADOCENTE como idEstado.
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

public record DocenteCargaDTO(
        Long idPersonaGeneral,
        String documentoIdentidad,
        String nombreCompleto,
        Long idCargaDocente,
        Long idTipoVinculacionConvocatoria,
        Long idCategoriaCatedratico,
        String categoriaCatedratico,
        Long idCategoriaEscalafon,
        String categoriaEscalafon,
        Long idCoordinacion,
        String nombreCoordinacion,
        Long idEstado,
        EstadoCargaDTO estadoCarga,
        LocalDate cargaFechaInicio,
        LocalDate cargaFechaFin,
        BigDecimal valorContrato,
        BigDecimal valorPrestaciones,
        BigDecimal asignacionSalarial,
        BigDecimal totalContrato,
        String horas,
        BigDecimal valorHora,
        String puntos,
        BigDecimal valorPunto,
        String semanas,
        String onceMeses,
        Integer tieneActividades,
        String idsCoordinacionesDetalle,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        BigDecimal horasAsignadas,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        String ultimoComentario,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        List<ActividadBloqueHorasDTO> horasPorBloque,
        @JsonInclude(JsonInclude.Include.NON_NULL)
        List<EstadoDTO> estadosSiguientes
) {

    public DocenteCargaDTO withVerificacionResumen(
            BigDecimal horasAsignadas,
            String ultimoComentario,
            List<ActividadBloqueHorasDTO> horasPorBloque,
            List<EstadoDTO> estadosSiguientes) {
        return new DocenteCargaDTO(
                idPersonaGeneral,
                documentoIdentidad,
                nombreCompleto,
                idCargaDocente,
                idTipoVinculacionConvocatoria,
                idCategoriaCatedratico,
                categoriaCatedratico,
                idCategoriaEscalafon,
                categoriaEscalafon,
                idCoordinacion,
                nombreCoordinacion,
                idEstado,
                estadoCarga,
                cargaFechaInicio,
                cargaFechaFin,
                valorContrato,
                valorPrestaciones,
                asignacionSalarial,
                totalContrato,
                horas,
                valorHora,
                puntos,
                valorPunto,
                semanas,
                onceMeses,
                tieneActividades,
                idsCoordinacionesDetalle,
                horasAsignadas,
                ultimoComentario,
                horasPorBloque,
                estadosSiguientes);
    }
}
