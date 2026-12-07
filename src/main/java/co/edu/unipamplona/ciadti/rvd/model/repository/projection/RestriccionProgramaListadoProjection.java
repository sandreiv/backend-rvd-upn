package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

public interface RestriccionProgramaListadoProjection {

    Long getId();

    Long getIdCoordinacion();

    String getCoordinacion();

    Long getIdProgramaCoordinacion();

    Long getIdPrograma();

    String getPrograma();

    Long getIdPersonaCoordinacion();

    Long getIdPersonaGeneral();

    String getPersona();

    String getDocumentoIdentidad();

    String getEstado();
}
