/**
 * Aplicación: rvd
 * Archivo: ViceacadServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 22/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaMasivoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ViceacadRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.ViceacadService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ViceacadServiceImpl implements ViceacadService {

    private static final String PERFIL_VICEACADEMICA = "VICEACADEMICA";
    private static final String ESTADO_ACTIVO = "1";

    private final ConvocatoriaRepository convocatoriaRepository;
    private final ViceacadRepository viceacadRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final VerificacionCargaHelper verificacionCargaHelper;
    private final TransicionCargaService transicionCargaService;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCoordinations(Long idConvocatoria, Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);

        if (idConvocatoria != null
                && !convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(idConvocatoria, idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no pertenece al periodo indicado");
        }

        return coordinacionMapper.toDtoList(
                viceacadRepository.findAllCoordinationsByCall(
                        idPeriodoUniversidad,
                        idConvocatoria,
                        ESTADO_ACTIVO));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        return verificacionCargaHelper.findLinkageTypesByCall(idConvocatoria);
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria,
            Long idCoordinacion) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        return verificacionCargaHelper.findLinkageTypesWithProfessorsByCall(
                idConvocatoria,
                idCoordinacion,
                PERFIL_VICEACADEMICA);
    }

    @Override
    @Transactional(readOnly = true)
    public TotalCargaDTO getCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        return verificacionCargaHelper.buildCoordinationLoadTotal(idCoordinacion, idConvocatoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria, String nombrePerfil) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        return verificacionCargaHelper.listProfessors(idTipoVinculacionConvocatoria, nombrePerfil);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        return verificacionCargaHelper.buildProfessorLoadSummary(idCargaDocente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextLoadStates(Long idEstado) {
        return transicionCargaService.listNextStates(idEstado, PERFIL_VICEACADEMICA);
    }

    @Override
    @Transactional
    public void changeProfessorLoadState(CambioEstadoCargaFormularioDTO dto) {
        transicionCargaService.changeLoadState(
                dto,
                PERFIL_VICEACADEMICA,
                this::validarAlcanceViceacademica);
    }

    @Override
    @Transactional
    public void changeProfessorLoadStateBulk(CambioEstadoCargaMasivoFormularioDTO dto) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        verificacionCargaHelper.changeProfessorLoadStateBulk(
                dto,
                PERFIL_VICEACADEMICA,
                this::validarAlcanceViceacademica);
    }

    private void validarAlcanceViceacademica(
            CargaDocenteEntity carga,
            EstadosEntity estadoActual,
            Long idPersona) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
    }
}
