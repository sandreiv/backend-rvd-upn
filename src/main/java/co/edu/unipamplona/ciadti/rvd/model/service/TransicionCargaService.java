/**
 * Aplicación: rvd
 * Archivo: TransicionCargaService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 03/12/2026
 * Modificaciones:
 * 03/12/2026 - Creación inicial. Transición de estado de la carga por perfil.
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;

public interface TransicionCargaService {

    List<EstadoDTO> listNextStates(
            Long idEstado,
            String codigoPerfil);

    void changeLoadState(
            CambioEstadoCargaFormularioDTO dto,
            String codigoPerfil,
            AlcanceTransicionCarga alcance);

    void changePublicLoadState(
            CambioEstadoCargaFormularioDTO dto,
            AlcanceTransicionCarga alcance);
}