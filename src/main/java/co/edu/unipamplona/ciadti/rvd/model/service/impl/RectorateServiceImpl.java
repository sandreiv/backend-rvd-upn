/**
 * Aplicación: rvd
 * Archivo: RectorateServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: Leonel Perez
 * Fecha de creación: 24/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaMasivoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ResumenCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.enums.CodigoPerfilEnum;
import co.edu.unipamplona.ciadti.rvd.model.service.RectorateService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RectorateServiceImpl implements RectorateService {

    private static final String PERFIL_RECTORIA = CodigoPerfilEnum.RECTORIA.getCodigo();

    private final VerificacionCargaHelper verificacionCargaHelper;
    private final TransicionCargaService transicionCargaService;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCoordinations(Long idConvocatoria, Long idPeriodoUniversidad) {
        return verificacionCargaHelper.findAllCoordinationsWithSummary(
                idConvocatoria,
                idPeriodoUniversidad,
                PERFIL_RECTORIA);
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        return verificacionCargaHelper.findLinkageTypesByCall(idConvocatoria);
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(Long idConvocatoria, Long idCoordinacion) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        return verificacionCargaHelper.findLinkageTypesWithProfessorsByCall(
                idConvocatoria,
                idCoordinacion,
                PERFIL_RECTORIA);
    }

    @Override
    @Transactional(readOnly = true)
    public TotalCargaDTO getCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        return verificacionCargaHelper.buildCoordinationLoadTotal(idCoordinacion, idConvocatoria);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria, String nombrePerfil) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        return verificacionCargaHelper.listProfessors(idTipoVinculacionConvocatoria, nombrePerfil);
    }

    @Override
    @Transactional(readOnly = true)
    public ResumenCargaDocenteDTO getProfessorLoadSummary(Long idCargaDocente) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        return verificacionCargaHelper.buildProfessorLoadSummary(idCargaDocente);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextLoadStates(Long idEstado) {
        return transicionCargaService.listNextStates(idEstado, PERFIL_RECTORIA);
    }

    @Override
    @Transactional
    public void changeProfessorLoadState(CambioEstadoCargaFormularioDTO dto) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        transicionCargaService.changeLoadState(dto, PERFIL_RECTORIA, null);
    }

    @Override
    @Transactional
    public void changeProfessorLoadStateBulk(CambioEstadoCargaMasivoFormularioDTO dto) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_RECTORIA);
        verificacionCargaHelper.changeProfessorLoadStateBulk(dto, PERFIL_RECTORIA, null);
    }
}
