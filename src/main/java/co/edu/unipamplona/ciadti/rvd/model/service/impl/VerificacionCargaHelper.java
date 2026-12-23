/**
 * Aplicación: rvd
 * Archivo: VerificacionCargaHelper.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 22/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.money;
import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.toLong;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TotalCargaMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadBloqueHorasDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadDirectaDetalleDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadHorasResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaMasivoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaMasivoItemDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ComentarioCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalHorasCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorContratacionResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DecanoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ViceacadRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaBloqueHorasProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaUltimoComentarioProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.AlcanceTransicionCarga;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.UsuarioContextoService;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class VerificacionCargaHelper {

    private static final int ESCALA_PORCENTAJE = 2;
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final String ESTADO_ACTIVO = "1";
    private static final String CENTRO_SIN_NOMBRE = "Sin nombre";
    private static final String ACTIVITY_KEY_SEPARATOR = "|";

    private final ConvocatoriaRepository convocatoriaRepository;
    private final CoordinacionRepository coordinacionRepository;
    private final DecanoRepository decanoRepository;
    private final ViceacadRepository viceacadRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final EstadoCargaRepository estadoCargaRepository;
    private final TipoVinculacionMapper tipoVinculacionMapper;
    private final DocenteCargaMapper docenteCargaMapper;
    private final TotalCargaMapper totalCargaMapper;
    private final UsuarioContextoService usuarioContextoService;
    private final TransicionCargaService transicionCargaService;

    void requireActiveProfile(String nombrePerfil) {
        PerfilEntity perfil = findPerfilByNombre(nombrePerfil);
        Set<Long> perfilesUsuario;
        try {
            perfilesUsuario = usuarioContextoService.idsPerfilesActuales();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (!perfilesUsuario.contains(perfil.getId())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El usuario autenticado no tiene activo el perfil " + nombrePerfil + ".");
        }
    }

    TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        validateConvocatoriaExists(idConvocatoria);
        return tipoVinculacionMapper.toListadoDto(
                decanoRepository.findLinkageTypesWithProfessorsByCall(idConvocatoria));
    }

    TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria,
            Long idCoordinacion,
            String nombrePerfil) {
        validateConvocatoriaExists(idConvocatoria);
        if (idCoordinacion != null && !coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la coordinación con id " + idCoordinacion);
        }

        List<Long> idsEstados = idsEstadosActivosDelPerfil(nombrePerfil);
        if (idsEstados.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }

        List<DocenteCargaDTO> docentesBase = docenteCargaMapper.toDtoList(
                viceacadRepository.findProfessorsByConvocatoriaAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion));
        if (docentesBase.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }

        Map<Long, List<ActividadBloqueHorasDTO>> horasPorCarga = buildHorasPorBloqueMap(
                idConvocatoria, idsEstados, idCoordinacion);
        Map<Long, String> comentariosPorCarga = buildUltimoComentarioMap(
                idConvocatoria, idsEstados, idCoordinacion);
        Map<Long, List<EstadoDTO>> transicionesPorEstado = buildTransicionesPorEstadoMap(
                docentesBase, nombrePerfil);

        Map<Long, List<DocenteCargaDTO>> docentesPorTipo = docentesBase.stream()
                .filter(docente -> docente.idTipoVinculacionConvocatoria() != null)
                .map(docente -> enrichDocenteResumen(
                        docente,
                        horasPorCarga,
                        comentariosPorCarga,
                        transicionesPorEstado))
                .collect(Collectors.groupingBy(
                        DocenteCargaDTO::idTipoVinculacionConvocatoria,
                        LinkedHashMap::new,
                        Collectors.toList()));

        return tipoVinculacionMapper.toConDocentesListadoDto(
                viceacadRepository.findLinkageTypesWithProfessorsByCallAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion),
                docentesPorTipo);
    }

    void changeProfessorLoadStateBulk(
            CambioEstadoCargaMasivoFormularioDTO dto,
            String nombrePerfil,
            AlcanceTransicionCarga alcance) {
        if (dto == null || dto.cargas() == null || dto.cargas().isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar al menos una carga docente.");
        }
        if (dto.idEstadoDestino() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El estado destino es obligatorio.");
        }

        Set<Long> procesadas = new HashSet<>();
        for (CambioEstadoCargaMasivoItemDTO item : dto.cargas()) {
            if (item == null || item.idCargaDocente() == null || item.idEstado() == null) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Cada carga docente seleccionada debe incluir su identificador y estado actual.");
            }
            if (!procesadas.add(item.idCargaDocente())) {
                continue;
            }
            transicionCargaService.changeLoadState(
                    new CambioEstadoCargaFormularioDTO(
                            item.idCargaDocente(),
                            item.idEstado(),
                            dto.idEstadoDestino(),
                            dto.comentario()),
                    nombrePerfil,
                    alcance);
        }
    }

    TotalCargaDTO buildCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria) {
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }
        validateConvocatoriaExists(idConvocatoria);
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la coordinación con id " + idCoordinacion);
        }

        TotalCargaProjection totales = cargaDocenteRepository.findTotalsByCoordinacionAndConvocatoria(
                idCoordinacion, idConvocatoria);
        List<TotalHorasCargaDTO> horasPorTipo = totalCargaMapper.toArbol(
                detalleCargaDocenteRepository.findTotalHorasByCoordinacionAndConvocatoria(
                        idCoordinacion, idConvocatoria));
        BigDecimal sumaHoras = horasPorTipo.stream()
                .map(item -> item.horas() != null ? item.horas() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TotalCargaDTO(
                toLong(totales == null ? null : totales.getTotalDocentes()),
                money(totales == null ? null : totales.getTotalPrestaciones()),
                money(totales == null ? null : totales.getTotalContratos()),
                money(totales == null ? null : totales.getTotalPreasignacion()),
                horasPorTipo,
                sumaHoras);
    }

    List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria, String nombrePerfil) {
        if (idTipoVinculacionConvocatoria == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de vinculación de la convocatoria es obligatorio.");
        }
        if (!StringUtils.hasText(nombrePerfil)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre del perfil es obligatorio.");
        }
        if (!tipoVinculacionConvocatoriaRepository.existsById(idTipoVinculacionConvocatoria)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe el tipo de vinculación de la convocatoria.");
        }

        List<Long> idsEstados = idsEstadosActivosDelPerfil(nombrePerfil.trim());
        if (idsEstados.isEmpty()) {
            return List.of();
        }

        return docenteCargaMapper.toDtoList(
                decanoRepository.findProfessorsByTipoVinculacionAndEstados(
                        idTipoVinculacionConvocatoria, idsEstados));
    }

    ResumenCargaDocenteDTO buildProfessorLoadSummary(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }

        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente));

        ValorContratacionResumenDTO valorContratacion = new ValorContratacionResumenDTO(
                money(cargaDocente.getValorPrestaciones()),
                money(cargaDocente.getSalario()),
                money(cargaDocente.getTotalContrato()));

        Collection<DetalleCargaDocenteListadoProjection> detalles =
                loadDetallesUnicosByCargaDocente(idCargaDocente).values();

        return new ResumenCargaDocenteDTO(
                idCargaDocente,
                valorContratacion,
                buildActivityHours(detalles),
                buildCostCenters(detalles, valorContratacion.totalContrato()),
                listComentarios(idCargaDocente));
    }

    private Map<Long, List<ActividadBloqueHorasDTO>> buildHorasPorBloqueMap(
            Long idConvocatoria,
            List<Long> idsEstados,
            Long idCoordinacion) {
        Map<Long, List<ActividadBloqueHorasDTO>> resultado = new HashMap<>();
        for (CargaBloqueHorasProjection row
                : viceacadRepository.findActivityBlockHoursByConvocatoriaAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion)) {
            if (row.getIdCargaDocente() == null) {
                continue;
            }
            BigDecimal horas = row.getHoras() != null ? row.getHoras() : BigDecimal.ZERO;
            resultado.computeIfAbsent(row.getIdCargaDocente(), ignored -> new ArrayList<>())
                    .add(new ActividadBloqueHorasDTO(
                            row.getIdTipoActividadRaiz(),
                            row.getNombreTipoActividadRaiz(),
                            horas));
        }
        return resultado;
    }

    private Map<Long, String> buildUltimoComentarioMap(
            Long idConvocatoria,
            List<Long> idsEstados,
            Long idCoordinacion) {
        Map<Long, String> resultado = new HashMap<>();
        for (CargaUltimoComentarioProjection row
                : viceacadRepository.findLatestCommentsByConvocatoriaAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion)) {
            if (row.getIdCargaDocente() != null && StringUtils.hasText(row.getUltimoComentario())) {
                resultado.put(row.getIdCargaDocente(), row.getUltimoComentario().trim());
            }
        }
        return resultado;
    }

    private Map<Long, List<EstadoDTO>> buildTransicionesPorEstadoMap(
            List<DocenteCargaDTO> docentes,
            String nombrePerfil) {
        Map<Long, List<EstadoDTO>> resultado = new HashMap<>();
        for (DocenteCargaDTO docente : docentes) {
            Long idEstado = resolveIdEstadoActual(docente);
            if (idEstado == null || resultado.containsKey(idEstado)) {
                continue;
            }
            resultado.put(idEstado, transicionCargaService.listNextStates(idEstado, nombrePerfil));
        }
        return resultado;
    }

    private DocenteCargaDTO enrichDocenteResumen(
            DocenteCargaDTO docente,
            Map<Long, List<ActividadBloqueHorasDTO>> horasPorCarga,
            Map<Long, String> comentariosPorCarga,
            Map<Long, List<EstadoDTO>> transicionesPorEstado) {
        List<ActividadBloqueHorasDTO> bloques = docente.idCargaDocente() == null
                ? List.of()
                : List.copyOf(horasPorCarga.getOrDefault(docente.idCargaDocente(), List.of()));
        BigDecimal horasAsignadas = bloques.stream()
                .map(bloque -> bloque.horas() != null ? bloque.horas() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        String ultimoComentario = docente.idCargaDocente() == null
                ? null
                : comentariosPorCarga.get(docente.idCargaDocente());
        Long idEstadoActual = resolveIdEstadoActual(docente);
        List<EstadoDTO> estadosSiguientes = idEstadoActual == null
                ? List.of()
                : List.copyOf(transicionesPorEstado.getOrDefault(idEstadoActual, List.of()));

        return docente.withVerificacionResumen(
                horasAsignadas,
                ultimoComentario,
                bloques,
                estadosSiguientes);
    }

    private static Long resolveIdEstadoActual(DocenteCargaDTO docente) {
        if (docente.idEstado() != null) {
            return docente.idEstado();
        }
        return docente.estadoCarga() != null ? docente.estadoCarga().id() : null;
    }

    private void validateConvocatoriaExists(Long idConvocatoria) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria.");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la convocatoria con id " + idConvocatoria);
        }
    }

    private PerfilEntity findPerfilByNombre(String nombrePerfil) {
        return perfilRepository.findByNombreIgnoreCase(nombrePerfil)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el perfil con nombre " + nombrePerfil));
    }

    private List<Long> idsEstadosActivosDelPerfil(String nombrePerfil) {
        PerfilEntity perfil = findPerfilByNombre(nombrePerfil);
        return perfilEstadoRepository.findAllByIdPerfil(perfil.getId()).stream()
                .filter(this::isPerfilEstadoActivo)
                .map(PerfilEstadoEntity::getIdEstado)
                .filter(idEstado -> idEstado != null)
                .distinct()
                .toList();
    }

    private boolean isPerfilEstadoActivo(PerfilEstadoEntity relacion) {
        return relacion != null
                && (relacion.getEstado() == null || ESTADO_ACTIVO.equals(relacion.getEstado()));
    }

    private Map<Long, DetalleCargaDocenteListadoProjection> loadDetallesUnicosByCargaDocente(
            Long idCargaDocente) {
        Map<Long, DetalleCargaDocenteListadoProjection> unicos = new LinkedHashMap<>();
        for (DetalleCargaDocenteListadoProjection detalle
                : decanoRepository.findResumenDetallesByIdCargaDocente(idCargaDocente)) {
            if (detalle.getIdDetalleCargaDocente() == null) {
                continue;
            }
            unicos.putIfAbsent(detalle.getIdDetalleCargaDocente(), detalle);
        }
        return unicos;
    }

    private List<ActividadHorasResumenDTO> buildActivityHours(
            Collection<DetalleCargaDocenteListadoProjection> detalles) {
        Map<String, ActividadHorasAcumulado> acumulados = new LinkedHashMap<>();
        for (DetalleCargaDocenteListadoProjection detalle : detalles) {
            String codigo = firstNonBlank(
                    detalle.getCodigoTipoActividad(),
                    detalle.getCodigoTipoActividadPadre());
            String nombre = firstNonBlank(
                    detalle.getNombreTipoActividad(),
                    detalle.getNombreTipoActividadPadre());
            String tipo = firstNonBlank(
                    detalle.getNombreTipoActividadPadre(),
                    detalle.getNombreTipoActividad());
            String key = nullToEmpty(codigo) + ACTIVITY_KEY_SEPARATOR + nullToEmpty(nombre);

            ActividadHorasAcumulado actual = acumulados.computeIfAbsent(
                    key,
                    ignored -> new ActividadHorasAcumulado(tipo, codigo, nombre));
            BigDecimal horas = parseHoras(detalle.getHoras());
            actual.totalHoras = actual.totalHoras.add(horas);
            if (tieneDetalleAcademico(detalle)) {
                actual.detalles.add(new ActividadDirectaDetalleDTO(
                        detalle.getNombreUnidadRegional(),
                        detalle.getNombrePrograma(),
                        detalle.getNombreMateria(),
                        detalle.getNombreGrupo(),
                        horas));
            }
        }

        List<ActividadHorasResumenDTO> resultado = new ArrayList<>();
        for (ActividadHorasAcumulado item : acumulados.values()) {
            resultado.add(new ActividadHorasResumenDTO(
                    item.tipo,
                    item.codigo,
                    item.nombre,
                    item.totalHoras,
                    item.detalles.isEmpty() ? null : List.copyOf(item.detalles)));
        }
        return resultado;
    }

    private List<CentroCostoResumenDTO> buildCostCenters(
            Collection<DetalleCargaDocenteListadoProjection> detalles,
            BigDecimal totalContrato) {
        Map<Long, CentroCostoAcumulado> acumulados = new LinkedHashMap<>();
        BigDecimal totalHoras = BigDecimal.ZERO;
        for (DetalleCargaDocenteListadoProjection detalle : detalles) {
            BigDecimal horas = parseHoras(detalle.getHoras());
            totalHoras = totalHoras.add(horas);
            if (detalle.getIdCentroCosto() == null) {
                continue;
            }
            CentroCostoAcumulado actual = acumulados.computeIfAbsent(
                    detalle.getIdCentroCosto(),
                    id -> new CentroCostoAcumulado(
                            id,
                            StringUtils.hasText(detalle.getDescripcionCentroCosto())
                                    ? detalle.getDescripcionCentroCosto()
                                    : CENTRO_SIN_NOMBRE));
            actual.numeroActividades++;
            actual.totalHoras = actual.totalHoras.add(horas);
        }

        BigDecimal contrato = totalContrato != null ? totalContrato : BigDecimal.ZERO;
        List<CentroCostoResumenDTO> resultado = new ArrayList<>();
        for (CentroCostoAcumulado item : acumulados.values()) {
            BigDecimal porcentaje = calcularPorcentaje(item.totalHoras, totalHoras);
            BigDecimal valorAsignado = contrato
                    .multiply(porcentaje)
                    .divide(CIEN, ESCALA_PORCENTAJE, RoundingMode.HALF_UP);
            resultado.add(new CentroCostoResumenDTO(
                    item.idCentroCosto,
                    item.nombre,
                    item.numeroActividades,
                    item.totalHoras,
                    porcentaje,
                    valorAsignado));
        }
        return resultado;
    }

    private List<ComentarioCargaDocenteDTO> listComentarios(Long idCargaDocente) {
        return estadoCargaRepository.findAllByIdCargaDocenteOrderByIdAsc(idCargaDocente).stream()
                .filter(estado -> StringUtils.hasText(estado.getComentario()))
                .map(this::toComentario)
                .toList();
    }

    private ComentarioCargaDocenteDTO toComentario(EstadoCargaEntity estado) {
        return new ComentarioCargaDocenteDTO(
                estado.getId(),
                estado.getComentario().trim(),
                toLocalDateTime(estado.getFecha() != null ? estado.getFecha() : estado.getFechaCambio()));
    }

    private static boolean tieneDetalleAcademico(DetalleCargaDocenteListadoProjection detalle) {
        return StringUtils.hasText(detalle.getNombreUnidadRegional())
                || StringUtils.hasText(detalle.getNombrePrograma())
                || StringUtils.hasText(detalle.getNombreMateria())
                || StringUtils.hasText(detalle.getNombreGrupo());
    }

    private static BigDecimal parseHoras(String horas) {
        if (!StringUtils.hasText(horas)) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(horas.trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            return BigDecimal.ZERO;
        }
    }

    private static BigDecimal calcularPorcentaje(BigDecimal horasCentro, BigDecimal totalHoras) {
        if (totalHoras == null || totalHoras.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(ESCALA_PORCENTAJE);
        }
        return horasCentro
                .multiply(CIEN)
                .divide(totalHoras, ESCALA_PORCENTAJE, RoundingMode.HALF_UP);
    }

    private static String firstNonBlank(String primary, String fallback) {
        return StringUtils.hasText(primary) ? primary : fallback;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static LocalDateTime toLocalDateTime(Date fecha) {
        if (fecha == null) {
            return null;
        }
        if (fecha instanceof java.sql.Timestamp timestamp) {
            return timestamp.toLocalDateTime();
        }
        if (fecha instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate().atStartOfDay();
        }
        return LocalDateTime.ofInstant(fecha.toInstant(), ZoneId.systemDefault());
    }

    private static final class ActividadHorasAcumulado {
        private final String tipo;
        private final String codigo;
        private final String nombre;
        private BigDecimal totalHoras = BigDecimal.ZERO;
        private final List<ActividadDirectaDetalleDTO> detalles = new ArrayList<>();

        private ActividadHorasAcumulado(String tipo, String codigo, String nombre) {
            this.tipo = tipo;
            this.codigo = codigo;
            this.nombre = nombre;
        }
    }

    private static final class CentroCostoAcumulado {
        private final Long idCentroCosto;
        private final String nombre;
        private long numeroActividades;
        private BigDecimal totalHoras = BigDecimal.ZERO;

        private CentroCostoAcumulado(Long idCentroCosto, String nombre) {
            this.idCentroCosto = idCentroCosto;
            this.nombre = nombre;
        }
    }
}
