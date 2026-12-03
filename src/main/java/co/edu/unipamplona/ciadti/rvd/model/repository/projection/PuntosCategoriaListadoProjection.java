/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaListadoProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

public interface PuntosCategoriaListadoProjection {
    
    Long getId();

    Long getIdNivelEducativo();

    String getNivelEducativo();

    Long getIdCategoriaCatedratico();

    String getCategoriaCatedratico();

    String getPuntos();

    String getValorPunto();

    String getEstado();
}
