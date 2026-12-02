/**
 * Aplicación: rvd
 * Archivo: TipoVinculacionConDocentesListadoDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Creación inicial. Listado compuesto de tipos con docentes.
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record TipoVinculacionConDocentesListadoDTO(
        List<TipoVinculacionConDocentesDTO> tipoVinculaciones
) {}
