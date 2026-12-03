/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadAdministracionMapper.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.mapper
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Juan Diego Florez Vera - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.OpcionAgrupadaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.IdNombreGrupoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.RestriccionActividadAdministracionProjection;

@Mapper(componentModel = "spring")
public interface RestriccionActividadAdministracionMapper {

    RestriccionActividadAdministracionListadoDTO toListadoDTO(
            RestriccionActividadAdministracionProjection projection
    );

    List<RestriccionActividadAdministracionListadoDTO> toListadoDTOList(
            List<RestriccionActividadAdministracionProjection> list
    );

    OpcionAgrupadaDTO toOpcionDTO(
            IdNombreGrupoProjection projection
    );

    List<OpcionAgrupadaDTO> toOpcionDTOList(
            List<IdNombreGrupoProjection> list
    );
}
