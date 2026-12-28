/**
 * Aplicación: rvd
 * Archivo: ResolucionCatalogosDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 25/12/2026
 * Modificaciones:
 * 25/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record ResolucionCatalogosDTO(
    List<CatalogoAdministracionDTO> tipos,
    List<CatalogoAdministracionDTO> entidades
) {}