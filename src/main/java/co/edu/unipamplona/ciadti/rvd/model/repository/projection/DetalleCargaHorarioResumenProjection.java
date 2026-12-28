package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.sql.Clob;

public interface DetalleCargaHorarioResumenProjection {

    String getHoras();

    Long getIdTipoActividad();

    Long getIdPrograma();

    String getCodigoMateria();

    Long getIdGrupo();

    Clob getData();

    String getComponenteTipoActividad();

    String getAplicaProyectosTipoActividad();
}
