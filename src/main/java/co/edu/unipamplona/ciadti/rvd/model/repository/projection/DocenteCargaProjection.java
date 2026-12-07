/**
 * Aplicación: rvd
 * Archivo: DocenteCargaProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 09/11/2026
 * Modificaciones:
 * 09/11/2026 - Creación inicial
 * 09/11/2026 - Datos de RVDIES.ESTADOS en el listado.
 * 30/11/2026 - Se incluye ESTA_ID de RVDIES.CARGADOCENTE.
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.math.BigDecimal;
import java.util.Date;

public interface DocenteCargaProjection {

    Long getIdPersonaGeneral();

    String getDocumentoIdentidad();

    String getNombreCompleto();

    Long getIdCargaDocente();

    Long getIdTipoVinculacionConvocatoria();

    Long getIdCategoriaCatedratico();

    String getCategoriaCatedratico();

    Long getIdCategoriaEscalafon();

    String getCategoriaEscalafon();

    Long getIdCoordinacion();

    String getNombreCoordinacion();

    Long getIdEstadoCarga();

    Long getIdEstado();

    String getNombreEstado();

    String getDescripcionEstado();

    String getOrdenEstado();

    String getTipoEstado();

    Date getCargaFechaInicio();

    Date getCargaFechaFin();

    BigDecimal getValorContrato();

    BigDecimal getValorPrestaciones();

    BigDecimal getAsignacionSalarial();

    BigDecimal getTotalContrato();

    String getHoras();

    BigDecimal getValorHora();

    String getPuntos();

    BigDecimal getValorPunto();

    String getSemanas();

    String getOnceMeses();

    Integer getTieneActividades();

    String getIdsCoordinacionesDetalle();
}
