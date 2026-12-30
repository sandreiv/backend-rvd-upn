/**
 * Aplicación: rvd
 * Archivo: ResolucionPdfService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/12/2026
 * Modificaciones:
 * 30/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.FileDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoContratoCargaDocenteEntity;

public interface ResolucionPdfService {

    FileDTO generateNormPdf(List<DocumentoContratoCargaDocenteEntity> documentos, String nombrePlantilla);
}