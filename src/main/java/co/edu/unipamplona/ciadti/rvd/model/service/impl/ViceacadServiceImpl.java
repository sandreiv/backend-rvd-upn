/**
 * Aplicación: rvd
 * Archivo: ViceacadServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: Leonel Perez
 * Fecha de creación: 22/12/2026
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
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.ViceacadService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ViceacadServiceImpl implements ViceacadService {

    private static final String PERFIL_VICEACADEMICA = CodigoPerfilEnum.VICEACADEMICA.getCodigo();

    private final VerificacionCargaHelper verificacionCargaHelper;
    private final TransicionCargaService transicionCargaService;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCoordinations(Long idConvocatoria, Long idPeriodoUniversidad) {
        return verificacionCargaHelper.findAllCoordinationsWithSummary(
                idConvocatoria,
                idPeriodoUniversidad,
                PERFIL_VICEACADEMICA);
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        return verificacionCargaHelper.findLinkageTypesByCall(idConvocatoria);
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(Long idConvocatoria, Long idCoordinacion) {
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
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        transicionCargaService.changeLoadState(dto, PERFIL_VICEACADEMICA, null);
    }

    @Override
    @Transactional
    public void changeProfessorLoadStateBulk(CambioEstadoCargaMasivoFormularioDTO dto) {
        verificacionCargaHelper.requireActiveProfile(PERFIL_VICEACADEMICA);
        verificacionCargaHelper.changeProfessorLoadStateBulk(dto, PERFIL_VICEACADEMICA, null);
    }
}
