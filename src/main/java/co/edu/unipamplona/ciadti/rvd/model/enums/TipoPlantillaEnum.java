/**
 * Aplicación: rvd
 * Archivo: TipoPlantillaEnum.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.enums
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 28/12/2026
 * Modificaciones:
 * 28/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.enums;

import java.util.Arrays;

public enum TipoPlantillaEnum {

    SELECCION_MERITOS_CATEDRA(
        "seleccion-meritos-catedra",
        "Catedrático"
    ),
    SELECCION_MERITOS_OCASIONAL(
        "seleccion-meritos-ocasional",
        "Ocasional"
    ),
    PARAGRAFO_UNICO_CATEDRA(
        "paragrafo-unico-catedra",
        "Catedrático"
    ),
    PARAGRAFO_UNICO_OCASIONAL(
        "paragrafo-unico-ocasional",
        "Ocasional"
    ),
    MASIVO_CATEDRA(
        "masivo-catedra",
        "Catedrático"
    ),
    MASIVO_OCASIONAL(
        "masivo-ocasional",
        "Ocasional"
    ),
    COORDINADOR_OCASIONAL(
        "coordinador-ocasional",
        "Ocasional"
    ),
    ASPU_CATEDRA(
        "aspu-catedra",
        "Catedrático"
    ),
    ASPU_OCASIONAL(
        "aspu-ocasional",
        "Ocasional"
    ),
    CIUP_OCASIONAL(
        "continua-ciup-oca",
        "Ocasional"
    );

    private final String value;
    private final String tipoVinculacion;

    TipoPlantillaEnum(String value, String tipoVinculacion) {
        this.value = value;
        this.tipoVinculacion = tipoVinculacion;
    }

    public String getValue() {
        return value;
    }

    public String getTipoVinculacion() {
        return tipoVinculacion;
    }

    public static TipoPlantillaEnum fromValue(String value) {
        return Arrays.stream(values())
            .filter(tipo -> tipo.value.equals(value))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException(
                "Tipo de plantilla no válido: " + value
            ));
    }
}