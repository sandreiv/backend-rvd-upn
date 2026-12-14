package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.util.Date;

public interface HorarioGrupoClaseProjection {

    Long getId();

    Long getIdGrupo();

    String getNombreGrupo();

    String getCodigoMateria();

    String getNombreMateria();

    Integer getDia();

    Date getFechaInicio();

    Date getFechaFinal();

    String getHoraInicio();

    String getHoraFinal();
}
