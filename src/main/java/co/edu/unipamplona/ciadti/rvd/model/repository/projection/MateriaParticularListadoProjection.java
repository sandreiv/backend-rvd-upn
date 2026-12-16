package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

public interface MateriaParticularListadoProjection {

    Long getId();

    Long getCodigoMateria();

    String getNombreMateria();

    Long getIdPrograma();

    String getNombrePrograma();

    String getTipoMateria();

    Long getDocentesXgrupo();
}
