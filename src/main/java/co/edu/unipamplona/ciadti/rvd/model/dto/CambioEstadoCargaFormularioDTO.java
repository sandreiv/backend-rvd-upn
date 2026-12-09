/**
 * Aplicación: rvd
 * Archivo: CambioEstadoCargaFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/11/2026
 * Modificaciones:
 * 30/11/2026 - Creación inicial
 * 30/11/2026 - Solo carga y estado actual. El destino se calcula.
 * 30/11/2026 - El front envía el estado destino elegido entre las salidas.
 * 04/12/2026 - Comentario opcional del cambio de estado.
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record CambioEstadoCargaFormularioDTO(
    Long idCargaDocente,
    Long idEstado,
    Long idEstadoDestino,
    String comentario
) {}
