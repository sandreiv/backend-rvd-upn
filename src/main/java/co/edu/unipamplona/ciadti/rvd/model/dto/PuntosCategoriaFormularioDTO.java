/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;

public record PuntosCategoriaFormularioDTO(
    Long idNivelEducativo,
    Long idCategoriaCatedratico,
    BigDecimal puntos,
    BigDecimal valorPunto,
    String estado
) {}
