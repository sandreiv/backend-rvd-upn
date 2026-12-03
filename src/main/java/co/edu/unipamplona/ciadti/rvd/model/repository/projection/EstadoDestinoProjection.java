/**
 * Aplicación: rvd
 * Archivo: EstadoDestinoProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 03/12/2026
 * Modificaciones:
 * 03/12/2026 - Estados destino permitidos para el perfil de la persona en sesión.
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

public interface EstadoDestinoProjection {

    Long getId();

    String getNombre();

    String getDescripcion();

    String getTipo();

    String getOrden();
}
