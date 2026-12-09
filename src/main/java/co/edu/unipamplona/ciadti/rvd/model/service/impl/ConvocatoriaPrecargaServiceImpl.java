package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.ConvocatoriaMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ConvocatoriaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PeriodoExtensionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.ConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PeriodoExtensionEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PeriodoUniversidadEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PeriodoExtensionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PeriodoUniversidadRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.ConvocatoriaPrecargaService;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConvocatoriaPrecargaServiceImpl implements ConvocatoriaPrecargaService {

    private static final String PERIODO_PRIMERO = "1";
    private static final String PERIODO_SEGUNDO = "2";

    private final ConvocatoriaRepository convocatoriaRepository;
    private final ConvocatoriaMapper convocatoriaMapper;
    private final PeriodoUniversidadRepository periodoUniversidadRepository;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final PeriodoExtensionRepository periodoExtensionRepository;
    private final CargaDocenteRepository cargaDocenteRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ConvocatoriaDTO> findCallListWithDates(Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad != null) {
            return convocatoriaRepository.findByIdPeriodoUniversidad(idPeriodoUniversidad).stream()
                    .map(convocatoriaMapper::toListDto)
                    .collect(Collectors.toList());
        }
        return convocatoriaRepository.findAllByOrderByIdDesc().stream()
                    .map(convocatoriaMapper::toListDto)
                    .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConvocatoriaDTO> findCallListByFirstPeriodByYear(Long year) {
        return convocatoriaRepository.findByPeriodoYear(year).stream()
                .map(convocatoriaMapper::toListDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void save(ConvocatoriaFormularioDTO dto) {
        if (dto.id() != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria no debe incluir id al crear");
        }

        ConvocatoriaEntity convocatoria = new ConvocatoriaEntity();
        convocatoria.setNombre(dto.nombre() != null ? dto.nombre().trim() : null);
        convocatoria.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        convocatoria.setIdPeriodoUniversidad(dto.idPeriodoUniversidad());
        convocatoria.setIdRelacion(dto.idRelacion());
        convocatoria.setFechaInicio(dto.fechaInicio());
        convocatoria.setFechaFin(dto.fechaFin());
        convocatoria.setEsIntersemestral(dto.esIntersemestral() != null ? dto.esIntersemestral() : "0");
        convocatoria.setEstado(normalizeEstado(dto.estado()));
        convocatoria.setFechaCambio(new Date());
        convocatoria.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));

        Long convId = convocatoriaRepository.save(convocatoria).getId();

        guardarVinculaciones(convId, dto.vinculaciones());
        guardarPeriodosExtension(convId, dto.periodosExtension());
    }

    @Override
    @Transactional
    public void update(Long id, ConvocatoriaFormularioDTO dto) {
        ConvocatoriaEntity convocatoria = convocatoriaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada"));

        convocatoria.setNombre(dto.nombre() != null ? dto.nombre().trim() : null);
        convocatoria.setDescripcion(dto.descripcion() != null ? dto.descripcion().trim() : null);
        convocatoria.setIdPeriodoUniversidad(dto.idPeriodoUniversidad());
        convocatoria.setIdRelacion(dto.idRelacion());
        convocatoria.setFechaInicio(dto.fechaInicio());
        convocatoria.setFechaFin(dto.fechaFin());
        convocatoria.setEsIntersemestral(dto.esIntersemestral() != null ? dto.esIntersemestral() : "0");
        if (dto.estado() != null) {
            convocatoria.setEstado(normalizeEstado(dto.estado()));
        }
        convocatoria.setFechaCambio(new Date());
        convocatoria.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));

        convocatoriaRepository.save(convocatoria);

        sincronizarVinculaciones(id, dto.vinculaciones());

        periodoExtensionRepository.deleteByIdConvocatoria(id);
        guardarPeriodosExtension(id, dto.periodosExtension());
    }

    private void sincronizarVinculaciones(Long convId, List<TipoVinculacionConvocatoriaDTO> nuevas) {
        List<TipoVinculacionConvocatoriaEntity> actuales =
                tipoVinculacionConvocatoriaRepository.findByIdConvocatoriaWithVinculacion(convId);
        List<TipoVinculacionConvocatoriaDTO> solicitadas = nuevas != null ? nuevas : List.of();

        Set<Long> idsSolicitados = solicitadas.stream()
                .map(TipoVinculacionConvocatoriaDTO::idTipoVinculacion)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Set<Long> idsExistentes = new HashSet<>();
        for (TipoVinculacionConvocatoriaEntity actual : actuales) {
            Long idTivi = actual.getIdTipoVinculacion();
            if (!idsSolicitados.contains(idTivi)) {
                if (actual.getId() != null
                        && cargaDocenteRepository.existsByIdTipoVinculacionConvocatoria(actual.getId())) {
                    throw new ApiException(
                            HttpStatus.CONFLICT,
                            "No es posible quitar un tipo de vinculación que ya tiene docentes registrados en esta convocatoria.");
                }
                tipoVinculacionConvocatoriaRepository.delete(actual);
            } else if (idTivi != null) {
                idsExistentes.add(idTivi);
            }
        }

        for (TipoVinculacionConvocatoriaDTO v : solicitadas) {
            if (v.idTipoVinculacion() == null || idsExistentes.contains(v.idTipoVinculacion())) {
                continue;
            }
            TipoVinculacionConvocatoriaEntity entity = new TipoVinculacionConvocatoriaEntity();
            entity.setIdConvocatoria(convId);
            entity.setIdTipoVinculacion(v.idTipoVinculacion());
            entity.setEstado(normalizeEstado(v.estado()));
            entity.setFechaCambio(new Date());
            entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
            tipoVinculacionConvocatoriaRepository.save(entity);
            idsExistentes.add(v.idTipoVinculacion());
        }
    }

    private void guardarVinculaciones(Long convId, List<TipoVinculacionConvocatoriaDTO> vinculaciones) {
        if (vinculaciones == null || vinculaciones.isEmpty()) {
            return;
        }
        for (TipoVinculacionConvocatoriaDTO v : vinculaciones) {
            TipoVinculacionConvocatoriaEntity entity = new TipoVinculacionConvocatoriaEntity();
            entity.setIdConvocatoria(convId);
            entity.setIdTipoVinculacion(v.idTipoVinculacion());
            entity.setEstado(normalizeEstado(v.estado()));
            entity.setFechaCambio(new Date());
            entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
            tipoVinculacionConvocatoriaRepository.save(entity);
        }
    }

    private String normalizeEstado(String estado) {
        if (!StringUtils.hasText(estado)) {
            return "1";
        }
        String normalized = estado.trim().toUpperCase();
        return "0".equals(normalized) || "INACTIVO".equals(normalized) || "I".equals(normalized) ? "0" : "1";
    }

    private void guardarPeriodosExtension(Long convId, List<PeriodoExtensionDTO> periodosExtension) {
        if (periodosExtension == null || periodosExtension.isEmpty()) {
            return;
        }
        for (PeriodoExtensionDTO pe : periodosExtension) {
            if (pe.idPeriodoUniversidad() == null) continue;
            PeriodoExtensionEntity entity = new PeriodoExtensionEntity();
            entity.setIdConvocatoria(convId);
            entity.setIdPeriodoUniversidad(pe.idPeriodoUniversidad());
            entity.setFechaCambio(new Date());
            entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
            periodoExtensionRepository.save(entity);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ConvocatoriaFormularioDTO findCallDetail(Long id) {
        ConvocatoriaEntity convocatoria = convocatoriaRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada"));

        List<TipoVinculacionConvocatoriaDTO> vinculaciones = tipoVinculacionConvocatoriaRepository
                .findByIdConvocatoriaWithVinculacion(id).stream()
                .map(v -> new TipoVinculacionConvocatoriaDTO(
                        v.getId(),
                        v.getIdTipoVinculacion(),
                        null,
                        v.getEstado()
                ))
                .toList();

        List<PeriodoExtensionDTO> periodosExtension = periodoExtensionRepository
                .findByIdConvocatoriaWithPeriodo(id).stream()
                .map(p -> new PeriodoExtensionDTO(
                        p.getId(),
                        p.getIdPeriodoUniversidad(),
                        p.getPeriodoUniversidad() != null
                                ? ((p.getPeriodoUniversidad().getAno() != null ? p.getPeriodoUniversidad().getAno() : "")
                                        + " - " + p.getPeriodoUniversidad().getPeriodo()
                                        + (p.getPeriodoUniversidad().getCodigoPeriodo() != null && !p.getPeriodoUniversidad().getCodigoPeriodo().isBlank()
                                                ? " (" + p.getPeriodoUniversidad().getCodigoPeriodo() + ")"
                                                : ""))
                                : null
                ))
                .toList();

        return new ConvocatoriaFormularioDTO(
                convocatoria.getId(),
                convocatoria.getIdPeriodoUniversidad(),
                convocatoria.getIdRelacion(),
                convocatoria.getNombre(),
                convocatoria.getDescripcion(),
                convocatoria.getFechaInicio(),
                convocatoria.getFechaFin(),
                convocatoria.getEstado(),
                convocatoria.getEsIntersemestral(),
                vinculaciones,
                periodosExtension
        );
    }

    @Override
    @Transactional
    public void delete(Long id, ConvocatoriaFormularioDTO dto) {
        periodoExtensionRepository.deleteByIdConvocatoria(id);
        tipoVinculacionConvocatoriaRepository.deleteByIdConvocatoria(id);
        convocatoriaRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void bulkDelete(List<ConvocatoriaFormularioDTO> listaConvocatorias) {
        if (listaConvocatorias == null) return;
        for (ConvocatoriaFormularioDTO dto : listaConvocatorias) {
            if (dto.id() != null) {
                delete(dto.id(), dto);
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConvocatoriaDTO> findActivePreloadCalls(Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad == null) {
            return convocatoriaRepository.findAllByOrderByIdDesc().stream()
                    .filter(c -> "1".equals(c.getEstado()))
                    .map(convocatoriaMapper::toListDto)
                    .collect(Collectors.toList());
        }
        return convocatoriaRepository.findByIdPeriodoUniversidad(idPeriodoUniversidad).stream()
                .filter(c -> "1".equals(c.getEstado()))
                .map(convocatoriaMapper::toListDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConvocatoriaDTO> findAssignableActivePreloadCalls(Long idPeriodoUniversidad) {
        return findActivePreloadCalls(idPeriodoUniversidad);
    }

    @Override
    @Transactional
    public void updateRelation(Long idConvocatoria, Long idRelacion) {
        ConvocatoriaEntity convocatoria = convocatoriaRepository.findById(idConvocatoria)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Convocatoria no encontrada"));
        if (idRelacion != null) {
            if (idRelacion.equals(idConvocatoria)) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Una convocatoria no se relaciona consigo misma.");
            }
            ConvocatoriaEntity relacionada = convocatoriaRepository.findById(idRelacion)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "La convocatoria relacionada no existe."));
            if (!PERIODO_SEGUNDO.equals(periodoUniversidad(convocatoria))) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "La convocatoria debe pertenecer al segundo periodo.");
            }
            if (!PERIODO_PRIMERO.equals(periodoUniversidad(relacionada))) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "La convocatoria relacionada debe pertenecer al primer periodo.");
            }
        }
        convocatoria.setIdRelacion(idRelacion);
        convocatoria.setFechaCambio(new Date());
        convocatoria.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        convocatoriaRepository.save(convocatoria);
    }

    private String periodoUniversidad(ConvocatoriaEntity convocatoria) {
        if (convocatoria.getIdPeriodoUniversidad() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria no tiene periodo universitario.");
        }
        PeriodoUniversidadEntity periodo = periodoUniversidadRepository
                .findById(convocatoria.getIdPeriodoUniversidad())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el periodo universitario."));
        if (periodo.getPeriodo() == null || periodo.getPeriodo().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario no tiene periodo.");
        }
        return periodo.getPeriodo().trim();
    }
}
