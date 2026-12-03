/**
 * Aplicación: rvd
 * Archivo: ComentarioCargaDocenteDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Comentario tomado de RVDIES.ESTADOCARGA.ESCA_COMENTARIO.
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.time.LocalDateTime;

public record ComentarioCargaDocenteDTO(
    Long idEstadoCarga,
    String comentario,
    LocalDateTime fecha
) {}
