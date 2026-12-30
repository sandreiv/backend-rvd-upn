package co.edu.unipamplona.ciadti.rvd.model.enums;

public enum EstadoDocumentoEnum {

    EN_REVISION(null, "En revisión"),
    APROBADO("1", "Aprobado"),
    RECHAZADO("2", "Rechazado");

    private final String codigo;
    private final String nombre;

    EstadoDocumentoEnum(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public static EstadoDocumentoEnum desdeCodigo(String codigo) {

        if (codigo == null) {
            return EN_REVISION;
        }

        for (EstadoDocumentoEnum estado : values()) {
            if (codigo.trim().equals(estado.getCodigo())) {
                return estado;
            }
        }

        throw new IllegalArgumentException(
            "Estado documental desconocido: " + codigo
        );
    }
}