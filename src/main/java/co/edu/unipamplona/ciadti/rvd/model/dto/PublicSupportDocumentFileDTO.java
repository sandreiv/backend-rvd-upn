package co.edu.unipamplona.ciadti.rvd.model.dto;

public record PublicSupportDocumentFileDTO(

        String id,
        String nombre,
        String extension,
        Long tamano,
        String estado

) {
}