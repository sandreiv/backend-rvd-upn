package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

import java.util.Date;

public interface PublicHiringRecordProjection {

    Long getIdCargaDocente();

    Long getIdConvocatoria();

    Long getIdTipoVinculacionConvocatoria();

    Long getIdTipoVinculacion();

    Long getIdCoordinacion();

    Long getIdUnidadRegional();

    Long getIdEstado();

    String getConvocatoria();

    String getUnidadRegional();

    String getCoordinacion();

    String getTipoVinculacion();

    Date getFechaInicio();

    Date getFechaFin();

    String getEstadoCategorizacion();

    String getNombreEstado();

    String getOrdenEstado();

    String getUltimoComentario();
}