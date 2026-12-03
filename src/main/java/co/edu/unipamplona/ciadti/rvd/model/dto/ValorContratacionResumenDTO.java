/**
 * Aplicación: rvd
 * Archivo: ValorContratacionResumenDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Totales tomados de RVDIES.CARGADOCENTE.
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;

public record ValorContratacionResumenDTO(
    BigDecimal valorPrestaciones,
    BigDecimal salario,
    BigDecimal totalContrato
) {}
