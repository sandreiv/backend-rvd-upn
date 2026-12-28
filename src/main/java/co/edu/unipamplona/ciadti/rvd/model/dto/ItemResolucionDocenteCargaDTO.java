/**
 * Aplicación: rvd
 * Archivo: ItemResolucionDocenteCargaDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 28/12/2026
 * Modificaciones:
 * 28/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.time.LocalDate;

public record ItemResolucionDocenteCargaDTO(
    Long idDocumentoContrato,
    Long idDocumentoVinculacion,
    String numeroResolucion,
    LocalDate fechaExpedicion,
    LocalDate fechaInicio,
    LocalDate fechaFin
) {}