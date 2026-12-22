/**
 * Aplicación: rvd
 * Archivo: ProyectosRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 27/07/2026
 * Modificaciones:
 * 27/07/2026 - Sebastian Jaimes - Creación inicial
 * 09/11/2026 - Leonel Antonio Perez Rios - Adaptación de consultas para gestión de proyectos sin campos de estado inexistentes
 * 10/11/2026 - Leonel Antonio Perez Rios - Adición de consulta para árbol completo de proyectos y productos
 * 17/11/2026 - Inclusión de idProyectoGrupo y nombreProyectoGrupo
 * 19/11/2026 - Optimización de consultas de conteo con LEFT JOIN agrupados para evitar N+1 y soporte de borrado masivo
 */
package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.ProyectosEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionOpcionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ProyectosListaProjection;

public interface ProyectosRepository extends JpaRepository<ProyectosEntity, Long> {

    @Query(value = """
            SELECT
                PROY.PROY_ID AS id,
                PROY.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS nombreTipoActividad,
                PROY.COOR_ID AS idCoordinacion,
                COALESCE(UNID_AREA.UNID_NOMBRE, 'Coordinación ' || PROY.COOR_ID) AS nombreCoordinacion,
                PROY.PROY_IDPROYECTO AS idProyectoPadre,
                PROY.MAPA_ID AS idMateriaTdg,
                MAPA.MATE_CODIGOMATERIA AS codigoMateriaParticular,
                MATE_MAPA.MATE_NOMBRE AS nombreMateriaParticular,
                MAPA.PROG_ID AS idProgramaMateriaParticular,
                PROG_MAPA.PROG_CODIGOPROGRAMA AS codigoProgramaMateriaParticular,
                PROG_MAPA.PROG_NOMBRE AS nombreProgramaMateriaParticular,
                MAPA.MAPA_TIPOMATERIA AS tipoMateriaParticular,
                PROY.PRGR_ID AS idProyectoGrupo,
                PRGR.PRGR_NOMBRE AS nombreProyectoGrupo,
                PROY.PROY_CODIGO AS codigo,
                PROY.PROY_NOMBRE AS nombre,
                PROY.PROY_DESCRIPCION AS descripcion,
                PROY.PROY_ACTACONSEJO AS actaConsejo,
                PROY.PROY_NUMEROACTA AS numeroActa,
                PROY.PROY_FECHAACTA AS fechaActa,
                PROY.PROY_ACTIVO AS activo,
                COALESCE(DOC_AGG.totalDocentes, 0) AS totalDocentes,
                COALESCE(EST_AGG.totalEstudiantes, 0) AS totalEstudiantes
            FROM RVDIES.PROYECTOS PROY
            LEFT JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = PROY.TIAC_ID
            LEFT JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = PROY.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            LEFT JOIN RVDIES.PROYECTOGRUPO PRGR
                ON PRGR.PRGR_ID = PROY.PRGR_ID
            LEFT JOIN RVDIES.MATERIAPARTICULAR MAPA
                ON MAPA.MAPA_ID = PROY.MAPA_ID
            LEFT JOIN ACADEMICO.MATERIA MATE_MAPA
                ON MATE_MAPA.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG_MAPA
                ON PROG_MAPA.PROG_ID = MAPA.PROG_ID
            LEFT JOIN (
                SELECT PROY_ID, COUNT(1) AS totalDocentes
                FROM RVDIES.PERSONAPROYECTO
                GROUP BY PROY_ID
            ) DOC_AGG ON DOC_AGG.PROY_ID = PROY.PROY_ID
            LEFT JOIN (
                SELECT PROY_ID, COUNT(1) AS totalEstudiantes
                FROM RVDIES.ESTUDIANTES
                GROUP BY PROY_ID
            ) EST_AGG ON EST_AGG.PROY_ID = PROY.PROY_ID
            WHERE PROY.PROY_IDPROYECTO IS NULL
            ORDER BY PROY.PROY_NOMBRE
            """, nativeQuery = true)
    List<ProyectosListaProjection> findParentProjectsList();

    @Query(value = """
            SELECT
                PROY.PROY_ID AS id,
                PROY.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS nombreTipoActividad,
                PROY.COOR_ID AS idCoordinacion,
                COALESCE(UNID_AREA.UNID_NOMBRE, 'Coordinación ' || PROY.COOR_ID) AS nombreCoordinacion,
                PROY.PROY_IDPROYECTO AS idProyectoPadre,
                PROY.MAPA_ID AS idMateriaTdg,
                MAPA.MATE_CODIGOMATERIA AS codigoMateriaParticular,
                MATE_MAPA.MATE_NOMBRE AS nombreMateriaParticular,
                MAPA.PROG_ID AS idProgramaMateriaParticular,
                PROG_MAPA.PROG_CODIGOPROGRAMA AS codigoProgramaMateriaParticular,
                PROG_MAPA.PROG_NOMBRE AS nombreProgramaMateriaParticular,
                MAPA.MAPA_TIPOMATERIA AS tipoMateriaParticular,
                PROY.PRGR_ID AS idProyectoGrupo,
                PRGR.PRGR_NOMBRE AS nombreProyectoGrupo,
                PROY.PROY_CODIGO AS codigo,
                PROY.PROY_NOMBRE AS nombre,
                PROY.PROY_DESCRIPCION AS descripcion,
                PROY.PROY_ACTACONSEJO AS actaConsejo,
                PROY.PROY_NUMEROACTA AS numeroActa,
                PROY.PROY_FECHAACTA AS fechaActa,
                PROY.PROY_ACTIVO AS activo,
                COALESCE(DOC_AGG.totalDocentes, 0) AS totalDocentes,
                COALESCE(EST_AGG.totalEstudiantes, 0) AS totalEstudiantes
            FROM RVDIES.PROYECTOS PROY
            LEFT JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = PROY.TIAC_ID
            LEFT JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = PROY.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            LEFT JOIN RVDIES.PROYECTOGRUPO PRGR
                ON PRGR.PRGR_ID = PROY.PRGR_ID
            LEFT JOIN RVDIES.MATERIAPARTICULAR MAPA
                ON MAPA.MAPA_ID = PROY.MAPA_ID
            LEFT JOIN ACADEMICO.MATERIA MATE_MAPA
                ON MATE_MAPA.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG_MAPA
                ON PROG_MAPA.PROG_ID = MAPA.PROG_ID
            LEFT JOIN (
                SELECT PROY_ID, COUNT(1) AS totalDocentes
                FROM RVDIES.PERSONAPROYECTO
                GROUP BY PROY_ID
            ) DOC_AGG ON DOC_AGG.PROY_ID = PROY.PROY_ID
            LEFT JOIN (
                SELECT PROY_ID, COUNT(1) AS totalEstudiantes
                FROM RVDIES.ESTUDIANTES
                GROUP BY PROY_ID
            ) EST_AGG ON EST_AGG.PROY_ID = PROY.PROY_ID
            WHERE (:idCoordinacion IS NULL
                   OR PROY.COOR_ID = :idCoordinacion
                   OR PROY.PROY_IDPROYECTO IN (
                       SELECT P_PADRE.PROY_ID FROM RVDIES.PROYECTOS P_PADRE WHERE P_PADRE.COOR_ID = :idCoordinacion
                   ))
            ORDER BY
                NVL(PROY.PROY_IDPROYECTO, PROY.PROY_ID),
                PROY.PROY_IDPROYECTO NULLS FIRST,
                PROY.PROY_NOMBRE
            """, nativeQuery = true)
    List<ProyectosListaProjection> findAllProjectsList(@Param("idCoordinacion") Long idCoordinacion);

    @Query(value = """
            SELECT
                PROY.PROY_ID AS id,
                PROY.TIAC_ID AS idTipoActividad,
                TIAC.TIAC_NOMBRE AS nombreTipoActividad,
                PROY.COOR_ID AS idCoordinacion,
                COALESCE(UNID_AREA.UNID_NOMBRE, 'Coordinación ' || PROY.COOR_ID) AS nombreCoordinacion,
                PROY.PROY_IDPROYECTO AS idProyectoPadre,
                PROY.MAPA_ID AS idMateriaTdg,
                MAPA.MATE_CODIGOMATERIA AS codigoMateriaParticular,
                MATE_MAPA.MATE_NOMBRE AS nombreMateriaParticular,
                MAPA.PROG_ID AS idProgramaMateriaParticular,
                PROG_MAPA.PROG_CODIGOPROGRAMA AS codigoProgramaMateriaParticular,
                PROG_MAPA.PROG_NOMBRE AS nombreProgramaMateriaParticular,
                MAPA.MAPA_TIPOMATERIA AS tipoMateriaParticular,
                PROY.PRGR_ID AS idProyectoGrupo,
                PRGR.PRGR_NOMBRE AS nombreProyectoGrupo,
                PROY.PROY_CODIGO AS codigo,
                PROY.PROY_NOMBRE AS nombre,
                PROY.PROY_DESCRIPCION AS descripcion,
                PROY.PROY_ACTACONSEJO AS actaConsejo,
                PROY.PROY_NUMEROACTA AS numeroActa,
                PROY.PROY_FECHAACTA AS fechaActa,
                PROY.PROY_ACTIVO AS activo,
                COALESCE(DOC_AGG.totalDocentes, 0) AS totalDocentes,
                COALESCE(EST_AGG.totalEstudiantes, 0) AS totalEstudiantes
            FROM RVDIES.PROYECTOS PROY
            LEFT JOIN RVDIES.TIPOACTIVIDADES TIAC
                ON TIAC.TIAC_ID = PROY.TIAC_ID
            LEFT JOIN RVDIES.COORDINACIONES COOR
                ON COOR.COOR_ID = PROY.COOR_ID
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            LEFT JOIN RVDIES.PROYECTOGRUPO PRGR
                ON PRGR.PRGR_ID = PROY.PRGR_ID
            LEFT JOIN RVDIES.MATERIAPARTICULAR MAPA
                ON MAPA.MAPA_ID = PROY.MAPA_ID
            LEFT JOIN ACADEMICO.MATERIA MATE_MAPA
                ON MATE_MAPA.MATE_CODIGOMATERIA = MAPA.MATE_CODIGOMATERIA
            LEFT JOIN ACADEMICO.PROGRAMA PROG_MAPA
                ON PROG_MAPA.PROG_ID = MAPA.PROG_ID
            LEFT JOIN (
                SELECT PROY_ID, COUNT(1) AS totalDocentes
                FROM RVDIES.PERSONAPROYECTO
                GROUP BY PROY_ID
            ) DOC_AGG ON DOC_AGG.PROY_ID = PROY.PROY_ID
            LEFT JOIN (
                SELECT PROY_ID, COUNT(1) AS totalEstudiantes
                FROM RVDIES.ESTUDIANTES
                GROUP BY PROY_ID
            ) EST_AGG ON EST_AGG.PROY_ID = PROY.PROY_ID
            WHERE PROY.PROY_IDPROYECTO = :idProyecto
            ORDER BY PROY.PROY_NOMBRE
            """, nativeQuery = true)
    List<ProyectosListaProjection> findProductsByParentProjectId(@Param("idProyecto") Long idProyecto);

    boolean existsByIdProyectoPadre(Long idProyectoPadre);

    boolean existsByIdProyectoPadreIn(List<Long> ids);

    @Query(value = """
            SELECT
                COOR.COOR_ID AS id,
                COALESCE(UNID_AREA.UNID_NOMBRE, 'Coordinación ' || COOR.COOR_ID) AS nombre,
                COOR.COOR_ESACADEMICA AS descripcion
            FROM RVDIES.COORDINACIONES COOR
            LEFT JOIN ACADEMICO.UNIDAD UNID_AREA
                ON UNID_AREA.UNID_ID = COOR.UNID_IDAREA
            WHERE (
                :term IS NULL
                OR LOWER(UNID_AREA.UNID_NOMBRE) LIKE '%' || LOWER(:term) || '%'
                OR TO_CHAR(COOR.COOR_ID) = :term
            )
            ORDER BY UNID_AREA.UNID_NOMBRE ASC
            FETCH FIRST 30 ROWS ONLY
            """, nativeQuery = true)
    List<CoordinacionOpcionProjection> searchCoordinations(@Param("term") String term);
}
