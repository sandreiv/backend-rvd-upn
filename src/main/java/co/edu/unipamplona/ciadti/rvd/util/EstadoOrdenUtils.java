/**
 * Aplicación: rvd
 * Archivo: EstadoOrdenUtils.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.util
 * Autor: Leonel Perez
 * Fecha de creación: 29/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.util;

/**
 * Utilidad para interpretar la dirección de una transición de estado
 * a partir de RVDIES.ESTADOS.ESTA_ORDEN (Opción 1: destino &lt; origen = retroceso/devolución).
 */
public final class EstadoOrdenUtils {

    private EstadoOrdenUtils() {
    }

    public static boolean esRetroceso(String ordenActual, String ordenDestino) {
        Integer actual = parseOrden(ordenActual);
        Integer destino = parseOrden(ordenDestino);
        return actual != null && destino != null && destino < actual;
    }

    public static boolean esAvance(String ordenActual, String ordenDestino) {
        Integer actual = parseOrden(ordenActual);
        Integer destino = parseOrden(ordenDestino);
        return actual != null && destino != null && destino > actual;
    }

    public static Integer parseOrden(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(value.trim());
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}
