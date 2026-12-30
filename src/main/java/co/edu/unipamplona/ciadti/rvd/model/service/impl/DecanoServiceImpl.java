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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadDirectaDetalleDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadHorasResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ComentarioCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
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
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.CodigoPerfilEnum;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DecanoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.DecanoService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DecanoServiceImpl implements DecanoService {

    private static final int ESCALA_PORCENTAJE = 2;
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final String CENTRO_SIN_NOMBRE = "Sin nombre";
    private static final String PERFIL_DECANO = CodigoPerfilEnum.DECANO.getCodigo();

    private final ConvocatoriaRepository convocatoriaRepository;
    private final DecanoRepository decanoRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final TipoVinculacionMapper tipoVinculacionMapper;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final CoordinacionRepository coordinacionRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final HorasActividadArbolBuilder horasActividadArbolBuilder;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final DocenteCargaMapper docenteCargaMapper;
    private final EstadoCargaRepository estadoCargaRepository;
    private final TransicionCargaService transicionCargaService;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findChildCoordinationsByDean(Long idConvocatoria, Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }

        Long idPersona = requireIdPersona();

        if (idConvocatoria != null
                && !convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(idConvocatoria, idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no pertenece al periodo indicado");
        }

        return coordinacionMapper.toDtoList(
                decanoRepository.findChildCoordinationsByDean(
                        idPeriodoUniversidad, idConvocatoria, idPersona));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no existe");
        }

        return tipoVinculacionMapper.toListadoDto(
                decanoRepository.findLinkageTypesWithProfessorsByCall(idConvocatoria));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria,
            Long idCoordinacion) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no existe");
        }
        if (idCoordinacion != null) {
            if (!coordinacionRepository.existsById(idCoordinacion)) {
                throw new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la coordinación con id " + idCoordinacion);
            }
            Long idPersona = requireIdPersona();
            if (decanoRepository.findChildCoordinationIdForDean(idPersona, idCoordinacion) == null) {
                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "La coordinación no pertenece al decano autenticado.");
            }
        }

        List<Long> idsEstados = idsEstadosActivosDelPerfil(PERFIL_DECANO);
        if (idsEstados.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }

        List<DocenteCargaDTO> docentes = docenteCargaMapper.toDtoList(
                decanoRepository.findProfessorsByConvocatoriaAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion));
        if (docentes.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }

        Map<Long, List<DocenteCargaDTO>> docentesPorTipo = docentes.stream()
                .filter(docente -> docente.idTipoVinculacionConvocatoria() != null)
                .collect(Collectors.groupingBy(
                        DocenteCargaDTO::idTipoVinculacionConvocatoria,
                        LinkedHashMap::new,
                        Collectors.toList()));

        return tipoVinculacionMapper.toConDocentesListadoDto(
                decanoRepository.findLinkageTypesWithProfessorsByCallAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion),
                docentesPorTipo);
    }

    @Override
    @Transactional(readOnly = true)
    public TotalCargaDTO getCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria) {
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria.");
        }
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación con id " + idCoordinacion);
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria con id " + idConvocatoria);
        }

        Long idPersona = requireIdPersona();
        if (decanoRepository.findChildCoordinationIdForDean(idPersona, idCoordinacion) == null) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La coordinación no pertenece al decano autenticado.");
        }

        TotalCargaProjection totales = cargaDocenteRepository.findTotalsByCoordinacionAndConvocatoria(
                idCoordinacion, idConvocatoria);
        List<TotalHorasCargaDTO> horasPorTipo = horasActividadArbolBuilder.construirArbolHoras(
                detalleCargaDocenteRepository.findHorasPorTipoActividadByCoordinacionAndConvocatoria(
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

    @Override
    @Transactional(readOnly = true)
    public List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria, String nombrePerfil) {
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

    @Override
    @Transactional(readOnly = true)
    public ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }

        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente));

        Long idPersona = requireIdPersona();
        if (cargaDocente.getIdCoordinacion() == null
                || decanoRepository.findChildCoordinationIdForDean(
                        idPersona, cargaDocente.getIdCoordinacion()) == null) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La carga docente no pertenece a una coordinación del decano autenticado.");
        }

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

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextLoadStates(Long idEstado) {
        return transicionCargaService.listNextStates(idEstado, PERFIL_DECANO);
    }

    @Override
    @Transactional
    public void changeProfessorLoadState(CambioEstadoCargaFormularioDTO dto) {
        transicionCargaService.changeLoadState(dto, PERFIL_DECANO, this::validarAlcanceDecano);
    }

    private void validarAlcanceDecano(CargaDocenteEntity carga, EstadosEntity estadoActual, Long idPersona) {

        if (carga.getIdCoordinacion() == null || decanoRepository.findChildCoordinationIdForDean(idPersona, carga.getIdCoordinacion()) == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La carga docente no pertenece a una coordinación del decano autenticado.");
        }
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
            String key = nullToEmpty(codigo) + "|" + nullToEmpty(nombre);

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
                            detalle.getCodigoCentroCosto(),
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
                    .divide(CIEN, 2, RoundingMode.HALF_UP);
            resultado.add(new CentroCostoResumenDTO(
                    item.idCentroCosto,
                    item.codigo,
                    item.nombre,
                    item.numeroActividades,
                    item.totalHoras,
                    porcentaje,
                    valorAsignado));
        }
        return resultado;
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
        if (StringUtils.hasText(primary)) {
            return primary;
        }
        return fallback;
    }

    private static String nullToEmpty(String value) {
        return value == null ? "" : value;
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

    private List<Long> idsEstadosActivosDelPerfil(String codigoPerfil) {
        PerfilEntity perfil = perfilRepository.findByCodigoIgnoreCase(codigoPerfil)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el perfil con código " + codigoPerfil + "."));

        return perfilEstadoRepository.findAllByIdPerfil(perfil.getId()).stream()
                .filter(this::isPerfilEstadoActivo)
                .map(PerfilEstadoEntity::getIdEstado)
                .filter(idEstado -> idEstado != null)
                .distinct()
                .toList();
    }

    private boolean isPerfilEstadoActivo(PerfilEstadoEntity relacion) {
        return relacion != null
                && (relacion.getEstado() == null || "1".equals(relacion.getEstado()));
    }

    private Long requireIdPersona() {
        try {
            return SecurityUtils.requireIdPersona();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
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
        private String codigo;
        private final String nombre;
        private long numeroActividades;
        private BigDecimal totalHoras = BigDecimal.ZERO;

        private CentroCostoAcumulado(Long idCentroCosto, String codigo, String nombre) {
            this.idCentroCosto = idCentroCosto;
            this.codigo = codigo;
            this.nombre = nombre;
        }
    }
}
