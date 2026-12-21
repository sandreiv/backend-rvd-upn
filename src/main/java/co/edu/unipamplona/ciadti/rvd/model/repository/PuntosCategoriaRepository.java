/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 23/06/2026
 * Modificaciones:
 * 23/06/2026 - Sebastian Jaimes - Creación inicial
 * 01/12/2026 - Andrés Hernández - Manejo de tabla básica
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosCategoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PuntosCategoriaListadoProjection;

public interface PuntosCategoriaRepository
        extends JpaRepository<PuntosCategoriaEntity, Long> {

    PuntosCategoriaEntity findByIdCategoriaCatedratico(Long idCategoriaCatedratico);

    boolean existsByIdNivelEducativoAndIdCategoriaCatedratico(Long idNivelEducativo, Long idCategoriaCatedratico);

    @Query(value = """
            SELECT
                PUCA.PUCA_ID AS id,
                PUCA.NIED_ID AS idNivelEducativo,
                NIED.NIED_DESCRIPCION AS nivelEducativo,
                PUCA.CACA_ID AS idCategoriaCatedratico,
                CACA.CACA_DESCRIPCION AS categoriaCatedratico,
                PUCA.PUCA_PUNTOS AS puntos,
                PUCA.PUCA_VALORPUNTO AS valorPunto,
                PUCA.PUCA_ESTADO AS estado
            FROM RVDIES.PUNTOSCATEGORIA PUCA
            INNER JOIN ACADEMICO.NIVELEDUCATIVO NIED
                ON NIED.NIED_ID = PUCA.NIED_ID
            INNER JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                ON CACA.CACA_ID = PUCA.CACA_ID
            ORDER BY
                NIED.NIED_DESCRIPCION ASC,
                CACA.CACA_JERARQUIA ASC
        """, nativeQuery = true)
    List<PuntosCategoriaListadoProjection> findAllCategoryPoints();

    @Query(value = """
            SELECT
                PUCA.PUCA_ID AS id,
                PUCA.NIED_ID AS idNivelEducativo,
                NIED.NIED_DESCRIPCION AS nivelEducativo,
                PUCA.CACA_ID AS idCategoriaCatedratico,
                CACA.CACA_DESCRIPCION AS categoriaCatedratico,
                PUCA.PUCA_PUNTOS AS puntos,
                PUCA.PUCA_VALORPUNTO AS valorPunto,
                PUCA.PUCA_ESTADO AS estado
            FROM RVDIES.PUNTOSCATEGORIA PUCA
            INNER JOIN ACADEMICO.NIVELEDUCATIVO NIED
                ON NIED.NIED_ID = PUCA.NIED_ID
            INNER JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                ON CACA.CACA_ID = PUCA.CACA_ID
            ORDER BY
                NIED.NIED_DESCRIPCION ASC,
                CACA.CACA_JERARQUIA ASC
        """,
        countQuery = """
            SELECT COUNT(*)
            FROM RVDIES.PUNTOSCATEGORIA PUCA
        """, nativeQuery = true)
    Page<PuntosCategoriaListadoProjection> findAllCategoryPointsPaginated(Pageable pageable);
}
