package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.CategoriaCatedraticoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;

public interface CategoriaCatedraticoRepository
        extends JpaRepository<CategoriaCatedraticoEntity, Long> {

    @Query("""
            SELECT caca FROM CategoriaCatedraticoEntity caca
            ORDER BY caca.descripcion
            """)
    List<CategoriaCatedraticoEntity> findAllCategories(
            @Param("idModalidadContratacion") Long idModalidadContratacion);

    @Query("""
           SELECT caca
           FROM CategoriaCatedraticoEntity caca
             ORDER BY caca.descripcion
           """)
    List<CategoriaCatedraticoEntity> findAllForLoadRestriction();   
    
    @Query(value = """
            SELECT
                CACA.CACA_ID AS id,
                CACA.CACA_DESCRIPCION AS label
            FROM TALENTOV3.CATEGORIACATEDRATICO CACA
            ORDER BY CACA.CACA_DESCRIPCION
            """, nativeQuery = true)
    List<CatalogoAdministracionProjection> findAdministrationOptions();

}
