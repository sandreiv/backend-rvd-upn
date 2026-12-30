package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocumentoEntity;

public interface CargaDocumentoRepository
        extends JpaRepository<CargaDocumentoEntity, Long> {

    @EntityGraph(attributePaths = "tipoDocumentoContratacion")
    List<CargaDocumentoEntity> findAllByIdCargaDocenteOrderByIdAsc(
            Long idCargaDocente);
    
    Optional<CargaDocumentoEntity> findByIdAndIdCargaDocente(
        Long id,
        Long idCargaDocente);        

}