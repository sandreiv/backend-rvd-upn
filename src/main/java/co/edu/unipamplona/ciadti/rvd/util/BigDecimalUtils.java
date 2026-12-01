/**
 * Aplicación: rvd
 * Archivo: BigDecimalUtils.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.util
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Creación inicial. Conversores numéricos para totales de carga.
 */
package co.edu.unipamplona.ciadti.rvd.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class BigDecimalUtils {

    private static final int ESCALA_MONETARIA = 2;

    private BigDecimalUtils() {
    }

    public static Long toLong(BigDecimal value) {
        return value == null ? 0L : value.longValue();
    }

    public static BigDecimal money(BigDecimal value) {
        return (value == null ? BigDecimal.ZERO : value).setScale(ESCALA_MONETARIA, RoundingMode.HALF_UP);
    }
}
