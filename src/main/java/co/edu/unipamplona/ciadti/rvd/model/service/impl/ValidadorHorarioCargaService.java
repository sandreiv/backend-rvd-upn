package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.CruceHorarioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValidacionHorarioDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.ClaseSemanalRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaHorarioResumenProjection;
import co.edu.unipamplona.ciadti.rvd.util.DetalleCargaDataUtils;
import co.edu.unipamplona.ciadti.rvd.util.HorarioCruceValidator;
import co.edu.unipamplona.ciadti.rvd.util.HorarioCruceValidator.FranjaHoraria;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ValidadorHorarioCargaService {

    public static final String MSG_GRUPO_SIN_HORARIO = "El grupo seleccionado no tiene horarios registrados en Académico. Puedes asignarlo, pero no se validará cruce de horario.";
    private static final String COMPONENTE_APOYO = "APOYO";
    private static final String APLICA_PROYECTOS_ACTIVO = "1";

    private final ClaseSemanalRepository claseSemanalRepository;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final TipoActividadesRepository tipoActividadesRepository;

    private record SeleccionHorario(Long idGrupo, List<Long> idsClaseSemanal, boolean permiteCruce) {
        SeleccionHorario(Long idGrupo, List<Long> idsClaseSemanal) {
            this(idGrupo, idsClaseSemanal, false);
        }

        boolean usaClasesEspecificas() {
            return idsClaseSemanal != null && !idsClaseSemanal.isEmpty();
        }
    }

    private record IndiceFranjas(
            Map<Long, List<FranjaHoraria>> porGrupo,
            Map<Long, FranjaHoraria> porClase) {
    }

    // Validación previa desde el formulario
    public ValidacionHorarioDTO validarSeleccion(Long idCargaDocente, Long idGrupo, List<Long> idsClaseSemanal) {
        List<Long> clasesLimpias = sanitizeIds(idsClaseSemanal);
        List<SeleccionHorario> nuevas = List.of(new SeleccionHorario(idGrupo, clasesLimpias));
        List<DetalleCargaHorarioResumenProjection> existentes = detalleCargaDocenteRepository.findResumenHorarioYHorasByIdCargaDocente(idCargaDocente);
        return evaluar(nuevas, existentes, true);
    }

    // Validación antes de guardar: reutiliza los detalles existentes ya consultados en el servicio.
    public void validarDetallesAlGuardar(List<DetalleCargaDocenteFormularioDTO> nuevosDetalles, List<DetalleCargaHorarioResumenProjection> detallesExistentes) {
        List<SeleccionHorario> nuevasSelecciones = extraerSeleccionesNuevas(nuevosDetalles);
        if (nuevasSelecciones.isEmpty()) {
            return;
        }

        ValidacionHorarioDTO resultado = evaluar(nuevasSelecciones, detallesExistentes, false);
        if (resultado.valido()) {
            return;
        }

        throw new ApiException(HttpStatus.CONFLICT, resultado.mensaje());
    }

    private ValidacionHorarioDTO evaluar(
            List<SeleccionHorario> nuevasSelecciones,
            List<DetalleCargaHorarioResumenProjection> detallesExistentes,
            boolean informarSinHorario) {
        List<SeleccionHorario> seleccionesExistentes = extraerSeleccionesExistentes(detallesExistentes);
        IndiceFranjas indice = cargarIndiceBatch(nuevasSelecciones, seleccionesExistentes);

        List<FranjaHoraria> nuevasFranjas = new ArrayList<>();
        boolean algunaSinHorario = false;
        for (SeleccionHorario seleccion : nuevasSelecciones) {
            if (seleccion.permiteCruce()) {
                continue;
            }
            List<FranjaHoraria> franjasDetalle = resolverFranjas(seleccion, indice);
            if (franjasDetalle.isEmpty()) {
                algunaSinHorario = true;
                continue;
            }
            nuevasFranjas.addAll(franjasDetalle);
        }

        if (nuevasFranjas.isEmpty()) {
            return informarSinHorario && algunaSinHorario
                    ? ValidacionHorarioDTO.withoutScheduleWarning(MSG_GRUPO_SIN_HORARIO)
                    : ValidacionHorarioDTO.ok();
        }

        List<FranjaHoraria> existentesFranjas = new ArrayList<>();
        for (SeleccionHorario seleccion : seleccionesExistentes) {
            existentesFranjas.addAll(resolverFranjas(seleccion, indice));
        }

        List<CruceHorarioDTO> cruces = HorarioCruceValidator.findConflicts(nuevasFranjas, existentesFranjas);
        if (!cruces.isEmpty()) {
            return ValidacionHorarioDTO.withConflicts(cruces.get(0).mensaje(), cruces);
        }

        return ValidacionHorarioDTO.ok();
    }

    // Trae todos los horarios (nuevos y existentes)
    private IndiceFranjas cargarIndiceBatch(List<SeleccionHorario> nuevas, List<SeleccionHorario> existentes) {
        Set<Long> idsGrupo = new LinkedHashSet<>();
        Set<Long> idsClase = new LinkedHashSet<>();

        acumularIdentificadores(nuevas, idsGrupo, idsClase);
        acumularIdentificadores(existentes, idsGrupo, idsClase);

        Map<Long, List<FranjaHoraria>> porGrupo = new LinkedHashMap<>();
        Map<Long, FranjaHoraria> porClase = new LinkedHashMap<>();

        if (!idsGrupo.isEmpty()) {
            List<FranjaHoraria> franjasGrupos = HorarioCruceValidator.fromProjections(claseSemanalRepository.findScheduleWithGroupByGrupoIds(List.copyOf(idsGrupo)));
            for (FranjaHoraria franja : franjasGrupos) {
                if (franja.idGrupo() != null) {
                    porGrupo.computeIfAbsent(franja.idGrupo(), key -> new ArrayList<>()).add(franja);
                }
                if (franja.idClaseSemanal() != null) {
                    porClase.putIfAbsent(franja.idClaseSemanal(), franja);
                }
            }
        }

        // No consultamos de nuevo los CLSE_ID que ya llegaron con la consulta por grupo.
        idsClase.removeAll(porClase.keySet());
        if (!idsClase.isEmpty()) {
            List<FranjaHoraria> franjasClases = HorarioCruceValidator.fromProjections(claseSemanalRepository.findScheduleWithGroupByClaseIds(List.copyOf(idsClase)));
            for (FranjaHoraria franja : franjasClases) {
                if (franja.idClaseSemanal() != null) {
                    porClase.putIfAbsent(franja.idClaseSemanal(), franja);
                }
            }
        }

        return new IndiceFranjas(porGrupo, porClase);
    }

    private static void acumularIdentificadores(List<SeleccionHorario> selecciones, Set<Long> idsGrupo, Set<Long> idsClase) {
        for (SeleccionHorario seleccion : selecciones) {
            if (seleccion.usaClasesEspecificas()) {
                idsClase.addAll(seleccion.idsClaseSemanal());
            } else if (seleccion.idGrupo() != null) {
                idsGrupo.add(seleccion.idGrupo());
            }
        }
    }

    // Materias compartidas usan sus CLSE_ID específicos; las normales usan todas las franjas del grupo.
    private static List<FranjaHoraria> resolverFranjas(SeleccionHorario seleccion, IndiceFranjas indice) {
        if (seleccion.usaClasesEspecificas()) {
            List<FranjaHoraria> result = new ArrayList<>();
            for (Long idClase : seleccion.idsClaseSemanal()) {
                FranjaHoraria franja = indice.porClase().get(idClase);
                if (franja != null) {
                    result.add(franja);
                }
            }
            return result;
        }

        if (seleccion.idGrupo() == null) {
            return List.of();
        }
        return indice.porGrupo().getOrDefault(seleccion.idGrupo(), List.of());
    }

    private List<SeleccionHorario> extraerSeleccionesNuevas(
            List<DetalleCargaDocenteFormularioDTO> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return List.of();
        }
        Set<Long> idsTipoActividad = new LinkedHashSet<>();
        for (DetalleCargaDocenteFormularioDTO detalle : detalles) {
            if (detalle != null && detalle.idTipoActividad() != null) {
                idsTipoActividad.add(detalle.idTipoActividad());
            }
        }
        Set<Long> idsActividadesExcluidas = new LinkedHashSet<>();
        if (!idsTipoActividad.isEmpty()) {
            for (TipoActividadesEntity tipo : tipoActividadesRepository.findAllById(idsTipoActividad)) {
                if (esActividadExcluidaDeCruce(tipo.getComponente(), tipo.getAplicaProyectos())) {
                    idsActividadesExcluidas.add(tipo.getId());
                }
            }
        }
        List<SeleccionHorario> result = new ArrayList<>();
        for (DetalleCargaDocenteFormularioDTO detalle : detalles) {
            if (detalle == null || idsActividadesExcluidas.contains(detalle.idTipoActividad())) {
                continue;
            }
            List<Long> idsClase = DetalleCargaDataUtils.extractIdsClaseSemanal(detalle.data());
            if (!idsClase.isEmpty() || detalle.idGrupo() != null) {
                result.add(new SeleccionHorario(
                        detalle.idGrupo(),
                        idsClase,
                        DetalleCargaDataUtils.isCrucePermitido(detalle.data())));
            }
        }
        return result;
    }

    private static List<SeleccionHorario> extraerSeleccionesExistentes(List<DetalleCargaHorarioResumenProjection> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return List.of();
        }
        List<SeleccionHorario> result = new ArrayList<>();
        for (DetalleCargaHorarioResumenProjection detalle : detalles) {
            if (detalle == null
                    || esActividadExcluidaDeCruce(
                            detalle.getComponenteTipoActividad(),
                            detalle.getAplicaProyectosTipoActividad())) {
                continue;
            }
            List<Long> idsClase = DetalleCargaDataUtils.extractIdsClaseSemanal(detalle.getData());
            if (!idsClase.isEmpty() || detalle.getIdGrupo() != null) {
                result.add(new SeleccionHorario(detalle.getIdGrupo(), idsClase));
            }
        }
        return result;
    }

    private static boolean esActividadExcluidaDeCruce(String componente, String aplicaProyectos) {
        return esComponenteApoyo(componente) || esActividadProyecto(aplicaProyectos);
    }

    private static boolean esComponenteApoyo(String componente) {
        return componente != null && COMPONENTE_APOYO.equalsIgnoreCase(componente.trim());
    }

    private static boolean esActividadProyecto(String aplicaProyectos) {
        return aplicaProyectos != null && APLICA_PROYECTOS_ACTIVO.equals(aplicaProyectos.trim());
    }

    private static List<Long> sanitizeIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        Set<Long> unique = new LinkedHashSet<>();
        for (Long id : ids) {
            if (id != null) {
                unique.add(id);
            }
        }
        return List.copyOf(unique);
    }
}
