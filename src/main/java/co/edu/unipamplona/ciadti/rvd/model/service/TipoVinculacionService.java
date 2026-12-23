package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.dto.ClasificacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DedicacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoHorasDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoContratoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FormaPagoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;

public interface TipoVinculacionService {

    List<TipoVinculacionDTO> listActive();

    PageResponseDTO<TipoVinculacionDTO> listActivePaginated(Pageable pageable, String searchTerm);

    TipoVinculacionDTO getById(Long id);

    TipoVinculacionDTO create(TipoVinculacionDTO dto);

    TipoVinculacionDTO update(
            Long id,
            TipoVinculacionDTO dto
    );

    void delete(Long id);

    void deleteBatch(List<Long> ids);

    List<ClasificacionDocenteDTO> listClasificacionesDocente();

    List<DedicacionDocenteDTO> listDedicacionesDocente();

    List<TipoHorasDTO> listTiposHoras();

    List<TipoContratoDTO> listTiposContrato();

    List<FormaPagoDTO> listFormasPago();

}