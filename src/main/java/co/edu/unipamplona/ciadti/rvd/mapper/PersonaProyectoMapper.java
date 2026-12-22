/**
 * Aplicación: rvd
 * Archivo: PersonaProyectoMapper.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.mapper
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 09/11/2026
 * Modificaciones:
 * 09/11/2026 - Leonel Antonio Perez Rios - Creación inicial
 * 13/11/2026 - Mapeo de centro de costo, programa, funcion y data (extracción de funcion desde JSON)
 * 17/11/2026 - Extracción de nivel desde JSON data y parseo robusto con Jackson ObjectMapper
 * 17/11/2026 - Proyectos de la persona de una carga docente.
 */
package co.edu.unipamplona.ciadti.rvd.mapper;

import java.sql.Clob;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.mapstruct.Mapper;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.HorarioProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaProyectoListaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadDTO;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.GrupoCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PersonaProyectoCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PersonaProyectoListaProjection;

@Mapper(componentModel = "spring")
public interface PersonaProyectoMapper {

    String FIELD_FUNCION = "funcion";
    String FIELD_NIVEL = "nivel";
    String FIELD_HORARIO = "horario";
    String FIELD_ID_GRUPO = "idGrupo";
    String GROUP_LABEL_SEPARATOR = " | ";
    String PERIOD_LABEL_PREFIX = "Periodo ";
    String PERIOD_SEPARATOR = "-";

    ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    default PersonaProyectoListaDTO toPersonaProyectoListaDTO(
            PersonaProyectoListaProjection projection) {
        return toPersonaProyectoListaDTO(projection, Map.of());
    }

    default PersonaProyectoListaDTO toPersonaProyectoListaDTO(
            PersonaProyectoListaProjection projection,
            Map<Long, String> gruposPorId) {
        if (projection == null) {
            return null;
        }

        String data = extractStringData(projection.getData());
        String funcion = extractFuncion(data, projection.getFuncion());
        String nivel = extractField(data, FIELD_NIVEL);
        Long idGrupo = extractIdGrupo(data);
        String nombreGrupo = idGrupo != null && gruposPorId != null ? gruposPorId.get(idGrupo) : null;

        return new PersonaProyectoListaDTO(
                projection.getId(),
                projection.getIdProyecto(),
                projection.getIdPersonaGeneral(),
                projection.getNombreCompleto(),
                projection.getDocumento(),
                projection.getHoras(),
                projection.getObservacion(),
                projection.getIdCentroCosto(),
                projection.getCentroCostoNombre(),
                projection.getCentroCostoCodigo(),
                projection.getIdPrograma(),
                projection.getProgramaNombre(),
                projection.getProgramaCodigo(),
                idGrupo,
                nombreGrupo,
                funcion,
                nivel,
                data,
                projection.getEstado(),
                projection.getEsActivo()
        );
    }

    default List<PersonaProyectoListaDTO> toPersonaProyectoListaDTOList(
            List<PersonaProyectoListaProjection> list) {
        return toPersonaProyectoListaDTOList(list, Map.of());
    }

    default List<PersonaProyectoListaDTO> toPersonaProyectoListaDTOList(
            List<PersonaProyectoListaProjection> list,
            Map<Long, String> gruposPorId) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        Map<Long, String> grupos = gruposPorId == null ? Map.of() : gruposPorId;
        return list.stream().map(item -> toPersonaProyectoListaDTO(item, grupos)).toList();
    }

    default List<Long> idsGrupoFromLista(List<PersonaProyectoListaProjection> list) {
        if (list == null || list.isEmpty()) {
            return List.of();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (PersonaProyectoListaProjection item : list) {
            if (item == null) {
                continue;
            }
            Long idGrupo = extractIdGrupo(extractStringData(item.getData()));
            if (idGrupo != null) {
                ids.add(idGrupo);
            }
        }
        return new ArrayList<>(ids);
    }

    default List<Long> idsGrupoFromCarga(List<PersonaProyectoCargaProjection> projections) {
        if (projections == null || projections.isEmpty()) {
            return List.of();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (PersonaProyectoCargaProjection item : projections) {
            if (item == null) {
                continue;
            }
            Long idGrupo = extractIdGrupo(texto(item.getData()));
            if (idGrupo != null) {
                ids.add(idGrupo);
            }
        }
        return new ArrayList<>(ids);
    }

    default List<PersonaProyectoDTO> toDtoList(List<PersonaProyectoCargaProjection> projections) {
        return toDtoList(projections, Map.of());
    }

    default List<PersonaProyectoDTO> toDtoList(
            List<PersonaProyectoCargaProjection> projections,
            Map<Long, String> gruposPorId) {
        if (projections == null || projections.isEmpty()) {
            return List.of();
        }
        Map<Long, String> grupos = gruposPorId == null ? Map.of() : gruposPorId;
        return projections.stream().map(item -> toDto(item, grupos)).toList();
    }

    default PersonaProyectoDTO toDto(PersonaProyectoCargaProjection projection) {
        return toDto(projection, Map.of());
    }

    default PersonaProyectoDTO toDto(
            PersonaProyectoCargaProjection projection,
            Map<Long, String> gruposPorId) {
        if (projection == null) {
            return null;
        }
        String data = texto(projection.getData());
        JsonNode json = leer(data);
        Long idGrupo = campoLong(json, FIELD_ID_GRUPO);
        String nombreGrupo = idGrupo != null && gruposPorId != null ? gruposPorId.get(idGrupo) : null;
        return new PersonaProyectoDTO(
                projection.getId(),
                projection.getIdPersonaGeneral(),
                projection.getIdPrograma(),
                projection.getIdCentroCosto(),
                projection.getHoras(),
                projection.getObservacion(),
                new ProyectoDTO(
                        projection.getIdProyecto(),
                        projection.getIdProyectoPadre(),
                        tipoActividad(projection),
                        projection.getIdCoordinacion(),
                        materiaParticular(projection),
                        projection.getIdProyectoGrupo(),
                        projection.getNombre(),
                        projection.getDescripcion(),
                        projection.getActaConsejo(),
                        projection.getNumeroActa(),
                        projection.getFechaActa(),
                        projection.getCodigo(),
                        projection.getActivo()),
                campo(json, FIELD_FUNCION),
                campo(json, FIELD_NIVEL),
                horario(json),
                idGrupo,
                nombreGrupo);
    }

    default Map<Long, String> buildGroupLabelMap(List<GrupoCargaProjection> grupos) {
        if (grupos == null || grupos.isEmpty()) {
            return Map.of();
        }
        Map<Long, String> labels = new LinkedHashMap<>();
        for (GrupoCargaProjection grupo : grupos) {
            if (grupo == null || grupo.getId() == null) {
                continue;
            }
            String label = formatGroupLabel(grupo);
            if (label != null) {
                labels.putIfAbsent(grupo.getId(), label);
            }
        }
        return labels;
    }

    static String formatGroupLabel(GrupoCargaProjection grupo) {
        if (grupo == null || grupo.getNombre() == null || grupo.getNombre().isBlank()) {
            return null;
        }
        List<String> parts = new ArrayList<>();
        parts.add(grupo.getNombre().trim());
        String periodo = formatPeriodLabel(grupo.getAnio(), grupo.getPeriodo());
        if (periodo != null) {
            parts.add(periodo);
        }
        String tipoPeriodo = grupo.getTipoPeriodo();
        if (tipoPeriodo != null && !tipoPeriodo.isBlank()) {
            parts.add(tipoPeriodo.trim());
        }
        String unidadRegional = grupo.getNombreUnidadRegional();
        if (unidadRegional != null && !unidadRegional.isBlank()) {
            parts.add(unidadRegional.trim());
        }
        return String.join(GROUP_LABEL_SEPARATOR, parts);
    }

    private static String formatPeriodLabel(Long anio, String periodo) {
        if (anio == null) {
            return null;
        }
        String cleanPeriodo = periodo != null ? periodo.trim() : null;
        if (cleanPeriodo != null && !cleanPeriodo.isEmpty()) {
            return PERIOD_LABEL_PREFIX + anio + PERIOD_SEPARATOR + cleanPeriodo;
        }
        return PERIOD_LABEL_PREFIX + anio;
    }

    static Long extractIdGrupo(String data) {
        return campoLong(leer(data), FIELD_ID_GRUPO);
    }

    private static TipoActividadDTO tipoActividad(PersonaProyectoCargaProjection projection) {
        if (projection.getIdTipoActividad() == null) {
            return null;
        }
        return new TipoActividadDTO(
                projection.getIdTipoActividad(),
                projection.getIdTipoActividadPadre(),
                projection.getNombreTipoActividad(),
                projection.getDescripcionTipoActividad(),
                projection.getOrdenTipoActividad(),
                projection.getEstadoTipoActividad(),
                projection.getMinimoHorasTipoActividad(),
                projection.getMaximoHorasTipoActividad(),
                projection.getIdDependenciaTipoActividad(),
                projection.getDocenciaDirectaTipoActividad(),
                projection.getComponenteTipoActividad(),
                projection.getHorasPorSemestreTipoActividad(),
                projection.getAplicaProyectosTipoActividad());
    }

    private static MateriaParticularDTO materiaParticular(PersonaProyectoCargaProjection projection) {
        if (projection.getIdMateriaParticular() == null) {
            return null;
        }
        Long practicas = projection.getHorasPracticasMateriaParticular();
        Long teoricas = projection.getHorasTeoricasMateriaParticular();
        long horasDirectas = (practicas == null ? 0L : practicas) + (teoricas == null ? 0L : teoricas);
        boolean compartida = projection.getTipoMateriaParticular() != null
                && "MATERIACOMPARTIDA".equalsIgnoreCase(projection.getTipoMateriaParticular().trim());
        MateriaDTO materia = projection.getCodigoMateriaParticular() == null
                && projection.getNombreMateriaParticular() == null
                        ? null
                        : new MateriaDTO(
                                null,
                                projection.getCodigoMateriaParticular(),
                                projection.getNombreMateriaParticular(),
                                practicas,
                                teoricas,
                                projection.getHorasTeoricoPracticasMateriaParticular(),
                                null,
                                projection.getPonderacionMateriaParticular(),
                                horasDirectas,
                                projection.getCapacidadMateriaParticular(),
                                flag(projection.getTieneGrupoMateriaParticular()),
                                flag(projection.getEsElectivaMateriaParticular()),
                                null,
                                compartida,
                                projection.getDocentesPorGrupoMateriaParticular());
        ProgramaDTO programa = projection.getIdProgramaMateriaParticular() == null
                ? null
                : new ProgramaDTO(
                        projection.getIdProgramaMateriaParticular(),
                        projection.getNombreProgramaMateriaParticular(),
                        projection.getIdCentroCostoProgramaMateriaParticular() == null
                                ? null
                                : new CentroCostoDTO(
                                        projection.getIdCentroCostoProgramaMateriaParticular(),
                                        projection.getDescripcionCentroCostoProgramaMateriaParticular(),
                                        projection.getCodigoCentroCostoProgramaMateriaParticular()));
        return new MateriaParticularDTO(
                projection.getIdMateriaParticular(),
                materia,
                programa,
                projection.getTipoMateriaParticular(),
                projection.getDocentesPorGrupoMateriaParticular());
    }

    private static Boolean flag(Long value) {
        return value != null && value == 1L;
    }

    private static JsonNode leer(String data) {
        if (data == null || data.isBlank() || !data.trim().startsWith("{")) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readTree(data.trim());
        } catch (Exception ex) {
            return null;
        }
    }

    private static String campo(JsonNode json, String nombre) {
        if (json == null) {
            return null;
        }
        JsonNode nodo = json.get(nombre);
        if (nodo == null || nodo.isNull() || !nodo.isTextual() || nodo.asText().isBlank()) {
            return null;
        }
        return nodo.asText();
    }

    private static Long campoLong(JsonNode json, String nombre) {
        if (json == null) {
            return null;
        }
        JsonNode nodo = json.get(nombre);
        if (nodo == null || nodo.isNull()) {
            return null;
        }
        if (nodo.isIntegralNumber()) {
            long value = nodo.asLong();
            return value > 0 ? value : null;
        }
        if (nodo.isTextual()) {
            String text = nodo.asText().trim();
            if (text.isEmpty()) {
                return null;
            }
            try {
                long value = Long.parseLong(text);
                return value > 0 ? value : null;
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return null;
    }

    private static List<HorarioProyectoDTO> horario(JsonNode json) {
        if (json == null) {
            return List.of();
        }
        JsonNode nodos = json.get(FIELD_HORARIO);
        if (nodos == null || !nodos.isArray()) {
            return List.of();
        }
        List<HorarioProyectoDTO> horarios = new ArrayList<>();
        for (JsonNode nodo : nodos) {
            if (nodo == null || !nodo.isObject()) {
                continue;
            }
            horarios.add(new HorarioProyectoDTO(
                    campo(nodo, "dia"),
                    campo(nodo, "horaInicio"),
                    campo(nodo, "horaFin")));
        }
        return horarios;
    }

    private static String texto(Clob clob) {
        if (clob == null) {
            return null;
        }
        try {
            long length = clob.length();
            if (length == 0) {
                return "";
            }
            int size = length > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) length;
            return clob.getSubString(1, size);
        } catch (SQLException ex) {
            throw new IllegalStateException("No se pudo leer PEPR_DATA.", ex);
        }
    }

    private String extractFuncion(String data, String defaultFuncion) {
        String extracted = extractField(data, FIELD_FUNCION);
        if (extracted != null && !extracted.isBlank()) {
            return extracted;
        }
        if (defaultFuncion != null && !defaultFuncion.isBlank()) {
            return defaultFuncion;
        }
        if (data != null && !data.trim().startsWith("{")) {
            return data.trim();
        }
        return null;
    }

    private String extractField(String data, String field) {
        if (data == null || data.isBlank()) {
            return null;
        }
        String trimmed = data.trim();
        if (!trimmed.startsWith("{")) {
            return null;
        }
        try {
            JsonNode root = OBJECT_MAPPER.readTree(trimmed);
            JsonNode node = root.get(field);
            return (node != null && !node.isNull()) ? node.asText() : null;
        } catch (Exception e) {
            return null;
        }
    }

    private String extractStringData(Object rawData) {
        if (rawData == null) {
            return null;
        }
        if (rawData instanceof String str) {
            return str;
        }
        if (rawData instanceof java.sql.Clob clob) {
            try {
                long len = clob.length();
                if (len <= 0) {
                    return null;
                }
                return clob.getSubString(1, (int) Math.min(len, Integer.MAX_VALUE));
            } catch (Exception e) {
                return null;
            }
        }
        return rawData.toString();
    }
}
