package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.sql.Clob;

public interface DetalleCargaHorarioResumenProjection {

    String getHoras();

    Long getIdGrupo();

    Clob getData();

    String getComponenteTipoActividad();

    String getAplicaProyectosTipoActividad();
}
