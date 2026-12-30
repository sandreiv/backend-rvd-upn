/**
 * Aplicación: rvd
 * Archivo: CoordinacionResumenVerificacionProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: Leonel Perez
 * Fecha de creación: 23/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.math.BigDecimal;

public interface CoordinacionResumenVerificacionProjection {
    Long getIdCoordinacion();

    Long getIdConvocatoria();

    BigDecimal getDocentesPendientes();

    BigDecimal getTotalDocentes();

    BigDecimal getTotalHoras();

    BigDecimal getTotalCarga();
}
