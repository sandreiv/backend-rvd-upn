/**
 * Aplicación: rvd
 * Archivo: CentroCostoResumenDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 03/08/2026
 * Modificaciones:
 * 03/08/2026 - Sebastian Jaimes - Creación inicial
 * 28/12/2026 - Andrés Hernández - Inclusión del código
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;

public record CentroCostoResumenDTO(
    Long idCentroCosto,
    String codigo,
    String nombre,
    Long numeroActividades,
    BigDecimal totalHoras,
    BigDecimal porcentaje,
    BigDecimal valorAsignado
) {}
