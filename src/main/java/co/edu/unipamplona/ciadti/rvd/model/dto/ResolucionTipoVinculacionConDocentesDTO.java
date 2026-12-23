package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record ResolucionTipoVinculacionConDocentesDTO(
    Long id,
    Long idTipoVinculacionConvocatoria,
    ClasificacionDocenteDTO clasificacionDocente,
    DedicacionDocenteDTO dedicacionDocente,
    String minimo,
    String maximo,
    String formaPago,
    String tipoContrato,
    Integer esPlanta,
    Integer esMedioTiempo,
    String tipoHoras,
    List<ResolucionDocenteCargaDTO> docentes
) {}