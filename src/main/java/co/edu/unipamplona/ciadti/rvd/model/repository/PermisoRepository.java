/**
 * Aplicación: rvd
 * Archivo: PermisoRepository.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Creación inicial
 * 03/12/2026 - Destinos permitidos por estado, perfil y persona.
 */

package co.edu.unipamplona.ciadti.rvd.model.repository;

import java.util.Collection;

import java.util.List;
import java.math.BigDecimal;

import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import co.edu.unipamplona.ciadti.rvd.model.entity.PermisoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.EstadoDestinoProjection;

public interface PermisoRepository
        extends JpaRepository<PermisoEntity, Long> {

    List<PermisoEntity> findAllByIdPerfil(
            Long idPerfil
    );

    boolean existsByIdPerfil(
            Long idPerfil
    );

    boolean existsByIdEstadoSiguiente(
            Long idEstadoSiguiente
    );

    @Query(value = """
            SELECT DISTINCT
                ESTA.ESTA_ID AS id,
                ESTA.ESTA_NOMBRE AS nombre,
                ESTA.ESTA_DESCRIPCION AS descripcion,
                ESTA.ESTA_TIPO AS tipo,
                ESTA.ESTA_ORDEN AS orden
            FROM RVDIES.ESTADOSIGUIENTE ESSI
            INNER JOIN RVDIES.ESTADOS ESTA
                ON ESTA.ESTA_ID = ESSI.ESTA_IDDESTINO
            INNER JOIN RVDIES.PERMISOS PERM
                ON PERM.ESSI_ID = ESSI.ESSI_ID
            INNER JOIN RVDIES.PERFILES PERF
                ON PERF.PERF_ID = PERM.PERF_ID
            INNER JOIN RVDIES.PERFILPERSONA PEPE
                ON PEPE.PERF_ID = PERF.PERF_ID
            WHERE ESSI.ESTA_IDORIGEN = :idEstado
              AND UPPER(TRIM(PERF.PERF_CODIGO)) = UPPER(TRIM(:codigoPerfil))
              AND PEPE.PEGE_ID = :idPersona
              AND PEPE.PEPE_ESTADO = :estadoActivo
            """, nativeQuery = true)
    List<EstadoDestinoProjection> findDestinosPermitidos(
            @Param("idEstado") Long idEstado,
            @Param("codigoPerfil") String codigoPerfil,
            @Param("idPersona") Long idPersona,
            @Param("estadoActivo") String estadoActivo);

    @Query(value = """
            SELECT DISTINCT
                ESTA.ESTA_ID AS id,
                ESTA.ESTA_NOMBRE AS nombre,
                ESTA.ESTA_DESCRIPCION AS descripcion,
                ESTA.ESTA_TIPO AS tipo,
                ESTA.ESTA_ORDEN AS orden
            FROM RVDIES.ESTADOSIGUIENTE ESSI
            INNER JOIN RVDIES.ESTADOS ESTA
                ON ESTA.ESTA_ID = ESSI.ESTA_IDDESTINO
            INNER JOIN RVDIES.PERMISOS PERM
                ON PERM.ESSI_ID = ESSI.ESSI_ID
            INNER JOIN RVDIES.PERFILES PERF
                ON PERF.PERF_ID = PERM.PERF_ID
            WHERE ESSI.ESTA_IDORIGEN = :idEstado
              AND PERF.PERF_ID = :idPerfil
            """, nativeQuery = true)
    List<EstadoDestinoProjection> findDestinosPermitidosByPerfilId(
            @Param("idEstado") Long idEstado,
            @Param("idPerfil") Long idPerfil);

    boolean existsByIdPerfilAndIdEstadoSiguiente(Long idPerfil, Long idEstadoSiguiente);

    boolean existsByIdPerfilInAndIdEstadoSiguiente(Collection<Long> idsPerfil, Long idEstadoSiguiente);

    @Procedure(name = "PermisoEntity.deleteByProcedure")
    BigDecimal deleteByProcedure(
            @Param("P_PERM_ID") Long id,
            @Param("P_PERM_REGISTRADOPOR") String registradoPor
    );
}