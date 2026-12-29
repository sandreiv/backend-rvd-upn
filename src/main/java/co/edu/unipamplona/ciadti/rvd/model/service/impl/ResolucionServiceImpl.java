package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.money;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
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
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import co.edu.unipamplona.ciadti.rvd.config.security.AuthUserDetails;
import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ResolucionDocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ResolucionTipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadDirectaDetalleDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadHorasResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.AsignarResolucionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CatalogoAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ComentarioCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FechasNormaResolucionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FirmasNormaResolucionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GenerarNormaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GenerarNormaPdfDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NumeroResolucionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionCatalogosDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionDocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResolucionTipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorContratacionResumenDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoContratoCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoVinculacionEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.NormaGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaNormaDocumentoGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaNormaDocumentoGeneralEntityId;
import co.edu.unipamplona.ciadti.rvd.model.enums.TipoPlantillaEnum;
import co.edu.unipamplona.ciadti.rvd.model.repository.AdminRestriccionesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DecanoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DocumentoContratoCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DocumentoVinculacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EntidadEmisoraGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.NormaGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaNormaDocumentoGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoNormaGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DatosAcademicosResolucionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.ResolucionService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.report.ResolucionVinculacionPdfExporter;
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
    private static final int LONGITUD_REGISTRADOPOR = 30;
    private static final int MAX_CARGAS_RESOLUCION = 200;
    private static final String ESTADO_ACTIVO = "1";
    private static final String ESTADO_INACTIVO = "0";
    private static final ObjectMapper JSON = new ObjectMapper();

    private final ConvocatoriaRepository convocatoriaRepository;
    private final DecanoRepository decanoRepository;
    private final AdminRestriccionesRepository adminRestriccionesRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final ResolucionTipoVinculacionMapper resolucionTipoVinculacionMapper;
    private final CoordinacionRepository coordinacionRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final ResolucionDocenteCargaMapper resolucionDocenteCargaMapper;
    private final EstadoCargaRepository estadoCargaRepository;
    private final TransicionCargaService transicionCargaService;
    private final DocumentoContratoCargaDocenteRepository documentoContratoCargaDocenteRepository;
    private final TipoNormaGeneralRepository tipoNormaGeneralRepository;
    private final EntidadEmisoraGeneralRepository entidadEmisoraGeneralRepository;
    private final NormaGeneralRepository normaGeneralRepository;
    private final DocumentoVinculacionRepository documentoVinculacionRepository;
    private final PersonaNormaDocumentoGeneralRepository personaNormaDocumentoGeneralRepository;
    private final ResolucionVinculacionPdfExporter resolucionVinculacionPdfExporter;

    private record GrupoFechasKey(
        LocalDate fechaInicio,
        LocalDate fechaFin
    ) {}
    
    private record DocenteNormaContexto(
        FechasNormaResolucionDocenteDTO docente,
        CargaDocenteEntity carga,
        DocumentoContratoCargaDocenteEntity documento
    ) {}

    @Override
    @Transactional(readOnly = true)
    public ResolucionCatalogosDTO getCatalogs() {
        ResolucionCatalogosDTO result = new ResolucionCatalogosDTO(
            mapCatalog(tipoNormaGeneralRepository.findAdministrationOptions()),
            mapCatalog(entidadEmisoraGeneralRepository.findAdministrationOptions())
        );

        return result;
    }
    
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
    @Transactional
    public void generateNormDocument(GenerarNormaFormularioDTO dto) {
        validarFormularioGeneracionNorma(dto);
        validarCatalogosNorma(dto);

        List<Long> idsCargas = dto.docentes()
            .stream()
            .map(FechasNormaResolucionDocenteDTO::idCargaDocente)
            .toList();
        
        Map<Long, CargaDocenteEntity> cargas = cargarYValidarCargas(idsCargas);
        Map<Long, DocumentoContratoCargaDocenteEntity> documentos = cargarYValidarDocumentos(idsCargas);

        List<DocenteNormaContexto> contextos = dto.docentes()
            .stream()
            .map(docente -> new DocenteNormaContexto(
                docente,
                cargas.get(docente.idCargaDocente()),
                documentos.get(docente.idCargaDocente())
            ))
            .toList();
        
        DocumentoVinculacionEntity vinculacion = obtenerOCrearNormaYVinculacion(dto);

        crearRelacionesPersonasNormas(contextos, vinculacion);

        actualizarDocumentosCargas(dto, contextos, vinculacion);


        // Generar el archivo pdf
        GenerarNormaPdfDTO datosPdf = construirDatosPdf(contextos);

        byte[] pdf = resolucionVinculacionPdfExporter.export(datosPdf);
    }

    @Override
    @Transactional
    public void removeNormDocument(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }

        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
            .orElseThrow(() -> new ApiException(
                HttpStatus.BAD_REQUEST,
                "No existe la carga docente con id " + idCargaDocente
            ));
        
        DocumentoContratoCargaDocenteEntity documentoCarga = documentoContratoCargaDocenteRepository.findByIdCargaDocente(idCargaDocente)
            .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe un documento de contrato para la carga docente con id " + idCargaDocente));

        Long idDocumentoVinculacion = documentoCarga.getIdDocumentoVinculacion();
        if (idDocumentoVinculacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente no tiene un documento generado. No es posible eliminar el documento de su norma");
        }

        DocumentoVinculacionEntity vinculacion = documentoVinculacionRepository.findById(idDocumentoVinculacion)
            .orElseThrow(() -> new ApiException(
                HttpStatus.NOT_FOUND,
                "No existe el documento de vinculación asociado a la carga docente."
            ));
        
        Long idNormaGeneral = vinculacion.getIdNormaGeneral();
        Long idPersonaGeneral = cargaDocente.getIdPersonaGeneral();
        if (idNormaGeneral == null || idPersonaGeneral == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No fue posible identificar la persona o la norma asociada al documento.");
        }

        eliminarRelacionPersonaNormaDocumentoGeneral(idPersonaGeneral, idNormaGeneral);

        boolean doviCompartido = documentoContratoCargaDocenteRepository.countByIdDocumentoVinculacion(idDocumentoVinculacion) > 1;

        // Si ninguna otra carga utiliza el mismo DOVI, se borra el registro DOCUMENTOVINCULACION y NORMAGENERAL
        if (!doviCompartido) {
            documentoVinculacionRepository.delete(vinculacion);

            boolean normaCompartida = documentoVinculacionRepository.existsByIdNormaGeneral(idNormaGeneral);
            if (!normaCompartida) {
                normaGeneralRepository.deleteById(idNormaGeneral);
            }
        }

        documentoCarga.setIdDocumentoVinculacion(null);
        documentoCarga.setData(restaurarDataResolucion(documentoCarga.getData()));
        documentoCarga.setFechaCambio(new Date());
        documentoCarga.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));

        documentoContratoCargaDocenteRepository.save(documentoCarga);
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

    private List<CatalogoAdministracionDTO> mapCatalog(List<CatalogoAdministracionProjection> projections) {
        return projections
            .stream()
            .map(item -> new CatalogoAdministracionDTO(item.getId(), item.getLabel(), item.getCodigo()))
            .toList();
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

        plantilla.putNull("tipoPlantilla");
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
        plantilla.putArray("firmas");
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

    private void validarFormularioGeneracionNorma(GenerarNormaFormularioDTO dto) {
        if (dto == null || dto.docentes() == null || dto.docentes().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe seleccionar al menos una carga docente.");
        }

        if (dto.firmas() == null || dto.firmas().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe seleccionar al menos una firma para el documento.");
        }

        if (dto.docentes().size() > MAX_CARGAS_RESOLUCION) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "No se pueden generar normas para más de "
                    + MAX_CARGAS_RESOLUCION + " cargas docentes."
            );
        }

        if (!StringUtils.hasText(dto.nombrePlantilla())
            || dto.anioVigencia() == null
            || dto.anioVigencia() < 1
            || dto.idTipoNormaGeneral() == null
            || dto.idEntidadEmisora() == null
            || dto.fechaCiarp() == null
            || !StringUtils.hasText(dto.numeroCiarp())
            || dto.fechaCdp() == null
            || !StringUtils.hasText(dto.numeroCdp())
            || !StringUtils.hasText(dto.descripcion())
            || !StringUtils.hasText(dto.numeroNorma())
            || dto.fechaExpedicion() == null
            || dto.fechaInicioVigencia() == null
            || dto.fechaFinVigencia() == null) {

            throw new ApiException(HttpStatus.BAD_REQUEST, "Todos los campos obligatorios para generar la norma deben estar completos.");
        }

        if (dto.firmas().stream().anyMatch(firma ->
            firma == null
            || firma.rol() == null
            || firma.nombre() == null
        )) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cada firma debe tener rol y nombre.");
        }

        if (dto.docentes().stream().anyMatch(docente ->
            docente == null
            || docente.idCargaDocente() == null
            || docente.fechaInicio() == null
            || docente.fechaFin() == null
        )) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cada docente debe tener una carga y sus fechas de vigencia.");
        }

        if (dto.fechaFinVigencia().isBefore(dto.fechaInicioVigencia())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha de finalización de vigencia de la norma no puede ser anterior a la fecha de inicio.");
        }

        if (dto.docentes().stream().anyMatch(docente ->
            docente.fechaFin().isBefore(docente.fechaInicio())
        )) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La fecha de finalización no puede ser anterior a la fecha de inicio.");
        }

        long cantidadIds = dto.docentes()
            .stream()
            .map(FechasNormaResolucionDocenteDTO::idCargaDocente)
            .distinct()
            .count();

        if (cantidadIds != dto.docentes().size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se permiten cargas docentes duplicadas.");
        }
    }

    private void validarCatalogosNorma(GenerarNormaFormularioDTO dto) {
        if (!tipoNormaGeneralRepository.existsById(dto.idTipoNormaGeneral())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de norma general seleccionado no existe.");
        }

        if (!entidadEmisoraGeneralRepository.existsById(dto.idEntidadEmisora())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La entidad emisora seleccionada no existe.");
        }
    }

    private Map<Long, CargaDocenteEntity> cargarYValidarCargas(List<Long> idsCargas) {
        List<CargaDocenteEntity> cargas = cargaDocenteRepository.findAllById(idsCargas);

        if (cargas.size() != idsCargas.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Algunas cargas docentes seleccionadas no existen.");
        }

        return cargas
            .stream()
            .collect(Collectors.toMap(
                CargaDocenteEntity::getId,
                carga -> carga
            ));
    }

    private Map<Long, DocumentoContratoCargaDocenteEntity> cargarYValidarDocumentos(List<Long> idsCargas) {
        List<DocumentoContratoCargaDocenteEntity> documentos = documentoContratoCargaDocenteRepository.findAllByIdCargaDocenteIn(idsCargas);

        if (documentos.size() != idsCargas.size()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Todas las cargas docentes deben tener un documento de contrato asociado.");
        }

        if (documentos.stream().anyMatch(
            documento -> documento.getIdDocumentoVinculacion() != null
        )) {
            throw new ApiException(HttpStatus.CONFLICT, "Una o varias cargas docentes ya tienen una norma vinculada.");
        }

        return documentos
            .stream()
            .collect(Collectors.toMap(
                DocumentoContratoCargaDocenteEntity::getIdCargaDocente,
                documento -> documento
            ));
    }

    private DocumentoVinculacionEntity obtenerOCrearNormaYVinculacion(GenerarNormaFormularioDTO dto) {
        NormaGeneralEntity norma = normaGeneralRepository.findNormForResolutionByUniqueGroup(
            dto.idEntidadEmisora(),
            dto.idTipoNormaGeneral(),
            dto.numeroNorma().trim(),
            java.sql.Date.valueOf(dto.fechaExpedicion()),
            java.sql.Date.valueOf(dto.fechaInicioVigencia()),
            java.sql.Date.valueOf(dto.fechaFinVigencia())
        ).orElseGet(() -> crearNormaGeneral(dto));

        return obtenerOCrearDocumentoVinculacion(norma.getId());
    }

    private NormaGeneralEntity crearNormaGeneral(GenerarNormaFormularioDTO dto) {
        AuthUserDetails usuario = requireUsuario();
        NormaGeneralEntity norma = new NormaGeneralEntity();

        norma.setNumero(dto.numeroNorma().trim());
        norma.setDescripcion(dto.descripcion().trim());

        norma.setFechaExpedicion(java.sql.Date.valueOf(dto.fechaExpedicion()));
        norma.setFechaInicioVigencia(java.sql.Date.valueOf(dto.fechaInicioVigencia()));
        norma.setFechaFinVigencia(java.sql.Date.valueOf(dto.fechaFinVigencia()));

        norma.setIdEntidadEmisoraGeneral(dto.idEntidadEmisora());
        norma.setVigente(ESTADO_ACTIVO);
        norma.setIdTipoNormaGeneral(dto.idTipoNormaGeneral());

        norma.setFechaCambio(new Date());
        norma.setRegistradoPor(formatRegistradoPor(usuario.getIdPersonaGeneral(), LONGITUD_REGISTRADOPOR));

        norma.setRestringido(ESTADO_INACTIVO);

        return normaGeneralRepository.save(norma);
    }

    private DocumentoVinculacionEntity obtenerOCrearDocumentoVinculacion(Long idNormaGeneral) {
        AuthUserDetails usuario = requireUsuario();

        return documentoVinculacionRepository.findByIdNormaGeneral(idNormaGeneral)
        .orElseGet(() -> {
            DocumentoVinculacionEntity vinculacion = new DocumentoVinculacionEntity();

            vinculacion.setIdNormaGeneral(idNormaGeneral);
            vinculacion.setIdContrato(null);
            vinculacion.setFechaCambio(new Date());
            vinculacion.setRegistradoPor(formatRegistradoPor(usuario.getIdPersonaGeneral(), LONGITUD_REGISTRADOPOR));

            return documentoVinculacionRepository.save(vinculacion);
        });
    }

    private void crearRelacionesPersonasNormas(List<DocenteNormaContexto> contextos, DocumentoVinculacionEntity vinculacion) {
        AuthUserDetails usuario = requireUsuario();
        Long idNorma = vinculacion.getIdNormaGeneral();

        Map<PersonaNormaDocumentoGeneralEntityId, PersonaNormaDocumentoGeneralEntity> relaciones = new LinkedHashMap<>();

        for (DocenteNormaContexto contexto : contextos) {
            Long idPersona = contexto.carga().getIdPersonaGeneral();

            if (idPersona == null) {
                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La carga docente " + contexto.carga().getId()
                        + " no tiene una persona asociada."
                );
            }

            PersonaNormaDocumentoGeneralEntityId id = new PersonaNormaDocumentoGeneralEntityId();

            id.setIdPersonaGeneral(idPersona);
            id.setIdNormaGeneral(idNorma);
            id.setIdDocu(0L);

            if (relaciones.containsKey(id)
                || personaNormaDocumentoGeneralRepository.existsById(id)) {
                continue;
            }

            PersonaNormaDocumentoGeneralEntity relacion = new PersonaNormaDocumentoGeneralEntity();

            relacion.setIdPersonaGeneral(idPersona);
            relacion.setIdNormaGeneral(idNorma);
            relacion.setIdDocu(0L);
            relacion.setFechaCambio(new Date());
            relacion.setRegistradoPor(formatRegistradoPor(usuario.getIdPersonaGeneral(), LONGITUD_REGISTRADOPOR));

            relaciones.put(id, relacion);
        }

        if (!relaciones.isEmpty()) {
            personaNormaDocumentoGeneralRepository.saveAll(relaciones.values());
        }
    }

    private void actualizarDocumentosCargas(
        GenerarNormaFormularioDTO dto,
        List<DocenteNormaContexto> contextos,
        DocumentoVinculacionEntity vinculacion
    ) {
        List<DocumentoContratoCargaDocenteEntity> documentosActualizados = new ArrayList<>();

        for (DocenteNormaContexto contexto : contextos) {
            DocumentoContratoCargaDocenteEntity documento = contexto.documento();

            documento.setIdDocumentoVinculacion(vinculacion.getId());

            documento.setData(actualizarDataResolucion(
                documento.getData(),
                dto,
                contexto
            ));

            documento.setFechaCambio(new Date());
            documento.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
            documentosActualizados.add(documento);
        }

        documentoContratoCargaDocenteRepository.saveAll(documentosActualizados);
    }

    private String actualizarDataResolucion(
        String data,
        GenerarNormaFormularioDTO dto,
        DocenteNormaContexto contexto
    ) {
        try {
            if (!StringUtils.hasText(data)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El documento de contrato no contiene información JSON.");
            }

            JsonNode json = JSON.readTree(data);

            if (json == null || !json.isObject()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La información del documento de contrato no tiene una estructura válida.");
            }

            ObjectNode raiz = (ObjectNode) json;

            ObjectNode plantilla = obtenerObjeto(raiz, "plantilla");

            plantilla.put("tipoPlantilla", dto.nombrePlantilla());
            plantilla.put("tipoVinculacion", obtenerTipoVinculacion(dto.nombrePlantilla()));
            plantilla.put("anioVigencia", dto.anioVigencia());

            plantilla.put("fechaInicio", contexto.docente.fechaInicio().toString());
            plantilla.put("fechaFin", contexto.docente.fechaFin().toString());

            plantilla.put("numeroCiarp", dto.numeroCiarp().trim());
            plantilla.put("fechaCiarp", dto.fechaCiarp().toString());

            plantilla.put("numeroCdp", dto.numeroCdp().trim());
            plantilla.put("fechaCdp", dto.fechaCdp().toString());

            plantilla.set("firmas", construirFirmas(dto.firmas()));
            
            plantilla.set("datosAcademicos", construirDatosAcademicos(contexto));

            // Falta la ubicacion

            return JSON.writeValueAsString(raiz);

        } catch (JsonProcessingException ex) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "No se pudo actualizar la información JSON del documento de contrato."
            );
        }
    }

    private ObjectNode obtenerObjeto(ObjectNode raiz, String propiedad) {
        JsonNode nodo = raiz.get(propiedad);

        if (nodo == null || nodo.isNull()) {
            return raiz.putObject(propiedad);
        }

        if (!nodo.isObject()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "La propiedad '" + propiedad + "' del documento no tiene una estructura válida."
            );
        }

        return (ObjectNode) nodo;
    }

    private String obtenerTipoVinculacion(String nombrePlantilla) {
        try {
            return TipoPlantillaEnum
                .fromValue(nombrePlantilla)
                .getTipoVinculacion();
        } catch (IllegalArgumentException ex) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
            );
        }
    }

    private ObjectNode construirDatosAcademicos(DocenteNormaContexto contexto) {
        Long idCargaDocente = contexto.carga().getId();

        DatosAcademicosResolucionProjection academicos =
            adminRestriccionesRepository.findAcademicDataForResolutionByIdCargaDocente(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró la información académica de la carga docente "
                        + idCargaDocente
                ));

        Collection<DetalleCargaDocenteListadoProjection> detalles = loadDetallesUnicosByCargaDocente(idCargaDocente).values();
        List<CentroCostoResumenDTO> centrosCosto = buildCostCenters(
            detalles,
            contexto.carga().getTotalContrato()
        );

        ObjectNode datos = JSON.createObjectNode();

        datos.put("facultad", academicos.getFacultad());
        datos.put("departamento", academicos.getDepartamento());
        datos.put("documento", academicos.getDocumentoIdentidad());
        datos.put("nombreCompleto", academicos.getNombreCompleto());
        datos.put("categoria", academicos.getCategoria());

        ArrayNode centros = datos.putArray("centrosCosto");

        BigDecimal totalHoras = BigDecimal.ZERO;

        for (CentroCostoResumenDTO centro : centrosCosto) {
            ObjectNode item = centros.addObject();

            if (centro.idCentroCosto() != null) {
                item.put("id", centro.idCentroCosto());
            } else {
                item.putNull("id");
            }

            if (centro.codigo() != null) {
                item.put("codigo", centro.codigo());
            } else {
                item.putNull("codigo");
            }

            BigDecimal horas = centro.totalHoras() != null
                ? centro.totalHoras()
                : BigDecimal.ZERO;

            item.put("horas", horas);

            totalHoras = totalHoras.add(horas);
        }

        datos.put("totalHorasCentrosCosto", totalHoras);

        return datos;
    }

    private ArrayNode construirFirmas(List<FirmasNormaResolucionDocenteDTO> firmas) {
        ArrayNode resultado = JSON.createArrayNode();

        for (FirmasNormaResolucionDocenteDTO firma : firmas) {
            ObjectNode item = resultado.addObject();

            item.put("rol", firma.rol());
            item.put("nombre", firma.nombre());
            item.put("funcion", firma.funcion());
            item.put("ruta", firma.rutaArchivo());
        }

        return resultado;
    }

    private void eliminarRelacionPersonaNormaDocumentoGeneral(Long idPersonaGeneral, Long idNormaGeneral) {
        PersonaNormaDocumentoGeneralEntityId id = new PersonaNormaDocumentoGeneralEntityId();

        id.setIdPersonaGeneral(idPersonaGeneral);
        id.setIdNormaGeneral(idNormaGeneral);
        id.setIdDocu(0L);

        personaNormaDocumentoGeneralRepository.deleteById(id);
    }

    private String restaurarDataResolucion(String data) {
        try {
            if (!StringUtils.hasText(data)) {
                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El documento de contrato no contiene información JSON."
                );
            }

            JsonNode json = JSON.readTree(data);

            if (json == null || !json.isObject()) {
                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La información del documento de contrato no tiene una estructura válida."
                );
            }

            ObjectNode raiz = (ObjectNode) json;

            JsonNode resolucionNode = raiz.get("resolucion");

            if (resolucionNode == null || !resolucionNode.isObject()) {
                throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El documento de contrato no contiene información válida de la resolución."
                );
            }

            ObjectNode resolucion = (ObjectNode) resolucionNode;

            ObjectNode plantilla = JSON.createObjectNode();

            plantilla.putNull("tipoPlantilla");
            plantilla.putNull("tipoVinculacion");
            copiarPropiedad(resolucion, plantilla, "numero", "numeroResolucion");
            plantilla.putNull("anioVigencia");

            copiarPropiedad(resolucion, plantilla, "fechaInicio", "fechaInicio");
            copiarPropiedad(resolucion, plantilla, "fechaFin", "fechaFin");
            copiarPropiedad(resolucion, plantilla, "fechaExpedicion", "fechaExpedicion");

            plantilla.putNull("numeroCiarp");
            plantilla.putNull("fechaCiarp");
            plantilla.putNull("numeroCdp");
            plantilla.putNull("fechaCdp");
            plantilla.putArray("firmas");
            plantilla.putObject("datosAcademicos");

            // Falta eliminar la ubicacion y su documento

            raiz.set("plantilla", plantilla);

            return JSON.writeValueAsString(raiz);
            
        } catch (JsonProcessingException ex) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "No se pudo restaurar la información JSON del documento de contrato."
            );
        }
    }

    private void copiarPropiedad(ObjectNode origen, ObjectNode destino, String propiedadOrigen, String propiedadDestino) {
        JsonNode valor = origen.get(propiedadOrigen);

        if (valor == null) {
            destino.putNull(propiedadDestino);
            return;
        }

        destino.set(propiedadDestino, valor.deepCopy());
    }

    private GenerarNormaPdfDTO construirDatosPdf(List<DocenteNormaContexto> contextos) {
        Map<GrupoFechasKey, List<GenerarNormaPdfDTO.DocenteVinculadoDTO>> grupos = new LinkedHashMap<>();

        JsonNode resolucionBase = null;
        JsonNode plantillaBase = null;

        for (DocenteNormaContexto contexto : contextos) {
            JsonNode raiz = leerDataResolucion(contexto.documento().getData());

            JsonNode resolucion = raiz.path("resolucion");
            JsonNode plantilla = raiz.path("plantilla");

            if (resolucionBase == null) {
                resolucionBase = resolucion;
                plantillaBase = plantilla;
            }

            LocalDate fechaInicio = fecha(plantilla, "fechaInicio");
            LocalDate fechaFin = fecha(plantilla, "fechaFin");

            if (fechaInicio == null || fechaFin == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Un docente no tiene fechas de vinculación válidas.");
            }

            GrupoFechasKey clave = new GrupoFechasKey(fechaInicio, fechaFin);

            grupos.computeIfAbsent(clave, ignored -> new ArrayList<>())
                .add(construirDocentePdf(plantilla.path("datosAcademicos")));
        }

        if (resolucionBase == null || plantillaBase == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No fue posible construir la información de la resolución.");
        }

        List<GenerarNormaPdfDTO.GrupoVinculacionFechasDTO> fechas = grupos.entrySet()
            .stream()
            .map(entry -> new GenerarNormaPdfDTO.GrupoVinculacionFechasDTO(
                entry.getKey().fechaInicio(),
                entry.getKey().fechaFin(),
                entry.getValue()
            ))
            .toList();

        return new GenerarNormaPdfDTO(
            plantillaBase.path("anioVigencia").asInt(),
            texto(plantillaBase, "tipoVinculacion"),
            fecha(plantillaBase, "fechaCiarp"),
            texto(plantillaBase, "numeroCiarp"),
            fecha(plantillaBase, "fechaCdp"),
            texto(plantillaBase, "numeroCdp"),
            texto(resolucionBase, "numero"),
            fecha(resolucionBase, "fechaExpedicion"),
            construirFirmantesPdf(plantillaBase.path("firmas")),
            fechas
        );
    }

    private JsonNode leerDataResolucion(String data) {
        try {
            if (!StringUtils.hasText(data)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El documento de contrato no contiene información JSON.");
            }

            JsonNode raiz = JSON.readTree(data);

            if (raiz == null
                || !raiz.isObject()
                || !raiz.path("resolucion").isObject()
                || !raiz.path("plantilla").isObject()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La información del documento no tiene una estructura válida.");
            }

            return raiz;

        } catch (JsonProcessingException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No fue posible leer la información del documento.");
        }
    }

    private GenerarNormaPdfDTO.DocenteVinculadoDTO construirDocentePdf(JsonNode datos) {
        if (!datos.isObject()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se encontró información académica válida para un docente.");
        }

        List<GenerarNormaPdfDTO.CentroCostoVinculacionDTO> centros = new ArrayList<>();

        JsonNode centrosNode = datos.path("centrosCosto");

        if (centrosNode.isArray()) {
            for (JsonNode centro : centrosNode) {
                centros.add(
                    new GenerarNormaPdfDTO.CentroCostoVinculacionDTO(
                        texto(centro, "codigo"),
                        decimal(centro.path("horas"))
                    )
                );
            }
        }

        return new GenerarNormaPdfDTO.DocenteVinculadoDTO(
            texto(datos, "documento"),
            texto(datos, "nombreCompleto"),
            texto(datos, "facultad"),
            texto(datos, "departamento"),
            texto(datos, "categoria"),
            centros,
            decimal(datos.path("totalHorasCentrosCosto"))
        );
    }

    private List<GenerarNormaPdfDTO.FirmanteResolucionDTO> construirFirmantesPdf(JsonNode firmas) {
        if (!firmas.isArray()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se encontró una lista válida de firmantes para la resolución.");
        }

        List<GenerarNormaPdfDTO.FirmanteResolucionDTO> resultado = new ArrayList<>();

        for (JsonNode firma : firmas) {
            resultado.add(
                new GenerarNormaPdfDTO.FirmanteResolucionDTO(
                    texto(firma, "rol"),
                    texto(firma, "nombre"),
                    texto(firma, "funcion"),
                    texto(firma, "ruta")
                )
            );
        }

        if (resultado.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La resolución debe tener al menos un firmante.");
        }

        return resultado;
    }



    private AuthUserDetails requireUsuario() {
        try {
            AuthUserDetails usuario = SecurityUtils.requireUser();
            if (usuario.getIdPersonaGeneral() == null) {
                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "El token no trae idPersona para registrar el contratante");
            }
            return usuario;
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
    }

    private String formatRegistradoPor(Long valor, int longitud) {
        return valor != null ? String.valueOf(valor) : null;
    }

    private String texto(JsonNode nodo, String propiedad) {
        JsonNode valor = nodo.path(propiedad);

        return valor.isMissingNode() || valor.isNull()
            ? null
            : valor.asText();
    }

    private LocalDate fecha(JsonNode nodo, String propiedad) {
        String valor = texto(nodo, propiedad);

        return StringUtils.hasText(valor)
            ? LocalDate.parse(valor)
            : null;
    }

    private BigDecimal decimal(JsonNode nodo) {
        if (nodo == null || nodo.isNull() || nodo.isMissingNode()) {
            return BigDecimal.ZERO;
        }

        try {
            return nodo.isNumber()
                ? nodo.decimalValue()
                : new BigDecimal(nodo.asText());
        } catch (NumberFormatException ex) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Se encontró un valor numérico inválido en los datos de la resolución."
            );
        }
    }
}
