/**
 * Aplicación: rvd
 * Archivo: UsuarioContextoServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Consulta PERFILPERSONA y la memoriza en el request
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilSesionDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilPersonaRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.UsuarioContextoService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuarioContextoServiceImpl implements UsuarioContextoService {

    private static final String ESTADO_ACTIVO = "1";
    private static final String CACHE = UsuarioContextoServiceImpl.class.getName() + ".perfiles.";

    private final PerfilPersonaRepository perfilPersonaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PerfilSesionDTO> perfilesDe(Long idPersonaGeneral) {
        if (idPersonaGeneral == null) {
            return List.of();
        }
        RequestAttributes attributes = RequestContextHolder.getRequestAttributes();
        String cacheKey = CACHE + idPersonaGeneral;
        if (attributes != null) {
            Object cached = attributes.getAttribute(cacheKey, RequestAttributes.SCOPE_REQUEST);
            if (cached instanceof List<?> perfiles) {
                @SuppressWarnings("unchecked")
                List<PerfilSesionDTO> typed = (List<PerfilSesionDTO>) perfiles;
                return typed;
            }
        }

        List<PerfilSesionDTO> perfiles = perfilPersonaRepository
                .findPerfilesByPersonaAndEstado(idPersonaGeneral, ESTADO_ACTIVO)
                .stream()
                .map(UsuarioContextoServiceImpl::toDto)
                .toList();

        if (attributes != null) {
            attributes.setAttribute(cacheKey, perfiles, RequestAttributes.SCOPE_REQUEST);
        }
        return perfiles;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PerfilSesionDTO> perfilesActuales() {
        return perfilesDe(SecurityUtils.requireIdPersona());
    }

    @Override
    @Transactional(readOnly = true)
    public Set<Long> idsPerfilesActuales() {
        return perfilesActuales().stream()
                .map(PerfilSesionDTO::idPerfil)
                .filter(id -> id != null)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static PerfilSesionDTO toDto(PerfilEntity perfil) {
        return new PerfilSesionDTO(
                perfil.getId(),
                perfil.getNombre(),
                perfil.getCodigo());
    }
}
