/**
 * Aplicación: rvd
 * Archivo: AlcanceTransicionCarga.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 03/12/2026
 * Modificaciones:
 * 03/12/2026 - Creación inicial. Alcance de la fase antes de cambiar el estado.
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;

@FunctionalInterface
public interface AlcanceTransicionCarga {

    void validar(CargaDocenteEntity carga, EstadosEntity estadoActual, Long idPersona);
}
