/**
 * Aplicación: rvd
 * Archivo: TipoVinculacionConDocentesDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Creación inicial. Tipo de vinculación con docentes anidados.
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record TipoVinculacionConDocentesDTO(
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
        List<DocenteCargaDTO> docentes
) {}
