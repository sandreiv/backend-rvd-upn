/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaCatalogoDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record PuntosCategoriaCatalogoDTO(
    List<CatalogoAdministracionDTO> niveles,
    List<CatalogoAdministracionDTO> categorias
) {}
