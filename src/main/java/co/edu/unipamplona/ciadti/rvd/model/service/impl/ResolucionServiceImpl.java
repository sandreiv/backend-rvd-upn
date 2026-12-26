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
import java.util.Objects;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ResolucionDocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ResolucionTipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ResolucionTipoVinculacionMapperImpl;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TotalCargaMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadDirectaDetalleDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadHorasResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.AsignarResolucionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ComentarioCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NumeroResolucionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionDocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalHorasCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorContratacionResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoContratoCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.AdminRestriccionesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DecanoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DocumentoContratoCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.DecanoService;
import co.edu.unipamplona.ciadti.rvd.model.service.ResolucionService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResolucionServiceImpl implements ResolucionService {

    private static final int ESCALA_PORCENTAJE = 2;
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final String CENTRO_SIN_NOMBRE = "Sin nombre";
    private static final String PERFIL_ADMIN_RESOLUCIONES = "ADMIN RESOLUCIONES";
    private static final int MAX_CARGAS_RESOLUCION = 200;
    private static final ObjectMapper JSON = new ObjectMapper();

    private final ConvocatoriaRepository convocatoriaRepository;
    private final DecanoRepository decanoRepository;
    private final AdminRestriccionesRepository adminRestriccionesRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final ResolucionTipoVinculacionMapper resolucionTipoVinculacionMapper;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final CoordinacionRepository coordinacionRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final TotalCargaMapper totalCargaMapper;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final ResolucionDocenteCargaMapper resolucionDocenteCargaMapper;
    private final EstadoCargaRepository estadoCargaRepository;
    private final TransicionCargaService transicionCargaService;
    private final DocumentoContratoCargaDocenteRepository documentoContratoCargaDocenteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findParentCoordinations(Long idConvocatoria, Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }
        if (idConvocatoria != null
            && !convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(idConvocatoria, idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no pertenece al periodo indicado");
        }

        return coordinacionMapper.toDtoList(
                adminRestriccionesRepository.findParentCoordinations(
                        idPeriodoUniversidad, idConvocatoria));
    }

    public ResolucionTipoVinculacionListadoDTO findLinkageTypesWithProfessorsByCallAndCoordination(Long idConvocatoria, List<Long> idsCoordinacion) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no existe");
        }
        if (idsCoordinacion == null || idsCoordinacion.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe seleccionar al menos una facultad");
        }
        List<Long> idsCoordinacionesValidas = idsCoordinacion.stream()
            .filter(Objects::nonNull)
            .distinct()
            .toList();

        if (idsCoordinacionesValidas.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe seleccionar al menos una facultad");
        }

        for (Long idCoordinacion : idsCoordinacionesValidas) {
            if (!coordinacionRepository.existsById(idCoordinacion)) {
                throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "La coordinación con ID " + idCoordinacion + " no existe"
                );
            }
        }

        List<Long> idsEstados = idsEstadosActivosDelPerfil(PERFIL_ADMIN_RESOLUCIONES);
        if (idsEstados.isEmpty()) {
            return new ResolucionTipoVinculacionListadoDTO(List.of());
        }

        List<ResolucionDocenteCargaDTO> docentes = resolucionDocenteCargaMapper.toDtoList(
            adminRestriccionesRepository.findProfessorsByConvocatoriaAndCoordinacionAndEstados(idConvocatoria, idsCoordinacionesValidas, idsEstados));
        Map<Long, List<ResolucionDocenteCargaDTO>> docentesPorTipo = docentes.stream()
            .filter(docente -> docente.idTipoVinculacionConvocatoria() != null)
            .collect(Collectors.groupingBy(
                ResolucionDocenteCargaDTO::idTipoVinculacionConvocatoria,
                LinkedHashMap::new,
                Collectors.toList()));

        return resolucionTipoVinculacionMapper.toListadoDto(
            adminRestriccionesRepository.findNormaLinkageTypesWithProfessorsByCallAndConvocatoriaAndEstadosForResolutions(idConvocatoria, idsCoordinacionesValidas, idsEstados),
            docentesPorTipo
        );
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
    @Transactional
    public void assignResolutionsNumbers(AsignarResolucionFormularioDTO dto) {
        validarFormularioAsignacion(dto);

        List<Long> idsCargaDocente = dto.docentes().stream()
            .map(NumeroResolucionDocenteDTO::idCargaDocente)
            .toList();

        List<CargaDocenteEntity> cargas = cargaDocenteRepository.findAllById(idsCargaDocente);
        if (cargas.size() != idsCargaDocente.size()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Algunas cargas docentes no existen."
            );
        }
        if (documentoContratoCargaDocenteRepository.existsByIdCargaDocenteIn(idsCargaDocente)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Algunas cargas docentes ya tienen un documento de contrato asociado."
            );
        }

        List<DocumentoContratoCargaDocenteEntity> documentos = dto.docentes()
            .stream()
            .map(docente -> crearDocumentoResolucion(docente, dto))
            .toList();

        documentoContratoCargaDocenteRepository.saveAll(documentos);
    }    

    @Override
    @Transactional
    public void removeResolutionNumber(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No existe la carga docente con id " + idCargaDocente);
        }
        
        DocumentoContratoCargaDocenteEntity documentoCarga = documentoContratoCargaDocenteRepository.findByIdCargaDocente(idCargaDocente)
            .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe un documento de contrato para la carga docente con id " + idCargaDocente));

        if (documentoCarga.getIdDocumentoVinculacion() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente ya tiene un documento generado. No es posible eliminar el número de resolución");
        }
        
        documentoContratoCargaDocenteRepository.delete(documentoCarga);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextLoadStates(Long idEstado) {
        return transicionCargaService.listNextStates(idEstado, PERFIL_ADMIN_RESOLUCIONES);
    }













    private DocumentoContratoCargaDocenteEntity crearDocumentoResolucion(NumeroResolucionDocenteDTO docente, AsignarResolucionFormularioDTO dto) {
        DocumentoContratoCargaDocenteEntity documento = new DocumentoContratoCargaDocenteEntity();

        documento.setIdCargaDocente(docente.idCargaDocente());
        documento.setData(construirDataResolucion(docente, dto));
        documento.setFechaCambio(new Date());
        documento.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));

        return documento;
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

    private List<Long> idsEstadosActivosDelPerfil(String nombrePerfil) {
        PerfilEntity perfil = perfilRepository.findByNombreIgnoreCase(nombrePerfil)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el perfil con nombre " + nombrePerfil));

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
        private final String nombre;
        private long numeroActividades;
        private BigDecimal totalHoras = BigDecimal.ZERO;

        private CentroCostoAcumulado(Long idCentroCosto, String nombre) {
            this.idCentroCosto = idCentroCosto;
            this.nombre = nombre;
        }
    }

    private void validarFormularioAsignacion(AsignarResolucionFormularioDTO dto) {
        if (dto == null || dto.docentes() == null || dto.docentes().isEmpty()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Debe seleccionar al menos una carga docente."
            );
        }

        if (dto.docentes().size() > MAX_CARGAS_RESOLUCION) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "No se pueden asignar resoluciones a más de "
                    + MAX_CARGAS_RESOLUCION + " cargas docentes."
            );
        }

        if (dto.fechaExpedicion() == null
            || dto.fechaInicio() == null
            || dto.fechaFin() == null) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Las fechas de la resolución son obligatorias."
            );
        }

        if (dto.fechaFin().isBefore(dto.fechaInicio())) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "La fecha de finalización no puede ser anterior a la fecha de inicio."
            );
        }

        if (dto.docentes().stream().anyMatch(docente ->
                docente == null
                || docente.idCargaDocente() == null
                || docente.numeroResolucion() == null
                || docente.numeroResolucion().isBlank())) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Todas las cargas docentes deben tener un ID y un número de resolución."
            );
        }

        long cantidadIds = dto.docentes().stream()
            .map(NumeroResolucionDocenteDTO::idCargaDocente)
            .distinct()
            .count();

        if (cantidadIds != dto.docentes().size()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "No se permiten cargas docentes duplicadas."
            );
        }
    }

    private String construirDataResolucion(NumeroResolucionDocenteDTO docente, AsignarResolucionFormularioDTO dto) {
        ObjectNode raiz = JSON.createObjectNode();

        ObjectNode resolucion = raiz.putObject("resolucion");

        resolucion.put("numero", docente.numeroResolucion());
        resolucion.put("fechaInicio", dto.fechaInicio().toString());
        resolucion.put("fechaFin", dto.fechaFin().toString());
        resolucion.put("fechaExpedicion", dto.fechaExpedicion().toString());

        raiz.putObject("contrato");

        ObjectNode plantilla = raiz.putObject("plantilla");

        plantilla.putNull("tipoPlanilla");
        plantilla.putNull("tipoVinculacion");
        plantilla.put("numeroResolucion", docente.numeroResolucion());
        plantilla.putNull("anioVigencia");

        plantilla.put("fechaInicio", dto.fechaInicio().toString());
        plantilla.put("fechaFin", dto.fechaFin().toString());
        plantilla.put("fechaExpedicion", dto.fechaExpedicion().toString());

        plantilla.putNull("numeroCiarp");
        plantilla.putNull("fechaCiarp");
        plantilla.putNull("numeroCdp");
        plantilla.putNull("fechaCdp");
        // De momento String pero falta preguntar
        plantilla.putNull("firmas");

        plantilla.putObject("datosAcademicos");

        raiz.putNull("ubicacion");

        try {
            return JSON.writeValueAsString(raiz);
        } catch (JsonProcessingException ex) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "No se pudo construir la información de la resolución."
            );
        }
    }
}
