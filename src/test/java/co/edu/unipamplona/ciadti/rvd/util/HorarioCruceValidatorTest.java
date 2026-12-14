package co.edu.unipamplona.ciadti.rvd.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import co.edu.unipamplona.ciadti.rvd.model.dto.CruceHorarioDTO;
import co.edu.unipamplona.ciadti.rvd.util.HorarioCruceValidator.FranjaHoraria;

class HorarioCruceValidatorTest {

    private static final LocalDate INICIO_SEMESTRE = LocalDate.of(2026, 2, 1);
    private static final LocalDate FIN_SEMESTRE = LocalDate.of(2026, 6, 15);

    @Test
    void detectsConflictOnSameDayAndOverlappingHours() {
        FranjaHoraria existente = franja(1L, 10L, "A", "MAT101", "Cálculo I", 1, INICIO_SEMESTRE, FIN_SEMESTRE, "0800", "1000");
        FranjaHoraria nueva = franja(2L, 20L, "B", "FIS101", "Física I", 1, INICIO_SEMESTRE, FIN_SEMESTRE, "09:00", "11:00");

        List<CruceHorarioDTO> cruces = HorarioCruceValidator.findConflicts(List.of(nueva), List.of(existente));

        assertEquals(1, cruces.size());
        assertEquals("Lunes", cruces.get(0).dia());
        assertEquals("09:00 - 11:00", cruces.get(0).horarioNuevo());
        assertEquals("08:00 - 10:00", cruces.get(0).horarioExistente());
    }

    @Test
    void allowsAdjacentBackToBackClassesWithoutConflict() {
        FranjaHoraria existente = franja(1L, 10L, "A", "MAT101", "Cálculo I", 1, INICIO_SEMESTRE, FIN_SEMESTRE, "0800", "1000");
        FranjaHoraria nueva = franja(2L, 20L, "B", "FIS101", "Física I", 1, INICIO_SEMESTRE, FIN_SEMESTRE, "1000", "1200");

        assertFalse(HorarioCruceValidator.hasOverlap(nueva, existente));
        assertTrue(HorarioCruceValidator.findConflicts(List.of(nueva), List.of(existente)).isEmpty());
    }

    @Test
    void allowsSameHoursOnDifferentDays() {
        FranjaHoraria existente = franja(1L, 10L, "A", "MAT101", "Cálculo I", 1, INICIO_SEMESTRE, FIN_SEMESTRE, "0800", "1000");
        FranjaHoraria nueva = franja(2L, 20L, "B", "FIS101", "Física I", 3, INICIO_SEMESTRE, FIN_SEMESTRE, "0800", "1000");

        assertTrue(HorarioCruceValidator.findConflicts(List.of(nueva), List.of(existente)).isEmpty());
    }

    @Test
    void allowsSameDayAndHoursWhenDateRangesDoNotOverlap() {
        FranjaHoraria existente = franja(1L, 10L, "A", "MAT101", "Módulo 1", 2,
                LocalDate.of(2026, 2, 1), LocalDate.of(2026, 3, 31), "0800", "1000");
        FranjaHoraria nueva = franja(2L, 20L, "B", "MAT102", "Módulo 2", 2,
                LocalDate.of(2026, 4, 1), LocalDate.of(2026, 6, 15), "0800", "1000");

        assertTrue(HorarioCruceValidator.findConflicts(List.of(nueva), List.of(existente)).isEmpty());
    }

    @Test
    void detectsConflictBetweenTwoNewDifferentGroupsInSameBatch() {
        FranjaHoraria nuevaA = franja(10L, 100L, "A", "MAT101", "Cálculo I", 4, INICIO_SEMESTRE, FIN_SEMESTRE, "1400", "1600");
        FranjaHoraria nuevaB = franja(11L, 200L, "B", "ALG101", "Álgebra", 4, INICIO_SEMESTRE, FIN_SEMESTRE, "1500", "1700");

        List<CruceHorarioDTO> cruces = HorarioCruceValidator.findConflicts(List.of(nuevaA, nuevaB), List.of());

        assertEquals(1, cruces.size());
    }

    @Test
    void parsesThreeDigitFourDigitAndColonHourFormats() {
        assertEquals(480, HorarioCruceValidator.parseMinutes("800"));
        assertEquals(480, HorarioCruceValidator.parseMinutes("0800"));
        assertEquals(480, HorarioCruceValidator.parseMinutes("08:00"));
        assertEquals("08:00", HorarioCruceValidator.formatHour("800"));
        assertEquals("14:30", HorarioCruceValidator.formatHour("1430"));
    }

    private static FranjaHoraria franja(
            Long idClase,
            Long idGrupo,
            String grupo,
            String codigo,
            String materia,
            int dia,
            LocalDate inicio,
            LocalDate fin,
            String horaInicio,
            String horaFinal) {
        return new FranjaHoraria(
                idClase,
                idGrupo,
                grupo,
                codigo,
                materia,
                dia,
                inicio,
                fin,
                HorarioCruceValidator.parseMinutes(horaInicio),
                HorarioCruceValidator.parseMinutes(horaFinal),
                HorarioCruceValidator.formatHour(horaInicio),
                HorarioCruceValidator.formatHour(horaFinal));
    }
}
