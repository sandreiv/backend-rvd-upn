package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record PublicSupportDocumentsDTO(

        Integer version,
        List<PublicSupportDocumentCategoryDTO> categorias

) {
}