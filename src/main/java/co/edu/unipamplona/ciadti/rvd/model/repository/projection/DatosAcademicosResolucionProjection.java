/**
 * Aplicación: rvd
 * Archivo: DatosAcademicosResolucionProjection.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.repository.projection
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 28/12/2026
 * Modificaciones:
 * 28/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.repository.projection;

public interface DatosAcademicosResolucionProjection {

    Long getIdCargaDocente();
    Long getIdPersonaGeneral();
    String getDocumentoIdentidad();
    String getNombreCompleto();
    String getFacultad();
    String getDepartamento();
    String getCategoria();
}