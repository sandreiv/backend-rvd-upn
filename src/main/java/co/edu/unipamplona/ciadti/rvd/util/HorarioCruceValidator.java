package co.edu.unipamplona.ciadti.rvd.util;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

import co.edu.unipamplona.ciadti.rvd.model.dto.CruceHorarioDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.HorarioGrupoClaseProjection;

public final class HorarioCruceValidator {

    private static final Locale LOCALE_ES_CO = Locale.forLanguageTag("es-CO");
    private static final int MIN_DAY_OF_WEEK = DayOfWeek.MONDAY.getValue();
    private static final int MAX_DAY_OF_WEEK = DayOfWeek.SUNDAY.getValue();
    private static final int MIN_HOUR = 0;
    private static final int MAX_HOUR = 24;
    private static final int MIN_MINUTE = 0;
    private static final int MAX_MINUTE = 59;
    private static final int MINUTES_PER_HOUR = 60;
    private static final int MIN_COMPACT_HOUR_DIGITS = 3;
    private static final int MAX_COMPACT_HOUR_DIGITS = 4;

    private HorarioCruceValidator() {}

    public record FranjaHoraria(
            Long idClaseSemanal,
            Long idGrupo,
            String nombreGrupo,
            String codigoMateria,
            String nombreMateria,
            Integer dia,
            LocalDate fechaInicio,
            LocalDate fechaFinal,
            Integer horaInicioMinutos,
            Integer horaFinalMinutos,
            String horaInicioTexto,
            String horaFinalTexto) {
    }

    public static List<FranjaHoraria> fromProjections(List<HorarioGrupoClaseProjection> projections) {
        if (projections == null || projections.isEmpty()) {
            return List.of();
        }
        List<FranjaHoraria> result = new ArrayList<>(projections.size());
        for (HorarioGrupoClaseProjection p : projections) {
            if (p == null) {
                continue;
            }
            result.add(new FranjaHoraria(
                    p.getId(),
                    p.getIdGrupo(),
                    trimOrNull(p.getNombreGrupo()),
                    trimOrNull(p.getCodigoMateria()),
                    trimOrNull(p.getNombreMateria()),
                    p.getDia(),
                    toLocalDate(p.getFechaInicio()),
                    toLocalDate(p.getFechaFinal()),
                    parseMinutes(p.getHoraInicio()),
                    parseMinutes(p.getHoraFinal()),
                    formatHour(p.getHoraInicio()),
                    formatHour(p.getHoraFinal())));
        }
        return result;
    }

    public static List<CruceHorarioDTO> findConflicts(List<FranjaHoraria> nuevas, List<FranjaHoraria> existentes) {
        if (nuevas == null || nuevas.isEmpty()) {
            return List.of();
        }

        List<CruceHorarioDTO> cruces = new ArrayList<>();
        Set<String> seenKeys = new LinkedHashSet<>();

        // Compara nuevos contra lo que ya tiene el docente.
        if (existentes != null && !existentes.isEmpty()) {
            for (FranjaHoraria nueva : nuevas) {
                for (FranjaHoraria existente : existentes) {
                    if (hasOverlap(nueva, existente)) {
                        addUniqueConflict(cruces, seenKeys, nueva, existente);
                    }
                }
            }
        }

        // Compara nuevos entre sí cuando llegan varios detalles en un mismo guardado (sin cruzar un grupo consigo mismo).
        for (int i = 0; i < nuevas.size(); i++) {
            for (int j = i + 1; j < nuevas.size(); j++) {
                FranjaHoraria a = nuevas.get(i);
                FranjaHoraria b = nuevas.get(j);
                if (Objects.equals(a.idGrupo(), b.idGrupo())) {
                    continue;
                }
                if (hasOverlap(a, b)) {
                    addUniqueConflict(cruces, seenKeys, a, b);
                }
            }
        }

        return cruces;
    }

    public static boolean hasOverlap(FranjaHoraria a, FranjaHoraria b) {
        if (a == null || b == null) {
            return false;
        }
        if (a.dia() == null || b.dia() == null || !Objects.equals(a.dia(), b.dia())) {
            return false;
        }
        if (a.horaInicioMinutos() == null
                || a.horaFinalMinutos() == null
                || b.horaInicioMinutos() == null
                || b.horaFinalMinutos() == null) {
            return false;
        }

        if (!datesOverlap(a.fechaInicio(), a.fechaFinal(), b.fechaInicio(), b.fechaFinal())) {
            return false;
        }

        // Comparación estricta (< y >) para que clases seguidas (ej. 08:00-10:00 y 10:00-12:00) no marquen cruce.
        return a.horaInicioMinutos() < b.horaFinalMinutos() && a.horaFinalMinutos() > b.horaInicioMinutos();
    }

    public static boolean datesOverlap(
            LocalDate inicioA,
            LocalDate finA,
            LocalDate inicioB,
            LocalDate finB) {
        // Si alguna clase no trae fechas, asumimos que coinciden para no dejar pasar un cruce de horas.
        if (inicioA == null || finA == null || inicioB == null || finB == null) {
            return true;
        }
        return !inicioA.isAfter(finB) && !finA.isBefore(inicioB);
    }

    public static Integer parseMinutes(String rawHour) {
        String text = trimOrNull(rawHour);
        if (text == null) {
            return null;
        }

        int hours;
        int minutes;
        if (text.contains(":")) {
            String[] parts = text.split(":");
            if (parts.length < 2) {
                return null;
            }
            try {
                hours = Integer.parseInt(parts[0].trim());
                minutes = Integer.parseInt(parts[1].trim());
            } catch (NumberFormatException ex) {
                return null;
            }
        } else {
            String digits = text.replaceAll("\\D", "");
            if (digits.length() < MIN_COMPACT_HOUR_DIGITS || digits.length() > MAX_COMPACT_HOUR_DIGITS) {
                return null;
            }
            String padded = digits.length() == MIN_COMPACT_HOUR_DIGITS ? "0" + digits : digits;
            try {
                hours = Integer.parseInt(padded.substring(0, 2));
                minutes = Integer.parseInt(padded.substring(2, 4));
            } catch (NumberFormatException ex) {
                return null;
            }
        }

        if (hours < MIN_HOUR || hours > MAX_HOUR || minutes < MIN_MINUTE || minutes > MAX_MINUTE) {
            return null;
        }
        return hours * MINUTES_PER_HOUR + minutes;
    }

    public static String formatHour(String rawHour) {
        Integer totalMinutes = parseMinutes(rawHour);
        if (totalMinutes == null) {
            return trimOrNull(rawHour);
        }
        int hours = totalMinutes / MINUTES_PER_HOUR;
        int minutes = totalMinutes % MINUTES_PER_HOUR;
        return String.format("%02d:%02d", hours, minutes);
    }

    public static String dayName(Integer dia) {
        if (dia == null || dia < MIN_DAY_OF_WEEK || dia > MAX_DAY_OF_WEEK) {
            return "Día " + dia;
        }
        String raw = DayOfWeek.of(dia).getDisplayName(TextStyle.FULL, LOCALE_ES_CO);
        if (raw == null || raw.isBlank()) {
            return "Día " + dia;
        }
        return raw.substring(0, 1).toUpperCase(LOCALE_ES_CO) + raw.substring(1);
    }

    private static void addUniqueConflict(
            List<CruceHorarioDTO> cruces,
            Set<String> seenKeys,
            FranjaHoraria nueva,
            FranjaHoraria existente) {
        String key = nueva.idClaseSemanal() + "|" + existente.idClaseSemanal();
        if (!seenKeys.add(key)) {
            return;
        }

        String dia = dayName(nueva.dia());
        String horarioNuevo = formatRange(nueva.horaInicioTexto(), nueva.horaFinalTexto());
        String horarioExistente = formatRange(existente.horaInicioTexto(), existente.horaFinalTexto());
        String materiaNueva = subjectDisplay(nueva);
        String materiaExistente = subjectDisplay(existente);
        String grupoNuevo = groupDisplay(nueva);
        String grupoExistente = groupDisplay(existente);

        String mensaje = String.format(
                "Cruce de horario el %s (%s): %s (%s) se cruza con %s (%s, %s).",
                dia,
                horarioNuevo,
                materiaNueva,
                grupoNuevo,
                materiaExistente,
                grupoExistente,
                horarioExistente);

        cruces.add(new CruceHorarioDTO(
                dia,
                horarioNuevo,
                materiaNueva,
                grupoNuevo,
                horarioExistente,
                materiaExistente,
                grupoExistente,
                mensaje));
    }

    private static String formatRange(String inicio, String fin) {
        if (inicio != null && fin != null) {
            return inicio + " - " + fin;
        }
        if (inicio != null) {
            return inicio;
        }
        return fin != null ? fin : "Sin hora";
    }

    private static String subjectDisplay(FranjaHoraria f) {
        if (f.nombreMateria() != null) {
            return f.nombreMateria();
        }
        if (f.codigoMateria() != null) {
            return "Materia " + f.codigoMateria();
        }
        return "Materia";
    }

    private static String groupDisplay(FranjaHoraria f) {
        if (f.nombreGrupo() != null) {
            return "Grupo " + f.nombreGrupo();
        }
        return f.idGrupo() != null ? "Grupo " + f.idGrupo() : "Grupo";
    }

    private static LocalDate toLocalDate(Date fecha) {
        if (fecha == null) {
            return null;
        }
        if (fecha instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private static String trimOrNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
