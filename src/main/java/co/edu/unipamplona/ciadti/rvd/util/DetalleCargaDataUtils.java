package co.edu.unipamplona.ciadti.rvd.util;

import java.sql.Clob;
import java.sql.SQLException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public final class DetalleCargaDataUtils {

    public static final String KEY_IDS_CLASE_SEMANAL = "idsClaseSemanal";
    public static final String KEY_CRUCE_PERMITIDO = "crucePermitido";
    public static final String KEY_ID_PENSUM = "idPensum";

    private static final ObjectMapper JSON = new ObjectMapper();

    private DetalleCargaDataUtils() {
    }

    // Lee el arreglo idsClaseSemanal del JSON guardado en DECD_DATA (materias compartidas).
    public static List<Long> extractIdsClaseSemanal(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }
        try {
            JsonNode nodos = JSON.readTree(json).get(KEY_IDS_CLASE_SEMANAL);
            if (nodos == null || !nodos.isArray()) {
                return List.of();
            }
            Set<Long> ids = new LinkedHashSet<>();
            for (JsonNode nodo : nodos) {
                Long parsed = parseLongNode(nodo);
                if (parsed != null) {
                    ids.add(parsed);
                }
            }
            return List.copyOf(ids);
        } catch (Exception ex) {
            return List.of();
        }
    }

    public static boolean isCrucePermitido(String json) {
        if (json == null || json.isBlank()) {
            return false;
        }
        try {
            JsonNode nodo = JSON.readTree(json).get(KEY_CRUCE_PERMITIDO);
            return nodo != null && nodo.asBoolean(false);
        } catch (Exception ex) {
            return false;
        }
    }

    public static Long extractIdPensum(String json) {
        if (json == null || json.isBlank()) {
            return null;
        }
        try {
            return parseLongNode(JSON.readTree(json).get(KEY_ID_PENSUM));
        } catch (Exception ex) {
            return null;
        }
    }

    public static List<Long> extractIdsClaseSemanal(Clob clob) {
        return extractIdsClaseSemanal(readClob(clob));
    }

    public static String readClob(Clob clob) {
        if (clob == null) {
            return null;
        }
        try {
            long length = clob.length();
            if (length == 0) {
                return "";
            }
            int size = length > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) length;
            return clob.getSubString(1, size);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo leer DECD_DATA.", ex);
        }
    }

    private static Long parseLongNode(JsonNode nodo) {
        if (nodo == null || nodo.isNull()) {
            return null;
        }
        if (nodo.isNumber()) {
            return nodo.longValue();
        }
        if (nodo.isTextual() && !nodo.asText().isBlank()) {
            try {
                return Long.valueOf(nodo.asText().trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
