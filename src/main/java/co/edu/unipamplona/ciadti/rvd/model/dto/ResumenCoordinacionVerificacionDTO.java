/**
 * Aplicación: rvd
 * Archivo: ResumenCoordinacionVerificacionDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: Leonel Perez
 * Fecha de creación: 23/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;

public record ResumenCoordinacionVerificacionDTO(
        long docentesPendientes,
        long totalDocentes,
        BigDecimal totalHoras,
        BigDecimal totalCarga
) {
    public static final ResumenCoordinacionVerificacionDTO VACIO = new ResumenCoordinacionVerificacionDTO(0L, 0L, BigDecimal.ZERO, BigDecimal.ZERO);
}
