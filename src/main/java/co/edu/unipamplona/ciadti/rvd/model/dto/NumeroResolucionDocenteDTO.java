/**
 * Aplicación: rvd
 * Archivo: NumeroResolucionDocenteDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 26/12/2026
 * Modificaciones:
 * 26/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record NumeroResolucionDocenteDTO(
    Long idCargaDocente,
    String numeroResolucion
) {}