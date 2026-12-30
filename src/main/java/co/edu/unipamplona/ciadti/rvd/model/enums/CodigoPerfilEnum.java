/**
 * Aplicación: rvd
 * Archivo: CodigoPerfilEnum.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.enums
 * Autor: Leonel Perez
 * Fecha de creación: 29/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.enums;

import java.util.Arrays;
import java.util.Optional;

public enum CodigoPerfilEnum {

    DIRECTOR("DIRECTOR", "Director de departamento — Gestión de carga docente"),
    DECANO("DECANO", "Decano — Verificación de cargas de facultad"),
    VICEACADEMICA("VICEACADEMICA", "Vicerrectoría Académica — Verificación de cargas"),
    DOCENTE("DOCENTE", "Docente — Cargue de documentos y aceptación de plan de trabajo"),
    TH("TH", "Talento Humano — Verificación de documentos de contratación"),
    RECTORIA("RECTORIA", "Rectoría — Aprobación final de cargas docentes"),
    RESOLUCIONES("RESOLUCIONES", "Administración de resoluciones");

    private final String codigo;
    private final String descripcion;

    CodigoPerfilEnum(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static Optional<CodigoPerfilEnum> findByCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        String normalized = codigo.trim();
        return Arrays.stream(values())
                .filter(item -> item.codigo.equalsIgnoreCase(normalized))
                .findFirst();
    }
}
