package co.edu.unipamplona.ciadti.rvd.model.dto;

import org.springframework.core.io.Resource;

public record CargaDocumentoArchivoDescargaDTO(

        Resource resource,
        String nombre,
        String extension

) {
}