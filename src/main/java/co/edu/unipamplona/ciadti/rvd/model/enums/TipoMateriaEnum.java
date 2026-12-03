package co.edu.unipamplona.ciadti.rvd.model.enums;

import lombok.Getter;

@Getter
public enum TipoMateriaEnum {

    TRABAJOGRADO("Trabajo de grado"),

    PRACTICAEDUCATIVA("Práctica educativa"),

    MATERIACOMPARTIDA("Materia compartida");

    private final String descripcion;

    TipoMateriaEnum(String descripcion) {
        this.descripcion = descripcion;
    }
}