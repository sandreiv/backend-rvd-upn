/**
 * Aplicación: rvd
 * Archivo: CargaBloqueHorasProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 23/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.math.BigDecimal;

public interface CargaBloqueHorasProjection {

    Long getIdCargaDocente();

    Long getIdTipoActividadRaiz();

    String getNombreTipoActividadRaiz();

    BigDecimal getHoras();
}
