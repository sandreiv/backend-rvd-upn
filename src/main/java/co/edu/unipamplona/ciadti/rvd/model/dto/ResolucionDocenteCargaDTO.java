package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ResolucionDocenteCargaDTO(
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
    Long idDocumentoContrato,
    Long idDocumentoVinculacion,
    String numeroResolucion
) {}