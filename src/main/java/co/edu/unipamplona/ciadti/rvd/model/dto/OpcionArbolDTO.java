/**
 * Aplicación: rvd
 * Archivo: OpcionArbolDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/11/2026
 * Modificaciones:
 * 30/11/2026 - Juan Diego Florez Vera - Creación inicial: opción de catálogo con
 *              jerarquía (idPadre) para el componente app-tree-select del frontend
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

/**
 * Opción de catálogo jerárquica.
 *
 * <p>El frontend la consume el componente {@code app-tree-select}, que usa
 * {@code idPadre} para armar el árbol y {@code esSeleccionable} para decidir
 * si el nodo puede elegirse o sólo sirve de contexto.</p>
 */
public record OpcionArbolDTO(
        Long id,
        Long idPadre,
        String nombre,
        String orden,
        Boolean esSeleccionable
) {}
