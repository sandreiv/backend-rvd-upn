/**
 * Aplicación: rvd
 * Archivo: CargaHorasTipoActividadProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: Leonel Perez
 * Fecha de creación: 24/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.math.BigDecimal;

public interface CargaHorasTipoActividadProjection {

    Long getIdCargaDocente();

    Long getIdTipoActividad();

    BigDecimal getHoras();
}
