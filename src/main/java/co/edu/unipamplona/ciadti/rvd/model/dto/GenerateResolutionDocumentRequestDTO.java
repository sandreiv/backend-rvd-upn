/**
 * Aplicación: rvd
 * Archivo: GenerateResolutionDocumentRequestDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/12/2026
 * Modificaciones:
 * 30/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record GenerateResolutionDocumentRequestDTO(
    GenerarNormaFormularioDTO norma,
    CambioEstadoCargaMasivoFormularioDTO cambioEstado
) {}