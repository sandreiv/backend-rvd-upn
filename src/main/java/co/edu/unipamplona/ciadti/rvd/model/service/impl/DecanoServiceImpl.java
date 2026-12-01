package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DecanoRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.DecanoService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DecanoServiceImpl implements DecanoService {

    private final ConvocatoriaRepository convocatoriaRepository;
    private final DecanoRepository decanoRepository;
    private final CoordinacionMapper coordinacionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findChildCoordinationsByDean(Long idConvocatoria, Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }
        Long idPersona;
        try {
            idPersona = SecurityUtils.requireIdPersona();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (idConvocatoria != null
                && !convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(idConvocatoria, idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no pertenece al periodo indicado");
        }

        return coordinacionMapper.toDtoList(
                decanoRepository.findChildCoordinationsByDean(
                        idPeriodoUniversidad, idConvocatoria, idPersona));
    }
}
