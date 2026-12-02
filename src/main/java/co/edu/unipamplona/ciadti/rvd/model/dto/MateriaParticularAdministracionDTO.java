package co.edu.unipamplona.ciadti.rvd.model.dto;

import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;

public record MateriaParticularAdministracionDTO(

        Long id,

        Long codigoMateria,

        String nombreMateria,

        Long idPrograma,

        String nombrePrograma,

        TipoMateriaEnum tipoMateria,

        String descripcionTipoMateria,

        Long docentesXgrupo

) {
}