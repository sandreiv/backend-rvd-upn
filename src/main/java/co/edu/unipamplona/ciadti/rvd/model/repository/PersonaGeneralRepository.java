/**
 * Aplicación: rvd
 * Archivo: PersonaGeneralRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 17/07/2026
 * Modificaciones:
 * 17/07/2026 - Daniel Arias - Creación inicial
 * 08/10/2026 - Andrés Hernández - Corrección para no mostrar cambios de docentes en novedad como libres para la precarga
 * 09/10/2026 - Creación de búsqueda exacta de docente por documento
 */

package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocentePreasignacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;

public interface PersonaGeneralRepository
        extends JpaRepository<PersonaGeneralEntity, Long> {

    @Query("""
            SELECT pege FROM PersonaGeneralEntity pege
            INNER JOIN FETCH pege.personaNaturalGeneral peng
            WHERE pege.id = :id
            """)
    Optional<PersonaGeneralEntity> findGeneralPersonById(@Param("id") Long id);

    @Query("""
            SELECT pege FROM PersonaGeneralEntity pege
            INNER JOIN FETCH pege.personaNaturalGeneral peng
            WHERE pege.documentoIdentidad = :documento
            AND EXISTS (
                SELECT 1 FROM CargaDocenteEntity cado
                WHERE cado.idPersonaGeneral = pege.id
            )
            """)
    List<PersonaGeneralEntity> findDocentesByDocumentoExacto(
            @Param("documento") String documento);

    @Query("""
            SELECT DISTINCT pege FROM PersonaGeneralEntity pege
            INNER JOIN FETCH pege.personaNaturalGeneral peng
            WHERE (:documento IS NULL
                OR UPPER(pege.documentoIdentidad)
                    LIKE UPPER(CONCAT('%', :documento, '%')))
            AND (:nombre IS NULL
                OR UPPER(peng.primerNombre)
                    LIKE UPPER(CONCAT('%', :nombre, '%'))
                OR UPPER(peng.segundoNombre)
                    LIKE UPPER(CONCAT('%', :nombre, '%'))
                OR UPPER(peng.primerApellido)
                    LIKE UPPER(CONCAT('%', :nombre, '%'))
                OR UPPER(peng.segundoApellido)
                    LIKE UPPER(CONCAT('%', :nombre, '%')))
            """)
    List<PersonaGeneralEntity> searchGeneralPerson(
            @Param("nombre") String nombre,
            @Param("documento") String documento);

    @Query("""
            SELECT DISTINCT pege FROM PersonaGeneralEntity pege
            INNER JOIN FETCH pege.personaNaturalGeneral peng
            WHERE :term IS NULL
                OR UPPER(pege.documentoIdentidad) LIKE UPPER(CONCAT('%', :term, '%'))
                OR UPPER(peng.primerNombre) LIKE UPPER(CONCAT('%', :term, '%'))
                OR UPPER(peng.segundoNombre) LIKE UPPER(CONCAT('%', :term, '%'))
                OR UPPER(peng.primerApellido) LIKE UPPER(CONCAT('%', :term, '%'))
                OR UPPER(peng.segundoApellido) LIKE UPPER(CONCAT('%', :term, '%'))
                OR UPPER(CONCAT(peng.primerNombre, ' ', peng.primerApellido)) LIKE UPPER(CONCAT('%', :term, '%'))
                OR UPPER(CONCAT(peng.primerNombre, ' ', COALESCE(peng.segundoNombre, ''), ' ', peng.primerApellido, ' ', COALESCE(peng.segundoApellido, ''))) LIKE UPPER(CONCAT('%', :term, '%'))
            ORDER BY peng.primerApellido, peng.primerNombre
            """)
    List<PersonaGeneralEntity> searchByTerm(@Param("term") String term);

    @Query(value = """
            SELECT DISTINCT
                PEGE.PEGE_ID AS idPersonaGeneral,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS documentoIdentidad,
                PENG.PENG_PRIMERNOMBRE AS primerNombre,
                PENG.PENG_SEGUNDONOMBRE AS segundoNombre,
                PENG.PENG_PRIMERAPELLIDO AS primerApellido,
                PENG.PENG_SEGUNDOAPELLIDO AS segundoApellido,
                CACA.CACA_ID AS idCategoriaCatedratico,
                CACA.CACA_DESCRIPCION AS descripcionCategoriaCatedratico,
                ESCA.CAES_ID AS idCategoriaEscalafon,
                CAES.CAES_DESCRIPCION AS descripcionCategoriaEscalafon,
                ESCA.ESCA_ID AS idEscalafon,
                ESCA.MOCO_ID AS idModalidadContratacion,
                ESCA.ESCA_PUNTOS AS puntos,
                CAST(NULL AS NUMBER) AS idCargaDocente,
                CAST(NULL AS NUMBER) AS idCarga,
                CAST(NULL AS NUMBER) AS idConvocatoria,
                CAST(NULL AS NUMBER) AS idCoordinacion,
                CAST(NULL AS NUMBER) AS idModalidadContratacionCarga,
                CAST(NULL AS NUMBER) AS idFechasConvocatoria
            FROM GENERAL.PERSONAGENERAL PEGE
            INNER JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID
            INNER JOIN COMITES.ESCALAFON ESCA
                ON ESCA.PEGE_ID = PEGE.PEGE_ID
            LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                ON CACA.CACA_ID = ESCA.CACA_ID
            LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
                ON CAES.CAES_ID = ESCA.CAES_ID
            WHERE
                (:documento IS NULL
                    OR UPPER(PEGE.PEGE_DOCUMENTOIDENTIDAD)
                        LIKE UPPER('%' || :documento || '%'))
            AND
                (:nombre IS NULL
                    OR UPPER(PENG.PENG_PRIMERNOMBRE)
                        LIKE UPPER('%' || :nombre || '%')
                    OR UPPER(PENG.PENG_SEGUNDONOMBRE)
                        LIKE UPPER('%' || :nombre || '%')
                    OR UPPER(PENG.PENG_PRIMERAPELLIDO)
                        LIKE UPPER('%' || :nombre || '%')
                    OR UPPER(PENG.PENG_SEGUNDOAPELLIDO)
                        LIKE UPPER('%' || :nombre || '%'))
            ORDER BY
                PENG.PENG_PRIMERAPELLIDO,
                PENG.PENG_SEGUNDOAPELLIDO,
                PENG.PENG_PRIMERNOMBRE,
                PENG.PENG_SEGUNDONOMBRE
            """, nativeQuery = true)
    List<DocentePreasignacionProjection> searchProfessorsForPreassignment(
            @Param("nombre") String nombre,
            @Param("documento") String documento);

    @Query(value = """
            SELECT DISTINCT
                PEGE.PEGE_ID AS idPersonaGeneral,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS documentoIdentidad,
                PENG.PENG_PRIMERNOMBRE AS primerNombre,
                PENG.PENG_SEGUNDONOMBRE AS segundoNombre,
                PENG.PENG_PRIMERAPELLIDO AS primerApellido,
                PENG.PENG_SEGUNDOAPELLIDO AS segundoApellido,
                CACA.CACA_ID AS idCategoriaCatedratico,
                CACA.CACA_DESCRIPCION AS descripcionCategoriaCatedratico,
                CASE
                    WHEN ESCA.CACA_ID IS NOT NULL THEN NULL
                    ELSE COALESCE(ESCA.CAES_ID, DA.CAES_ID)
                END AS idCategoriaEscalafon,
                CAES.CAES_DESCRIPCION AS descripcionCategoriaEscalafon,
                ESCA.ESCA_ID AS idEscalafon,
                ESCA.MOCO_ID AS idModalidadContratacion,
                ESCA.ESCA_PUNTOS AS puntos,
                CAST(NULL AS NUMBER) AS idCargaDocente,
                CAST(NULL AS NUMBER) AS idCarga,
                CAST(NULL AS NUMBER) AS idConvocatoria,
                CAST(NULL AS NUMBER) AS idCoordinacion,
                CAST(NULL AS NUMBER) AS idModalidadContratacionCarga,
                CAST(NULL AS NUMBER) AS idFechasConvocatoria
            FROM GENERAL.PERSONAGENERAL PEGE
            INNER JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID
            INNER JOIN TALENTOV3.TRABAJADORLABOR TRLA
                ON TRLA.PEGE_ID = PEGE.PEGE_ID
                AND (TRLA.TRLA_FECHAFINAL IS NULL OR TRLA.TRLA_FECHAFINAL >= TRUNC(SYSDATE))
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.CLDO_ID = TRLA.CLDO_ID
                AND TIVI.DEDO_ID = TRLA.DEDO_ID
                AND TIVI.TIVI_ESPLANTA = 1
            LEFT JOIN COMITES.ESCALAFON ESCA
                ON ESCA.PEGE_ID = PEGE.PEGE_ID
            LEFT JOIN (
                SELECT
                    PEGE_ID,
                    MAX(CAES_ID) KEEP (DENSE_RANK LAST ORDER BY DOCE_FECHACAMBIO NULLS FIRST) AS CAES_ID
                FROM ACADEMICO.DOCENTEACADEMICO
                WHERE CAES_ID IS NOT NULL
                GROUP BY PEGE_ID
            ) DA
                ON DA.PEGE_ID = PEGE.PEGE_ID
            LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                ON CACA.CACA_ID = ESCA.CACA_ID
            LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
                ON CAES.CAES_ID = CASE
                    WHEN ESCA.CACA_ID IS NOT NULL THEN NULL
                    ELSE COALESCE(ESCA.CAES_ID, DA.CAES_ID)
                END
            WHERE
                (:documento IS NULL
                    OR UPPER(PEGE.PEGE_DOCUMENTOIDENTIDAD)
                        LIKE UPPER('%' || :documento || '%'))
            AND
                (:nombre IS NULL
                    OR UPPER(PENG.PENG_PRIMERNOMBRE)
                        LIKE UPPER('%' || :nombre || '%')
                    OR UPPER(PENG.PENG_SEGUNDONOMBRE)
                        LIKE UPPER('%' || :nombre || '%')
                    OR UPPER(PENG.PENG_PRIMERAPELLIDO)
                        LIKE UPPER('%' || :nombre || '%')
                    OR UPPER(PENG.PENG_SEGUNDOAPELLIDO)
                        LIKE UPPER('%' || :nombre || '%'))
            ORDER BY
                PENG.PENG_PRIMERAPELLIDO,
                PENG.PENG_SEGUNDOAPELLIDO,
                PENG.PENG_PRIMERNOMBRE,
                PENG.PENG_SEGUNDONOMBRE
            """, nativeQuery = true)
    List<DocentePreasignacionProjection> searchCareerProfessorsForPreassignment(
            @Param("nombre") String nombre,
            @Param("documento") String documento);

    @Query(value = """
            SELECT
                PEGE.PEGE_ID AS id,
                TRIM(
                    PEGE.PEGE_DOCUMENTOIDENTIDAD || ' - ' ||
                    PENG.PENG_PRIMERAPELLIDO || ' ' ||
                    NVL(PENG.PENG_SEGUNDOAPELLIDO, '') || ' ' ||
                    PENG.PENG_PRIMERNOMBRE || ' ' ||
                    NVL(PENG.PENG_SEGUNDONOMBRE, '')
                ) AS label,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS codigo
            FROM GENERAL.PERSONAGENERAL PEGE
            INNER JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID
            WHERE PEGE.PEGE_DOCUMENTOIDENTIDAD IS NOT NULL
            ORDER BY PENG.PENG_PRIMERAPELLIDO,
                    PENG.PENG_SEGUNDOAPELLIDO,
                    PENG.PENG_PRIMERNOMBRE,
                    PENG.PENG_SEGUNDONOMBRE
            """, nativeQuery = true)
    List<CatalogoAdministracionProjection> findAdministrationOptions();

    @Query(value = """
            SELECT
                PEGE.PEGE_ID AS id,
                TRIM(
                    PEGE.PEGE_DOCUMENTOIDENTIDAD || ' - ' ||
                    PENG.PENG_PRIMERAPELLIDO || ' ' ||
                    NVL(PENG.PENG_SEGUNDOAPELLIDO, '') || ' ' ||
                    PENG.PENG_PRIMERNOMBRE || ' ' ||
                    NVL(PENG.PENG_SEGUNDONOMBRE, '')
                ) AS label,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS codigo
            FROM GENERAL.PERSONAGENERAL PEGE
            INNER JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID
            INNER JOIN TALENTOV3.TRABAJADORLABOR TRLA
                ON TRLA.PEGE_ID = PENG.PEGE_ID
            INNER JOIN RVDIES.TIPOVINCULACION TIVI
                ON TIVI.CLDO_ID = TRLA.CLDO_ID
                AND TIVI.DEDO_ID = TRLA.DEDO_ID
                AND TIVI.TIVI_ESPLANTA = 1
            WHERE PEGE.PEGE_DOCUMENTOIDENTIDAD IS NOT NULL
                AND (TRLA.TRLA_FECHAFINAL IS NULL OR TRLA.TRLA_FECHAFINAL >= TRUNC(SYSDATE))
            ORDER BY PENG.PENG_PRIMERAPELLIDO,
                    PENG.PENG_SEGUNDOAPELLIDO,
                    PENG.PENG_PRIMERNOMBRE,
                    PENG.PENG_SEGUNDONOMBRE
            """, nativeQuery = true)
    List<CatalogoAdministracionProjection> findCareerProfessorsOptions();

    @Query(value = """
            WITH NOVEDAD_ACTUAL AS (
                SELECT
                    NOCD.CADO_ID,
                    NOCD.PEGE_ID,
                    NOCD.NOCD_ESTADONOVEDAD,
                    NOCD.NOCD_ESTADOELIMINADO,
                    ROW_NUMBER() OVER (
                        PARTITION BY NOCD.CADO_ID
                        ORDER BY NOCD.NOCD_FECHACAMBIO DESC
                    ) AS RN
                FROM RVD.NOVEDADCARGADOCENTE NOCD
                WHERE NOCD.NOCD_ESTADONOVEDAD <> '2'
            )

            SELECT DISTINCT
                PEGE.PEGE_ID AS idPersonaGeneral,
                PEGE.PEGE_DOCUMENTOIDENTIDAD AS documentoIdentidad,

                PENG.PENG_PRIMERNOMBRE AS primerNombre,
                PENG.PENG_SEGUNDONOMBRE AS segundoNombre,
                PENG.PENG_PRIMERAPELLIDO AS primerApellido,
                PENG.PENG_SEGUNDOAPELLIDO AS segundoApellido,

                CACA.CACA_ID AS idCategoriaCatedratico,
                CACA.CACA_DESCRIPCION AS descripcionCategoriaCatedratico,
                ESCA.CAES_ID AS idCategoriaEscalafon,
                CAES.CAES_DESCRIPCION AS descripcionCategoriaEscalafon,

                ESCA.ESCA_ID AS idEscalafon,
                ESCA.MOCO_ID AS idModalidadContratacion,
                ESCA.ESCA_PUNTOS AS puntos,

                CAST(NULL AS NUMBER) AS idCargaDocente,
                CAST(NULL AS NUMBER) AS idCarga,
                CAST(NULL AS NUMBER) AS idConvocatoria,
                CAST(NULL AS NUMBER) AS idCoordinacion,
                CAST(NULL AS NUMBER) AS idModalidadContratacionCarga,
                CAST(NULL AS NUMBER) AS idFechasConvocatoria

            FROM GENERAL.PERSONAGENERAL PEGE

            INNER JOIN GENERAL.PERSONANATURALGENERAL PENG
                ON PENG.PEGE_ID = PEGE.PEGE_ID

            INNER JOIN COMITES.ESCALAFON ESCA
                ON ESCA.PEGE_ID = PEGE.PEGE_ID

            LEFT JOIN TALENTOV3.CATEGORIACATEDRATICO CACA
                ON CACA.CACA_ID = ESCA.CACA_ID
            LEFT JOIN ACADEMICO.CATEGORIAESCALAFON CAES
                ON CAES.CAES_ID = ESCA.CAES_ID

            WHERE ESCA.MOCO_ID = :idModalidadContratacion

            AND (
                :documento IS NULL
                OR UPPER(PEGE.PEGE_DOCUMENTOIDENTIDAD)
                    LIKE UPPER('%' || :documento || '%')
            )

            AND (
                :nombre IS NULL
                OR UPPER(PENG.PENG_PRIMERNOMBRE)
                    LIKE UPPER('%' || :nombre || '%')
                OR UPPER(PENG.PENG_SEGUNDONOMBRE)
                    LIKE UPPER('%' || :nombre || '%')
                OR UPPER(PENG.PENG_PRIMERAPELLIDO)
                    LIKE UPPER('%' || :nombre || '%')
                OR UPPER(PENG.PENG_SEGUNDOAPELLIDO)
                    LIKE UPPER('%' || :nombre || '%')
            )

            AND NOT EXISTS (
                SELECT 1
                FROM RVD.CARGADOCENTE CADO

                LEFT JOIN NOVEDAD_ACTUAL NOCD
                    ON NOCD.CADO_ID = CADO.CADO_ID
                    AND NOCD.RN = 1

                WHERE
                    (
                        /*
                        * Si existe una fotografía de novedad,
                        * esa fotografía manda.
                        */
                        (
                            NOCD.CADO_ID IS NOT NULL
                            AND NVL(
                                NOCD.NOCD_ESTADOELIMINADO,
                                '0'
                            ) = '0'
                        )

                        OR

                        /*
                        * Si nunca ha tenido una novedad válida,
                        * usamos directamente CARGADOCENTE.
                        */
                        (
                            NOCD.CADO_ID IS NULL
                            AND NVL(
                                CADO.CADO_VIGENTE,
                                '1'
                            ) = '1'
                        )
                    )

                    AND (
                        CASE
                            WHEN NOCD.CADO_ID IS NOT NULL
                                THEN NOCD.PEGE_ID
                            ELSE CADO.PEGE_ID
                        END
                    ) = PEGE.PEGE_ID
            )

            ORDER BY
                PENG.PENG_PRIMERAPELLIDO,
                PENG.PENG_SEGUNDOAPELLIDO,
                PENG.PENG_PRIMERNOMBRE,
                PENG.PENG_SEGUNDONOMBRE
            """, nativeQuery = true)
    List<DocentePreasignacionProjection> searchFreeProfessorsForNovelty(
            @Param("nombre") String nombre,
            @Param("documento") String documento,
            @Param("idModalidadContratacion") Long idModalidadContratacion
    );


    @Query("""
            SELECT DISTINCT pege
            FROM PersonaGeneralEntity pege
            INNER JOIN FETCH pege.personaNaturalGeneral peng
            WHERE
                UPPER(pege.documentoIdentidad)
                    LIKE UPPER(CONCAT('%', :term, '%'))

                OR UPPER(peng.primerNombre)
                    LIKE UPPER(CONCAT('%', :term, '%'))

                OR UPPER(peng.segundoNombre)
                    LIKE UPPER(CONCAT('%', :term, '%'))

                OR UPPER(peng.primerApellido)
                    LIKE UPPER(CONCAT('%', :term, '%'))

                OR UPPER(peng.segundoApellido)
                    LIKE UPPER(CONCAT('%', :term, '%'))

                OR UPPER(
                    CONCAT(
                        peng.primerNombre,
                        ' ',
                        peng.primerApellido
                    )
                ) LIKE UPPER(CONCAT('%', :term, '%'))

                OR UPPER(
                    CONCAT(
                        peng.primerNombre,
                        ' ',
                        COALESCE(peng.segundoNombre, ''),
                        ' ',
                        peng.primerApellido,
                        ' ',
                        COALESCE(peng.segundoApellido, '')
                    )
                ) LIKE UPPER(CONCAT('%', :term, '%'))

            ORDER BY
                peng.primerApellido,
                peng.primerNombre,
                pege.id
            """)
    List<PersonaGeneralEntity> searchPersonsForProfiles(

            @Param("term") String term,

            Pageable pageable

    );

    @Query("""
            SELECT DISTINCT pege
            FROM PersonaGeneralEntity pege
            INNER JOIN FETCH pege.personaNaturalGeneral peng
            WHERE pege.id IN :ids
            ORDER BY
                peng.primerApellido,
                peng.primerNombre,
                pege.id
            """)
    List<PersonaGeneralEntity> findPersonsForProfilesByIds(

            @Param("ids") List<Long> ids

    );

}
