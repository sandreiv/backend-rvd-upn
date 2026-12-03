/**
 * Aplicación: rvd
 * Archivo: PerfilSesionDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Perfil RVD activo de la persona autenticada
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

public record PerfilSesionDTO(
        Long idPerfil,
        String nombre,
        String codigo
) {
}
