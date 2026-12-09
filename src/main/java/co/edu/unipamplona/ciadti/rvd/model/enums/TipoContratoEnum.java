package co.edu.unipamplona.ciadti.rvd.model.enums;

import lombok.Getter;

@Getter
public enum TipoContratoEnum {

    CONTRATO("Contrato"),

    NORMA("Norma");

    private final String descripcion;

    TipoContratoEnum(String descripcion) {
        this.descripcion = descripcion;
    }
}