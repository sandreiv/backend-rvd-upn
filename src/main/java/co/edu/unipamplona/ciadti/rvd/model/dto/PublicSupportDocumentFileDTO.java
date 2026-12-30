package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonProperty;

import co.edu.unipamplona.ciadti.rvd.model.enums.EstadoDocumentoEnum;

public record PublicSupportDocumentFileDTO(

        String id,
        String nombre,
        String extension,
        Long tamano,
        String estado,
        Date fechaCambio,
        String observacion

) {

    @JsonProperty("nombreEstado")
    public String nombreEstado() {
        return EstadoDocumentoEnum
                .desdeCodigo(estado)
                .getNombre();
    }

    @JsonProperty("pendiente")
    public boolean pendiente() {
        return EstadoDocumentoEnum.desdeCodigo(estado)
                == EstadoDocumentoEnum.EN_REVISION;
    }

    @JsonProperty("aprobado")
    public boolean aprobado() {
        return EstadoDocumentoEnum.desdeCodigo(estado)
                == EstadoDocumentoEnum.APROBADO;
    }

    @JsonProperty("rechazado")
    public boolean rechazado() {
        return EstadoDocumentoEnum.desdeCodigo(estado)
                == EstadoDocumentoEnum.RECHAZADO;
    }
}