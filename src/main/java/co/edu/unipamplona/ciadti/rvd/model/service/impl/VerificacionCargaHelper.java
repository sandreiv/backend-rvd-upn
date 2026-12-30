/**
 * Aplicación: rvd
 * Archivo: VerificacionCargaHelper.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: Leonel Perez
 * Fecha de creación: 22/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.*;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.*;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaUltimoComentarioProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionResumenVerificacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.AlcanceTransicionCarga;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.UsuarioContextoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.money;
import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.toLong;

@Component
@RequiredArgsConstructor
class VerificacionCargaHelper {

    private static final String ESTADO_ACTIVO = "1";
    private static final Long ID_ESTADO_CENTINELA = -1L;
    private static final int BANDERA_ACTIVA = 1;
    private static final int BANDERA_INACTIVA = 0;

    private record ClaveCoordinacionConvocatoria(Long idCoordinacion, Long idConvocatoria) {}

    private final ConvocatoriaRepository convocatoriaRepository;
    private final CoordinacionRepository coordinacionRepository;
    private final DecanoRepository decanoRepository;
    private final ViceacadRepository viceacadRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final TipoVinculacionMapper tipoVinculacionMapper;
    private final DocenteCargaMapper docenteCargaMapper;
    private final HorasActividadArbolBuilder horasActividadArbolBuilder;
    private final UsuarioContextoService usuarioContextoService;
    private final TransicionCargaService transicionCargaService;
    private final ResumenCargaDocenteBuilder resumenCargaDocenteBuilder;

    void requireActiveProfile(String codigoPerfil) {
        PerfilEntity perfil = findPerfilByCodigo(codigoPerfil);
        Set<Long> perfilesUsuario;
        try {
            perfilesUsuario = usuarioContextoService.idsPerfilesActuales();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (!perfilesUsuario.contains(perfil.getId())) {
            String etiqueta = StringUtils.hasText(perfil.getNombre())
                    ? perfil.getNombre()
                    : codigoPerfil;
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El usuario autenticado no tiene activo el perfil " + etiqueta + ".");
        }
    }

    CargaDocenteEntity requireVisibleLoad(
            Long idCargaDocente,
            String codigoPerfil) {

        requireActiveProfile(codigoPerfil);

        if (idCargaDocente == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La carga docente es obligatoria");

        }

        CargaDocenteEntity carga = cargaDocenteRepository
                .findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente seleccionada"));

        List<Long> idsEstados =
                idsEstadosActivosDelPerfil(codigoPerfil);

        if (!idsEstados.contains(carga.getIdEstado())) {

            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La carga docente no está disponible para el perfil indicado");

        }

        return carga;

    }

    List<CoordinacionDTO> findAllCoordinationsWithSummary(Long idConvocatoria, Long idPeriodoUniversidad, String codigoPerfil) {
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }
        requireActiveProfile(codigoPerfil);

        if (idConvocatoria != null
                && !convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(
                        idConvocatoria, idPeriodoUniversidad)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "La convocatoria no pertenece al periodo indicado");
        }

        List<CoordinacionDTO> coordinations = coordinacionMapper.toDtoList(
                viceacadRepository.findAllCoordinationsByCall(
                        idPeriodoUniversidad,
                        idConvocatoria,
                        ESTADO_ACTIVO));
        return enrichCoordinationsWithSummary(
                coordinations,
                idPeriodoUniversidad,
                idConvocatoria,
                ESTADO_ACTIVO,
                codigoPerfil);
    }

    List<CoordinacionDTO> enrichCoordinationsWithSummary(
            List<CoordinacionDTO> coordinations,
            Long idPeriodoUniversidad,
            Long idConvocatoria,
            String estadoActivo,
            String codigoPerfil) {
        if (coordinations == null || coordinations.isEmpty()) {
            return List.of();
        }

        List<Long> idsEstadosAccionables = idsEstadosAccionablesDelPerfil(codigoPerfil);
        int tieneEstadosAccionables = idsEstadosAccionables.isEmpty() ? BANDERA_INACTIVA : BANDERA_ACTIVA;
        List<Long> idsEstadosConsulta = idsEstadosAccionables.isEmpty()
                ? List.of(ID_ESTADO_CENTINELA)
                : idsEstadosAccionables;

        Map<ClaveCoordinacionConvocatoria, ResumenCoordinacionVerificacionDTO> resumenPorClave = new HashMap<>();
        for (CoordinacionResumenVerificacionProjection row
                : viceacadRepository.findCoordinationVerificationSummaries(
                        idPeriodoUniversidad,
                        idConvocatoria,
                        estadoActivo,
                        tieneEstadosAccionables,
                        idsEstadosConsulta)) {
            if (row.getIdCoordinacion() == null || row.getIdConvocatoria() == null) {
                continue;
            }
            resumenPorClave.put(
                    new ClaveCoordinacionConvocatoria(row.getIdCoordinacion(), row.getIdConvocatoria()),
                    new ResumenCoordinacionVerificacionDTO(
                            toLong(row.getDocentesPendientes()),
                            toLong(row.getTotalDocentes()),
                            row.getTotalHoras() != null ? row.getTotalHoras() : BigDecimal.ZERO,
                            money(row.getTotalCarga())));
        }

        return coordinations.stream()
                .map(coordinacion -> {
                    Long idConv = coordinacion.convocatoria() != null ? coordinacion.convocatoria().id() : null;
                    ResumenCoordinacionVerificacionDTO resumen = idConv == null
                            ? ResumenCoordinacionVerificacionDTO.VACIO
                            : resumenPorClave.getOrDefault(
                                    new ClaveCoordinacionConvocatoria(coordinacion.id(), idConv),
                                    ResumenCoordinacionVerificacionDTO.VACIO);
                    return coordinacion.withResumenVerificacion(resumen);
                })
                .toList();
    }

    TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        validateConvocatoriaExists(idConvocatoria);
        return tipoVinculacionMapper.toListadoDto(
                decanoRepository.findLinkageTypesWithProfessorsByCall(idConvocatoria));
    }

    TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(Long idConvocatoria, Long idCoordinacion, String codigoPerfil) {
        validateConvocatoriaExists(idConvocatoria);
        if (idCoordinacion != null) {
            validateCoordinacionExists(idCoordinacion);
        }

        List<Long> idsEstados = idsEstadosActivosDelPerfil(codigoPerfil);
        if (idsEstados.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }

        List<DocenteCargaDTO> docentesBase = docenteCargaMapper.toDtoList(viceacadRepository.findProfessorsByConvocatoriaAndEstados(idConvocatoria, idsEstados, idCoordinacion));
        if (docentesBase.isEmpty()) {
            return new TipoVinculacionConDocentesListadoDTO(List.of());
        }

        Map<Long, List<ActividadBloqueHorasDTO>> horasPorCarga = buildHorasPorBloqueMap(
                idConvocatoria, idsEstados, idCoordinacion);
        Map<Long, String> comentariosPorCarga = buildUltimoComentarioMap(
                idConvocatoria, idsEstados, idCoordinacion);
        Map<Long, List<EstadoDTO>> transicionesPorEstado = buildTransicionesPorEstadoMap(
                docentesBase, codigoPerfil);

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
            String codigoPerfil,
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
                    codigoPerfil,
                    alcance);
        }
    }

    TotalCargaDTO buildCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria) {
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }
        validateConvocatoriaExists(idConvocatoria);
        validateCoordinacionExists(idCoordinacion);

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

    List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria, String codigoPerfil) {
        if (idTipoVinculacionConvocatoria == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de vinculación de la convocatoria es obligatorio.");
        }
        if (!StringUtils.hasText(codigoPerfil)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El código del perfil es obligatorio.");
        }
        if (!tipoVinculacionConvocatoriaRepository.existsById(idTipoVinculacionConvocatoria)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe el tipo de vinculación de la convocatoria.");
        }

        List<Long> idsEstados = idsEstadosActivosDelPerfil(codigoPerfil.trim());
        if (idsEstados.isEmpty()) {
            return List.of();
        }

        return docenteCargaMapper.toDtoList(
                decanoRepository.findProfessorsByTipoVinculacionAndEstados(
                        idTipoVinculacionConvocatoria, idsEstados));
    }

    ResumenCargaDocenteDTO buildProfessorLoadSummary(Long idCargaDocente) {
        return resumenCargaDocenteBuilder.build(idCargaDocente);
    }

    List<ActividadHorasResumenDTO> buildProfessorLoadActivities(
            Long idCargaDocente) {

        return resumenCargaDocenteBuilder
                .buildProfessorLoadActivities(idCargaDocente);

    }

    private Map<Long, List<ActividadBloqueHorasDTO>> buildHorasPorBloqueMap(
            Long idConvocatoria,
            List<Long> idsEstados,
            Long idCoordinacion) {
        return horasActividadArbolBuilder.construirBloquesRaizPorCarga(
                viceacadRepository.findHorasPorCargaYTipoActividadByConvocatoriaAndEstados(
                        idConvocatoria, idsEstados, idCoordinacion));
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
            String codigoPerfil) {
        Map<Long, List<EstadoDTO>> resultado = new HashMap<>();
        for (DocenteCargaDTO docente : docentes) {
            Long idEstado = resolveIdEstadoActual(docente);
            if (idEstado == null || resultado.containsKey(idEstado)) {
                continue;
            }
            resultado.put(idEstado, transicionCargaService.listNextStates(idEstado, codigoPerfil));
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

    private void validateCoordinacionExists(Long idCoordinacion) {
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la coordinación con id " + idCoordinacion);
        }
    }

    private PerfilEntity findPerfilByCodigo(String codigoPerfil) {
        return perfilRepository.findByCodigoIgnoreCase(codigoPerfil)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el perfil con código " + codigoPerfil + "."));
    }

    private List<Long> idsEstadosAccionablesDelPerfil(String codigoPerfil) {
        return idsEstadosActivosDelPerfil(codigoPerfil).stream()
                .filter(idEstado -> !transicionCargaService.listNextStates(idEstado, codigoPerfil).isEmpty())
                .toList();
    }

    private List<Long> idsEstadosActivosDelPerfil(String codigoPerfil) {
        PerfilEntity perfil = findPerfilByCodigo(codigoPerfil);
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
}
