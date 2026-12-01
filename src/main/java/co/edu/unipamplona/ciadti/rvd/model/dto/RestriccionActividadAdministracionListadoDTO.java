/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadAdministracionListadoDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Juan Diego Florez Vera - Creación inicial para administración de tablas básicas
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

/**
 * Fila del catálogo RVDIES.RESTRICCIONACTIVIDADES.
 *
 * <p>Trae los nombres ya resueltos del tipo de vinculación y de la actividad
 * (relaciones lógicas, sin FK declarada).</p>
 */
public record RestriccionActividadAdministracionListadoDTO(
        Long id,
        Long idTipoVinculacion,
        String tipoVinculacion,
        Long idTipoActividad,
        String tipoActividad
) {}
