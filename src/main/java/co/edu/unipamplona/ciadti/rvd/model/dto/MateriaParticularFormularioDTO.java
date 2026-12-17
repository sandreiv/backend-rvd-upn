package co.edu.unipamplona.ciadti.rvd.model.dto;

import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;

public record MateriaParticularFormularioDTO(

        String codigoMateria,

        Long idPrograma,

        TipoMateriaEnum tipoMateria,

        Long docentesXgrupo

) {
}