/**
 * Aplicación: rvd
 * Archivo: UsuarioContextoService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Perfiles RVD activos de PERFILPERSONA por pege_id
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;
import java.util.Set;

import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilSesionDTO;

public interface UsuarioContextoService {

    List<PerfilSesionDTO> perfilesDe(Long idPersonaGeneral);

    List<PerfilSesionDTO> perfilesActuales();

    Set<Long> idsPerfilesActuales();
}
