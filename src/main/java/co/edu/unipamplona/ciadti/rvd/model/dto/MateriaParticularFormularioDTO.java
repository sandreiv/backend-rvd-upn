package co.edu.unipamplona.ciadti.rvd.model.dto;

import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;

public record MateriaParticularFormularioDTO(

        Long codigoMateria,

        Long idPrograma,

        TipoMateriaEnum tipoMateria,

        Long docentesXgrupo

) {
}