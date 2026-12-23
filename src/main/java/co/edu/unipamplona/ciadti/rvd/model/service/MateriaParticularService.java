package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularMateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoMateriaDTO;

public interface MateriaParticularService {

    List<MateriaParticularAdministracionDTO> listSubjects();

    PageResponseDTO<MateriaParticularAdministracionDTO> listSubjectsPaginated(Pageable pageable, String searchTerm);

    MateriaParticularAdministracionDTO getSubjectById(
            Long id
    );

    MateriaParticularAdministracionDTO saveSubject(
            MateriaParticularFormularioDTO dto
    );

    MateriaParticularAdministracionDTO updateSubject(
            Long id,
            MateriaParticularFormularioDTO dto
    );

    void deleteSubject(
            Long id
    );

    void deleteSubjects(
            List<Long> ids
    );

    List<TipoMateriaDTO> listSubjectTypes();

    List<MateriaParticularProgramaDTO> searchPrograms(
            String term
    );

    List<MateriaParticularMateriaDTO> searchSubjects(
            Long idPrograma,
            String term
    );

}