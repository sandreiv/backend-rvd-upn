/**
 * Aplicación: rvd
 * Archivo: MateriaParticularResumenDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 21/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record MateriaParticularResumenDTO(
    Long id,
    String codigoMateria,
    String nombreMateria,
    Long idPrograma,
    String codigoPrograma,
    String nombrePrograma,
    String tipoMateria,
    String tipoMateriaDescripcion
) {}
