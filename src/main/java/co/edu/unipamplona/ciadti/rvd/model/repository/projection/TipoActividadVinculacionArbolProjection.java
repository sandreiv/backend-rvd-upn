/**
 * Aplicación: rvd
 * Archivo: TipoActividadVinculacionArbolProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/11/2026
 * Modificaciones:
 * 30/11/2026 - Juan Diego Florez Vera - Creación inicial: proyección del árbol de
 *              actividades (RVDIES.TIPOACTIVIDADES) para el selector jerárquico
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

public interface TipoActividadVinculacionArbolProjection {

    Long getId();

    Long getIdPadre();

    String getNombre();

    String getOrden();

    String getEstado();
}
