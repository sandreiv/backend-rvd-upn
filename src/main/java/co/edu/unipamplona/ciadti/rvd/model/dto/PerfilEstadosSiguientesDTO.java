/**
 * Aplicación: rvd
 * Archivo: PerfilEstadosSiguientesDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.util.List;

public record PerfilEstadosSiguientesDTO(
        Long idPerfil,
        String nombrePerfil,
        List<EstadoDTO> estadosSiguientes
) {}
