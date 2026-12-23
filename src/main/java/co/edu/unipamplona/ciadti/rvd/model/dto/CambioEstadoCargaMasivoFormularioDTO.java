/**
 * Aplicación: rvd
 * Archivo: CambioEstadoCargaMasivoFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 23/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record CambioEstadoCargaMasivoFormularioDTO(
        List<CambioEstadoCargaMasivoItemDTO> cargas,
        Long idEstadoDestino,
        String comentario
) {}
