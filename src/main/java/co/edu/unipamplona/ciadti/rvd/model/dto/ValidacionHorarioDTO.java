package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record ValidacionHorarioDTO(
        boolean valido,
        boolean sinHorario,
        String mensaje,
        List<CruceHorarioDTO> cruces) {

    public static ValidacionHorarioDTO ok() {
        return new ValidacionHorarioDTO(true, false, null, List.of());
    }

    public static ValidacionHorarioDTO withoutSchedule(String mensaje) {
        return new ValidacionHorarioDTO(false, true, mensaje, List.of());
    }

    public static ValidacionHorarioDTO withoutScheduleWarning(String mensaje) {
        return new ValidacionHorarioDTO(true, true, mensaje, List.of());
    }

    public static ValidacionHorarioDTO withConflicts(String mensaje, List<CruceHorarioDTO> cruces) {
        return new ValidacionHorarioDTO(false, false, mensaje, cruces == null ? List.of() : List.copyOf(cruces));
    }
}
