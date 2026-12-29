package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.CodigoPerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilEstadoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilPersonaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilPersonaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PermisoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProcesoPerfilDTO;

public interface PerfilService {

    List<PerfilDTO> listProfiles();

    List<ProcesoPerfilDTO> listAvailableProcesses();

    List<CodigoPerfilDTO> listAvailableCodes();

    PageResponseDTO<PerfilDTO> listProfilesPaginated(Pageable pageable, String searchTerm);

    PerfilDTO getProfileById(Long id);

    void saveProfile(PerfilFormularioDTO dto);

    void updateProfile(
            Long id,
            PerfilFormularioDTO dto
    );

    void deleteProfile(Long id);

    void deleteProfiles(List<Long> ids);

    /*
     * RELACIONAR PERFILES CON ESTADOS
     */

    List<EstadoDTO> listProfileStates(Long idPerfil);

    void saveProfileStates(
            Long idPerfil,
            PerfilEstadoFormularioDTO dto
    );

    /*
     * CONFIGURAR PERMISOS DEL PERFIL
     */

    List<PermisoDTO> listAvailableTransitions();

    List<PermisoDTO> listProfilePermissions(
             Long idPerfil
    );

    /*
    * RELACIONAR PERFILES CON PERSONAS
    */

    List<PerfilPersonaDTO> searchPersons(String term);

    List<PerfilPersonaDTO> listProfilePersons(
            Long idPerfil
    );

    void saveProfilePersons(

            Long idPerfil,

            PerfilPersonaFormularioDTO dto

    );



}