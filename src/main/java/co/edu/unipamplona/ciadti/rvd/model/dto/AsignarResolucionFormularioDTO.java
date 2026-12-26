/**
 * Aplicación: rvd
 * Archivo: AsignarResolucionFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 26/12/2026
 * Modificaciones:
 * 26/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.time.LocalDate;
import java.util.List;

public record AsignarResolucionFormularioDTO(
    LocalDate fechaExpedicion,
    LocalDate fechaInicio,
    LocalDate fechaFin,
    List<NumeroResolucionDocenteDTO> docentes
) {}
