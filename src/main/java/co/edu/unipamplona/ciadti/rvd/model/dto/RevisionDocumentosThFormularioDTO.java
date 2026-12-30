/**
 * Aplicación: rvd
 * Archivo: RevisionDocumentosThFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: Leonel Perez
 * Fecha de creación: 29/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record RevisionDocumentosThFormularioDTO(
        Long idEstado,
        Long idEstadoDestino,
        List<Long> idsDocumentosAprobados,
        String comentario,
        List<ObservacionDocumento> observacionesDocumentos
) {

    public record ObservacionDocumento(
            Long idDocumento,
            String observacion
    ) {
    }
}
