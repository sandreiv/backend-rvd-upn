package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.money;
import static co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils.toLong;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TotalCargaMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalHorasCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DecanoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.DecanoService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DecanoServiceImpl implements DecanoService {

    private final ConvocatoriaRepository convocatoriaRepository;
    private final DecanoRepository decanoRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final TipoVinculacionMapper tipoVinculacionMapper;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final CoordinacionRepository coordinacionRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final TotalCargaMapper totalCargaMapper;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final DocenteCargaMapper docenteCargaMapper;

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

        PerfilEntity perfil = perfilRepository.findByNombreIgnoreCase(nombrePerfil.trim())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el perfil con nombre " + nombrePerfil.trim()));

        List<Long> idsEstados = perfilEstadoRepository.findAllByIdPerfil(perfil.getId()).stream()
                .filter(this::isPerfilEstadoActivo)
                .map(PerfilEstadoEntity::getIdEstado)
                .filter(idEstado -> idEstado != null)
                .distinct()
                .toList();
        if (idsEstados.isEmpty()) {
            return List.of();
        }

        return docenteCargaMapper.toDtoList(
                decanoRepository.findProfessorsByTipoVinculacionAndEstados(
                        idTipoVinculacionConvocatoria, idsEstados));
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
}
