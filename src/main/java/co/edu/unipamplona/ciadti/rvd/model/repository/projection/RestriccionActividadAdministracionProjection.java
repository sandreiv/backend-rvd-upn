/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadAdministracionProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Juan Diego Florez Vera - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

/**
 * Proyección del listado de RVDIES.RESTRICCIONACTIVIDADES con los nombres
 * del tipo de vinculación y de la actividad ya resueltos.
 */
public interface RestriccionActividadAdministracionProjection {

    Long getId();

    Long getIdTipoVinculacion();

    String getTipoVinculacion();

    Long getIdTipoActividad();

    String getTipoActividad();
}
