/**
 * Aplicación: rvd
 * Archivo: PlantillaResolucionEnum.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.enums
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/12/2026
 * Modificaciones:
 * 30/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.enums;

import java.util.Arrays;

public enum PlantillaResolucionEnum {

    SELECCION_MERITOS_CATEDRA(
        "seleccion-meritos-catedra",
        "resoluciones/seleccion-meritos-catedra"
    ),
    SELECCION_MERITOS_OCASIONAL(
        "seleccion-meritos-ocasional",
        "resoluciones/seleccion-meritos-ocasional"
    ),
    PARAGRAFO_UNICO_CATEDRA(
        "paragrafo-unico-catedra",
        "resoluciones/paragrafo-unico-cat-oca"
    ),
    PARAGRAFO_UNICO_OCASIONAL(
        "paragrafo-unico-ocasional",
        "resoluciones/paragrafo-unico-cat-oca"
    ),
    MASIVO_CATEDRA(
        "masivo-catedra",
        "resoluciones/masivo-catedra"
    ),
    MASIVO_OCASIONAL(
        "masivo-ocasional",
        "resoluciones/masivo-ocasional"
    ),
    COORDINADOR_OCASIONAL(
        "coordinador-ocasional",
        "resoluciones/coordinador-ocasional"
    ),
    ASPU_CATEDRA(
        "aspu-catedra",
        "resoluciones/aspu-catedra"
    ),
    ASPU_OCASIONAL(
        "aspu-ocasional",
        "resoluciones/aspu-ocasional"
    ),
    CIUP_OCASIONAL(
        "continua-ciup-oca",
        "resoluciones/ciup-ocasional"
    );

    private final String value;
    private final String templatePath;

    PlantillaResolucionEnum(String value, String templatePath) {
        this.value = value;
        this.templatePath = templatePath;
    }

    public String getValue() {
        return value;
    }

    public String getTemplatePath() {
        return templatePath;
    }

    public static PlantillaResolucionEnum fromValue(String value) {
        return Arrays.stream(values())
            .filter(tipo -> tipo.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Plantilla de resolución no válida: " + value
            ));
    }
}