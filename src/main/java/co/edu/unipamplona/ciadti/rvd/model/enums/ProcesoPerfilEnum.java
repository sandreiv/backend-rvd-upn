/**
 * Aplicación: rvd
 * Archivo: ProcesoPerfilEnum.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.enums
 * Autor: Leonel Perez
 * Fecha de creación: 28/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.enums;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public enum ProcesoPerfilEnum {

    CARGUE_DOCUMENTOS_ACEPTACION_PT("CDAPTXD", "Cargue de documentos y aceptación de plan de trabajo");

    public static final String SEPARADOR_PROCESOS = ",";

    private final String codigo;
    private final String descripcion;

    ProcesoPerfilEnum(String codigo, String descripcion) {
        this.codigo = codigo;
        this.descripcion = descripcion;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public static Optional<ProcesoPerfilEnum> findByCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        String normalized = codigo.trim();
        return Arrays.stream(values())
                .filter(item -> item.codigo.equalsIgnoreCase(normalized))
                .findFirst();
    }

    public static List<String> parseCodigos(String rawProcesos) {
        if (rawProcesos == null || rawProcesos.isBlank()) {
            return List.of();
        }
        Set<String> codigos = new LinkedHashSet<>();
        for (String token : rawProcesos.split(SEPARADOR_PROCESOS)) {
            String cleaned = token.trim();
            if (!cleaned.isEmpty()) {
                codigos.add(cleaned.toUpperCase());
            }
        }
        return List.copyOf(codigos);
    }
}
