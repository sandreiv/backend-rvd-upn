/**
 * Aplicación: rvd
 * Archivo: HorasTipoActividadProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: Leonel Perez
 * Fecha de creación: 24/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.math.BigDecimal;

public interface HorasTipoActividadProjection {

    Long getIdTipoActividad();

    BigDecimal getHoras();
}
