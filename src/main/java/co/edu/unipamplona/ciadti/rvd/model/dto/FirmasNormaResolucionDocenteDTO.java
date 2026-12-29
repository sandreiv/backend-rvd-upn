/**
 * Aplicación: rvd
 * Archivo: FirmasNormaResolucionDocenteDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 28/12/2026
 * Modificaciones:
 * 28/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record FirmasNormaResolucionDocenteDTO(
    String rol,
    String nombre,
    String funcion,
    String rutaArchivo
) {}