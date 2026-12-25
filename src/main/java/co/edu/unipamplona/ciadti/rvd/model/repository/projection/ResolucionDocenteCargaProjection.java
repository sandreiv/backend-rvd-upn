package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.sql.Clob;

public interface ResolucionDocenteCargaProjection extends DocenteCargaProjection {

    Long getIdDocumentoContrato();

    Long getIdDocumentoVinculacion();

    Clob getData();
}