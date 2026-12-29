package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record GenerarNormaPdfDTO(
    Integer anioVigencia,
    String tipoVinculacion,
    LocalDate fechaCiarp,
    String numeroCiarp,
    LocalDate fechaCdp,
    String numeroCdp,
    String numeroNorma,
    LocalDate fechaExpedicion,
    List<FirmanteResolucionDTO> firmas,
    List<GrupoVinculacionFechasDTO> fechas
) {
    
    public boolean esPlural() {
        return fechas != null && fechas.stream()
            .filter(g -> g.docentes() != null)
            .flatMap(g -> g.docentes().stream())
            .map(DocenteVinculadoDTO::documentoIdentidad)
            .filter(Objects::nonNull)
            .distinct()
            .count() > 1;
    }

    public record FirmanteResolucionDTO(
        String rol,
        String nombre,
        String funcion,
        String rutaArchivo
    ) { }

    public record GrupoVinculacionFechasDTO(
        LocalDate fechaInicio,
        LocalDate fechaFin,
        List<DocenteVinculadoDTO> docentes
    ) {
        public List<FilaTablaDTO> filas() {
            if (docentes == null) {
                return List.of();
            }
            Comparator<String> orden = Comparator.nullsLast(Comparator.naturalOrder());
            List<DocenteVinculadoDTO> ordenados = docentes.stream()
                .sorted(Comparator
                    .comparing(DocenteVinculadoDTO::facultad, orden)
                    .thenComparing(DocenteVinculadoDTO::departamento, orden))
                .toList();
            List<FilaTablaDTO> filas = new ArrayList<>();
            DocenteVinculadoDTO anterior = null;
            for (DocenteVinculadoDTO d : ordenados) {
                boolean nuevaFacultad = anterior == null
                    || !Objects.equals(anterior.facultad(), d.facultad());
                boolean nuevoDepartamento = nuevaFacultad
                    || !Objects.equals(anterior.departamento(), d.departamento());
                int porFacultad = nuevaFacultad ? ordenados.stream()
                    .filter(x -> Objects.equals(x.facultad(), d.facultad()))
                    .mapToInt(x -> x.centros().size())
                    .sum() : 0;
                int porDepartamento = nuevoDepartamento ? ordenados.stream()
                    .filter(x -> Objects.equals(x.facultad(), d.facultad())
                        && Objects.equals(x.departamento(), d.departamento()))
                    .mapToInt(x -> x.centros().size())
                    .sum() : 0;
            List<CentroCostoVinculacionDTO> centros = d.centros();
                for (int i = 0; i < centros.size(); i++) {
                    boolean primera = i == 0;
                    filas.add(new FilaTablaDTO(d, centros.get(i),
                        primera ? centros.size() : 0,
                        primera ? porDepartamento : 0,
                        primera ? porFacultad : 0));
                }
                anterior = d;
            }
            return filas;
        }
    }

    public record DocenteVinculadoDTO(
        String documentoIdentidad,
        String nombreCompleto,
        String facultad,
        String departamento,
        String categoria,
        List<CentroCostoVinculacionDTO> centrosCosto,
        BigDecimal totalHoras
    ) {
        List<CentroCostoVinculacionDTO> centros() {
            return centrosCosto == null || centrosCosto.isEmpty()
                ? Collections.singletonList(null)
                : centrosCosto;
        }
    }

    public record FilaTablaDTO(
        DocenteVinculadoDTO docente,
        CentroCostoVinculacionDTO centro,
        int filasDocente,
        int filasDepartamento,
        int filasFacultad
    ) { }

    public record CentroCostoVinculacionDTO(
        String codigo,
        BigDecimal totalHoras
    ) { }
}
