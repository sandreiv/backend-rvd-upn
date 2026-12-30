/**
 * Aplicación: rvd
 * Archivo: GenerarNormaFormularioDTO.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.dto
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 26/12/2026
 * Modificaciones:
 * 26/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.dto;

import java.time.LocalDate;
import java.util.List;

public record GenerarNormaFormularioDTO(
    String nombrePlantilla,
    Integer anioVigencia,
    Long idTipoNormaGeneral,
    Long idEntidadEmisora,
    LocalDate fechaRectoral,
    String numeroRectoral,
    String adicionalRectoral,
    LocalDate fechaNegociaciones,
    LocalDate fechaVinculoInvestigadores,
    String numeroVinculoInvestigadores,
    LocalDate fechaVinculacionInvestigadores,
    LocalDate fechaCiarp,
    String numeroCiarp,
    LocalDate fechaCdp,
    String numeroCdp,
    String descripcion,
    String numeroNorma,
    LocalDate fechaExpedicion,
    LocalDate fechaInicioVigencia,
    LocalDate fechaFinVigencia,
    List<FirmasNormaResolucionDocenteDTO> firmas,
    List<FechasNormaResolucionDocenteDTO> docentes
) {}