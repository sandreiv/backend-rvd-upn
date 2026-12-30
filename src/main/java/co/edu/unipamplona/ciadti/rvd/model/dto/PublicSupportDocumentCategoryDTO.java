package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record PublicSupportDocumentCategoryDTO(

        String codigo,
        String nombre,
        boolean obligatorio,
        List<PublicSupportDocumentFileDTO> archivos

) {
}