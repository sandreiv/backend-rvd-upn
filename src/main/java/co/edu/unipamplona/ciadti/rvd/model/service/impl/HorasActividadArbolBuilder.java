/**
 * Aplicación: rvd
 * Archivo: HorasActividadArbolBuilder.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: Leonel Perez
 * Fecha de creación: 24/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import co.edu.unipamplona.ciadti.rvd.model.dto.ActividadBloqueHorasDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalHorasCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaHorasTipoActividadProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.HorasTipoActividadProjection;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
class HorasActividadArbolBuilder {

    private static final Comparator<TipoActividadesEntity> ORDEN_ACTIVIDAD =
            Comparator.comparing(TipoActividadesEntity::getOrden, Comparator.nullsLast(String::compareTo))
                    .thenComparing(TipoActividadesEntity::getNombre, Comparator.nullsLast(String::compareTo))
                    .thenComparing(TipoActividadesEntity::getId, Comparator.nullsLast(Long::compareTo));

    private final TipoActividadesRepository tipoActividadesRepository;

    List<TotalHorasCargaDTO> construirArbolHoras(List<HorasTipoActividadProjection> horasDirectas) {
        if (horasDirectas == null || horasDirectas.isEmpty()) {
            return List.of();
        }

        Map<Long, TipoActividadesEntity> catalogoPorId = cargarCatalogoActividades();
        Map<Long, BigDecimal> horasPorNodo = new LinkedHashMap<>();
        Map<Long, TipoActividadesEntity> nodosIncluidos = new LinkedHashMap<>();

        for (HorasTipoActividadProjection registro : horasDirectas) {
            if (registro == null || registro.getIdTipoActividad() == null) {
                continue;
            }
            TipoActividadesEntity actual = catalogoPorId.get(registro.getIdTipoActividad());
            if (actual == null) {
                continue;
            }

            horasPorNodo.merge(actual.getId(), valorHoras(registro.getHoras()), BigDecimal::add);
            incluirCadenaAncestros(actual, catalogoPorId, nodosIncluidos);
        }

        if (nodosIncluidos.isEmpty()) {
            return List.of();
        }

        List<TipoActividadesEntity> ordenados = nodosIncluidos.values().stream()
                .sorted(ORDEN_ACTIVIDAD)
                .toList();

        Map<Long, List<TipoActividadesEntity>> hijosPorPadre = new LinkedHashMap<>();
        List<TipoActividadesEntity> raices = new ArrayList<>();
        for (TipoActividadesEntity nodo : ordenados) {
            Long idPadre = nodo.getIdPadre();
            if (idPadre == null || !nodosIncluidos.containsKey(idPadre)) {
                raices.add(nodo);
            } else {
                hijosPorPadre.computeIfAbsent(idPadre, ignored -> new ArrayList<>()).add(nodo);
            }
        }

        List<TotalHorasCargaDTO> arbol = new ArrayList<>(raices.size());
        for (TipoActividadesEntity raiz : raices) {
            arbol.add(construirNodoArbol(raiz, horasPorNodo, hijosPorPadre, new HashSet<>()));
        }
        return List.copyOf(arbol);
    }

    Map<Long, List<ActividadBloqueHorasDTO>> construirBloquesRaizPorCarga(
            List<CargaHorasTipoActividadProjection> horasPorCarga) {
        if (horasPorCarga == null || horasPorCarga.isEmpty()) {
            return Map.of();
        }

        Map<Long, TipoActividadesEntity> catalogoPorId = cargarCatalogoActividades();
        Map<Long, TipoActividadesEntity> raizCache = new HashMap<>();
        Map<Long, Map<Long, BigDecimal>> horasPorCargaYRaiz = new LinkedHashMap<>();

        for (CargaHorasTipoActividadProjection registro : horasPorCarga) {
            if (registro == null
                    || registro.getIdCargaDocente() == null
                    || registro.getIdTipoActividad() == null) {
                continue;
            }
            TipoActividadesEntity raiz = resolverActividadRaiz(
                    registro.getIdTipoActividad(), catalogoPorId, raizCache);
            if (raiz == null || raiz.getId() == null) {
                continue;
            }

            horasPorCargaYRaiz
                    .computeIfAbsent(registro.getIdCargaDocente(), ignored -> new LinkedHashMap<>())
                    .merge(raiz.getId(), valorHoras(registro.getHoras()), BigDecimal::add);
        }

        Map<Long, List<ActividadBloqueHorasDTO>> resultado = new HashMap<>();
        for (Map.Entry<Long, Map<Long, BigDecimal>> entry : horasPorCargaYRaiz.entrySet()) {
            List<ActividadBloqueHorasDTO> bloques = entry.getValue().entrySet().stream()
                    .map(bloqueEntry -> Map.entry(
                            catalogoPorId.get(bloqueEntry.getKey()),
                            bloqueEntry.getValue()))
                    .filter(pair -> pair.getKey() != null)
                    .sorted(Comparator.comparing(Map.Entry::getKey, ORDEN_ACTIVIDAD))
                    .map(pair -> new ActividadBloqueHorasDTO(
                            pair.getKey().getId(),
                            pair.getKey().getNombre(),
                            pair.getValue()))
                    .toList();
            resultado.put(entry.getKey(), bloques);
        }
        return resultado;
    }

    private Map<Long, TipoActividadesEntity> cargarCatalogoActividades() {
        Map<Long, TipoActividadesEntity> catalogo = new HashMap<>();
        for (TipoActividadesEntity actividad : tipoActividadesRepository.findAll()) {
            if (actividad != null && actividad.getId() != null) {
                catalogo.put(actividad.getId(), actividad);
            }
        }
        return catalogo;
    }

    private void incluirCadenaAncestros(
            TipoActividadesEntity origen,
            Map<Long, TipoActividadesEntity> catalogoPorId,
            Map<Long, TipoActividadesEntity> nodosIncluidos) {
        TipoActividadesEntity cursor = origen;
        Set<Long> visitados = new HashSet<>();

        while (cursor != null
                && cursor.getId() != null
                && visitados.add(cursor.getId())) {
            nodosIncluidos.putIfAbsent(cursor.getId(), cursor);
            Long idPadre = cursor.getIdPadre();
            cursor = idPadre == null ? null : catalogoPorId.get(idPadre);
        }
    }

    private TipoActividadesEntity resolverActividadRaiz(
            Long idTipoActividad,
            Map<Long, TipoActividadesEntity> catalogoPorId,
            Map<Long, TipoActividadesEntity> raizCache) {
        if (raizCache.containsKey(idTipoActividad)) {
            return raizCache.get(idTipoActividad);
        }

        TipoActividadesEntity cursor = catalogoPorId.get(idTipoActividad);
        if (cursor == null) {
            return null;
        }

        Set<Long> visitados = new HashSet<>();
        TipoActividadesEntity ultimoValido = cursor;

        while (cursor != null
                && cursor.getId() != null
                && visitados.add(cursor.getId())) {
            ultimoValido = cursor;
            Long idPadre = cursor.getIdPadre();
            if (idPadre == null) {
                break;
            }
            TipoActividadesEntity padre = catalogoPorId.get(idPadre);
            if (padre == null) {
                break;
            }
            cursor = padre;
        }

        TipoActividadesEntity raiz = ultimoValido.getIdPadre() == null ? ultimoValido : null;
        raizCache.put(idTipoActividad, raiz);
        return raiz;
    }

    private TotalHorasCargaDTO construirNodoArbol(
            TipoActividadesEntity nodo,
            Map<Long, BigDecimal> horasPorNodo,
            Map<Long, List<TipoActividadesEntity>> hijosPorPadre,
            Set<Long> visitados) {
        if (nodo.getId() == null || !visitados.add(nodo.getId())) {
            return new TotalHorasCargaDTO(nodo.getId(), nodo.getNombre(), BigDecimal.ZERO, List.of());
        }

        List<TotalHorasCargaDTO> hijos = new ArrayList<>();
        BigDecimal total = valorHoras(horasPorNodo.get(nodo.getId()));
        for (TipoActividadesEntity hijo : hijosPorPadre.getOrDefault(nodo.getId(), List.of())) {
            TotalHorasCargaDTO hijoDto = construirNodoArbol(hijo, horasPorNodo, hijosPorPadre, visitados);
            hijos.add(hijoDto);
            total = total.add(valorHoras(hijoDto.horas()));
        }
        return new TotalHorasCargaDTO(nodo.getId(), nodo.getNombre(), total, List.copyOf(hijos));
    }

    private static BigDecimal valorHoras(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
