package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoUniversidadDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RevisionDocumentosThFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocumentoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.CodigoPerfilEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.EstadoDocumentoEnum;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocumentoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadosRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoDocumentoContratacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.ConvocatoriaPrecargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.PeriodoUniversidadService;
import co.edu.unipamplona.ciadti.rvd.model.service.TalentoHumanoService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.util.EstadoOrdenUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import co.edu.unipamplona.ciadti.rvd.util.SoporteDocumentalMediaUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TalentoHumanoServiceImpl implements TalentoHumanoService {

    private static final String PERFIL_TH = CodigoPerfilEnum.TH.getCodigo();

    private final VerificacionCargaHelper verificacionCargaHelper;
    private final DocumentosContratacionHelper documentosContratacionHelper;
    private final PeriodoUniversidadService periodoUniversidadService;
    private final ConvocatoriaPrecargaService convocatoriaPrecargaService;
    private final TransicionCargaService transicionCargaService;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final CargaDocumentoRepository cargaDocumentoRepository;
    private final EstadosRepository estadosRepository;
    private final TipoDocumentoContratacionRepository tipoDocumentoContratacionRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PeriodoUniversidadDTO> findUniversityPeriods() {
        verificacionCargaHelper.requireActiveProfile(PERFIL_TH);
        return periodoUniversidadService.findUniversityPeriodList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConvocatoriaDTO> findActiveCalls(Long idPeriodoUniversidad) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_TH);
        return convocatoriaPrecargaService.findActivePreloadCalls(idPeriodoUniversidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCoordinations(
            Long idConvocatoria,
            Long idPeriodoUniversidad) {
        List<CoordinacionDTO> coordinaciones =
                verificacionCargaHelper.findAllCoordinationsWithSummary(
                        idConvocatoria,
                        idPeriodoUniversidad,
                        PERFIL_TH);

        Set<Long> idsCoordinacionesVisibles = Set.copyOf(
                cargaDocenteRepository.findCoordinationIdsByCallAndProfile(
                        idConvocatoria,
                        PERFIL_TH));

        return coordinaciones.stream()
                .filter(coordinacion -> idsCoordinacionesVisibles.contains(coordinacion.id()))
                .filter(coordinacion -> coordinacion.resumenVerificacion() != null
                        && coordinacion.resumenVerificacion().docentesPendientes() > 0)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria,
            Long idCoordinacion) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_TH);
        return verificacionCargaHelper.findLinkageTypesWithProfessorsByCall(
                idConvocatoria,
                idCoordinacion,
                PERFIL_TH);
    }

    @Override
    @Transactional(readOnly = true)
    public PublicSupportDocumentsDTO getSupportDocuments(Long idCargaDocente) {
        verificacionCargaHelper.requireVisibleLoad(idCargaDocente, PERFIL_TH);
        return documentosContratacionHelper.listarDocumentosParaRevision(idCargaDocente);
    }

    @Override
    @Transactional(readOnly = true)
    public CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
            Long idCargaDocente,
            String fileId) {
        verificacionCargaHelper.requireVisibleLoad(idCargaDocente, PERFIL_TH);
        return documentosContratacionHelper.getSupportDocumentFile(idCargaDocente, fileId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextLoadStates(Long idEstado) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_TH);
        return transicionCargaService.listNextStates(idEstado, PERFIL_TH);
    }

    @Override
    @Transactional
    public void reviewSupportDocuments(
            Long idCargaDocente,
            RevisionDocumentosThFormularioDTO dto) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (dto == null || dto.idEstado() == null || dto.idEstadoDestino() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El estado actual y el estado destino son obligatorios.");
        }

        verificacionCargaHelper.requireVisibleLoad(idCargaDocente, PERFIL_TH);

        CargaDocenteEntity carga = cargaDocenteRepository.findByIdForUpdate(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente seleccionada."));

        if (!Objects.equals(carga.getIdEstado(), dto.idEstado())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El estado enviado no coincide con el estado actual de la carga.");
        }

        EstadosEntity estadoActual = estadosRepository.findById(carga.getIdEstado())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el estado actual de la carga."));
        EstadosEntity estadoDestino = estadosRepository.findById(dto.idEstadoDestino())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el estado destino indicado."));

        boolean esDevolucion = EstadoOrdenUtils.esRetroceso(
                estadoActual.getOrden(),
                estadoDestino.getOrden());

        List<CargaDocumentoEntity> documentosRegistrados = cargaDocumentoRepository
                .findAllByIdCargaDocenteOrderByIdAsc(idCargaDocente)
                .stream()
                .filter(doc -> doc.getAdjunto() != null && !doc.getAdjunto().isBlank())
                .toList();

        Set<Long> pendientes = documentosRegistrados.stream()
        .filter(doc ->
                EstadoDocumentoEnum.desdeCodigo(doc.getEstado())
                        == EstadoDocumentoEnum.EN_REVISION)
        .map(CargaDocumentoEntity::getId)
        .collect(Collectors.toSet());

        Set<Long> idsAprobadosSolicitados = new HashSet<>();

        if (dto.idsDocumentosAprobados() != null) {

        for (Long id : dto.idsDocumentosAprobados()) {

                if (id == null
                        || !pendientes.contains(id)
                        || !idsAprobadosSolicitados.add(id)) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "Selección inválida. Actualice la revisión.");
                }
        }
        }

        Map<Long, String> notas = new HashMap<>();

        if (dto.observacionesDocumentos() != null) {

        for (var nota : dto.observacionesDocumentos()) {

                if (nota == null
                        || nota.idDocumento() == null
                        || !pendientes.contains(nota.idDocumento())
                        || notas.containsKey(nota.idDocumento())) {

                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Observación duplicada o archivo no pendiente.");
                }

                String texto = nota.observacion() == null
                        ? ""
                        : nota.observacion().strip();

                notas.put(
                        nota.idDocumento(),
                        texto.isEmpty() ? null : texto);
        }
        }

        List<CargaDocumentoEntity> pendientesAprobados = new ArrayList<>();
        List<CargaDocumentoEntity> pendientesRechazados = new ArrayList<>();
        Set<Long> categoriasAprobadas = new HashSet<>();

        for (CargaDocumentoEntity documento : documentosRegistrados) {
            EstadoDocumentoEnum estadoDoc = EstadoDocumentoEnum.desdeCodigo(documento.getEstado());
            if (estadoDoc == EstadoDocumentoEnum.APROBADO) {
                categoriasAprobadas.add(documento.getIdTipoDocumentoContratacion());
            } else if (estadoDoc == EstadoDocumentoEnum.EN_REVISION) {
                if (idsAprobadosSolicitados.contains(documento.getId())) {
                    pendientesAprobados.add(documento);
                    categoriasAprobadas.add(documento.getIdTipoDocumentoContratacion());
                } else {
                    pendientesRechazados.add(documento);
                }
            }
        }

        List<String> obligatoriosSinAprobar = tipoDocumentoContratacionRepository
                .findAllActiveDocumentTypes()
                .stream()
                .filter(tipo -> SoporteDocumentalMediaUtils.INDICADOR_OBLIGATORIO.equals(tipo.getObligatorio()))
                .filter(tipo -> !categoriasAprobadas.contains(tipo.getId()))
                .map(tipo -> tipo.getNombre())
                .toList();

        validarReglasRevision(
                esDevolucion,
                notas,
                pendientesRechazados,
                obligatoriosSinAprobar);

        pendientesAprobados.forEach(
                doc -> doc.setObservacion(
                        notas.get(doc.getId())));

        pendientesRechazados.forEach(
                doc -> doc.setObservacion(
                        notas.get(doc.getId())));

        actualizarEstadosDocumentos(
                pendientesAprobados,
                pendientesRechazados);

        transicionCargaService.changeLoadState(
                new CambioEstadoCargaFormularioDTO(
                        idCargaDocente,
                        dto.idEstado(),
                        dto.idEstadoDestino(),
                        dto.comentario()),
                PERFIL_TH,
                null);

        log.info(
                "reviewSupportDocuments ===> Revisión TH registrada. idCargaDocente={}, idEstadoDestino={}, aprobados={}, rechazados={}",
                idCargaDocente,
                dto.idEstadoDestino(),
                pendientesAprobados.size(),
                pendientesRechazados.size());
    }

    private void validarReglasRevision(
                boolean esDevolucion,
                Map<Long, String> notas,
                List<CargaDocumentoEntity> pendientesRechazados,
                List<String> obligatoriosSinAprobar) {

        if (esDevolucion) {

                for (CargaDocumentoEntity doc : pendientesRechazados) {

                if (!StringUtils.hasText(notas.get(doc.getId()))) {

                        throw new ApiException(
                                HttpStatus.BAD_REQUEST,
                                "Registre una observación para cada archivo que va a rechazar.");
                }
                }

                if (pendientesRechazados.isEmpty()
                        && obligatoriosSinAprobar.isEmpty()) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "Para devolver documentos debe dejar al menos "
                                + "un archivo sin aprobar o existir "
                                + "requisitos obligatorios pendientes.");
                }

                return;
        }

        if (!pendientesRechazados.isEmpty()) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "Para aprobar la verificación debe seleccionar "
                                + "todos los documentos en revisión.");
        }

        if (!obligatoriosSinAprobar.isEmpty()) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No es posible aprobar porque faltan documentos "
                                + "obligatorios aprobados: "
                                + String.join(", ", obligatoriosSinAprobar));
        }
        }

    private void actualizarEstadosDocumentos(
            List<CargaDocumentoEntity> pendientesAprobados,
            List<CargaDocumentoEntity> pendientesRechazados) {
        if (pendientesAprobados.isEmpty() && pendientesRechazados.isEmpty()) {
            return;
        }

        Date ahora = new Date();
        String registradoPor = RegistradoPorUtils.value(Accion.UPDATE);
        List<CargaDocumentoEntity> porGuardar = new ArrayList<>(
                pendientesAprobados.size() + pendientesRechazados.size());

        for (CargaDocumentoEntity doc : pendientesAprobados) {
            doc.setEstado(EstadoDocumentoEnum.APROBADO.getCodigo());
            doc.setRegistradoPor(registradoPor);
            doc.setFechaCambio(ahora);
            porGuardar.add(doc);
        }

        for (CargaDocumentoEntity doc : pendientesRechazados) {
            doc.setEstado(EstadoDocumentoEnum.RECHAZADO.getCodigo());
            doc.setRegistradoPor(registradoPor);
            doc.setFechaCambio(ahora);
            porGuardar.add(doc);
        }

        cargaDocumentoRepository.saveAll(porGuardar);
        cargaDocumentoRepository.flush();
    }
}
