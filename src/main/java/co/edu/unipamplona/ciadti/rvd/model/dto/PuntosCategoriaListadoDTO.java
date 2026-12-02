/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaListadoDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record PuntosCategoriaListadoDTO(
    Long id,
    Long idNivelEducativo,
    String nivelEducativo,
    Long idCategoriaCatedratico,
    String categoriaCatedratico,
    String puntos,
    String valorPunto,
    String estado
) {}
