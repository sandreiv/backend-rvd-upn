/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadAdministracionFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Juan Diego Florez Vera - Creación inicial para administración de tablas básicas
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

/**
 * Datos del formulario de restricciones de actividades.
 *
 * <p>La actividad debe ser de primer nivel (RVDIES.TIPOACTIVIDADES.TIAC_IDPADRE
 * es NULL): restringir una actividad intermedia ocultaría todo su subárbol.</p>
 */
public record RestriccionActividadAdministracionFormularioDTO(
        Long idTipoVinculacion,
        Long idTipoActividad
) {}
