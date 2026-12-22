/**
 * Aplicación: rvd
 * Archivo: ProyectosServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 09/11/2026
 * Modificaciones:
 * 09/11/2026 - Leonel Antonio Perez Rios - Creación inicial
 * 10/11/2026 - Leonel Antonio Perez Rios - Búsqueda de personas para proyectos
 * 10/11/2026 - Leonel Antonio Perez Rios - Soporte para listado completo jerárquico de proyectos y productos
 * 10/11/2026 - Leonel Antonio Perez Rios - Refactorización de código limpio, mensajes de error y eliminación de constantes innecesarias
 * 13/11/2026 - Remoción de logs (se gestionan por aspecto) y soporte de centro de costo y funcion en data
 * 19/11/2026 - Inclusión de centros de costo de programas de la coordinación y subcoordinaciones para proyectos
 * 19/11/2026 - Refactorización para evitar problema N+1 en listados, borrado masivo y validaciones
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionCentrosCostoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.GrupoCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.PersonaAutorizaConvocatoriaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.PersonaProyectoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ProyectosMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoOpcionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionCentrosCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionOpcionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionSupervisionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DiaSemanaOpcionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstudianteBusquedaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstudianteProyectoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstudianteProyectoListaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FuncionProyectoOpcionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GrupoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.NivelProyectoOpcionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaAutorizaConvocatoriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaProyectoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaProyectoListaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProyectoGrupoOpcionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProyectosFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProyectosListaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadComponenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstudiantesEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.MateriaParticularEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaProyectoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.ProyectosEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.DiaSemanaEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.FuncionProyectoEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.NivelProyectoEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.TipoActividadComponenteEnum;
import co.edu.unipamplona.ciadti.rvd.model.repository.CentroCostoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstudiantesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.GrupoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.MateriaParticularRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaCoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaProyectoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ProgramaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ProyectoGrupoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ProyectosRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionSupervisionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.GrupoCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PersonaProyectoListaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ProgramaCentroCostoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.ProyectosListaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoActividadProyectoProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.ProyectosService;
import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProyectosServiceImpl implements ProyectosService {

    private final ProyectosRepository proyectosRepository;
    private final TipoActividadesRepository tipoActividadesRepository;
    private final CoordinacionRepository coordinacionRepository;
    private final PersonaCoordinacionRepository personaCoordinacionRepository;
    private final CentroCostoRepository centroCostoRepository;
    private final ProyectoGrupoRepository proyectoGrupoRepository;
    private final PersonaProyectoRepository personaProyectoRepository;
    private final EstudiantesRepository estudiantesRepository;
    private final PersonaGeneralRepository personaGeneralRepository;
    private final ProgramaRepository programaRepository;
    private final MateriaParticularRepository materiaParticularRepository;
    private final GrupoRepository grupoRepository;
    private final ProyectosMapper proyectosMapper;
    private final PersonaProyectoMapper personaProyectoMapper;
    private final PersonaAutorizaConvocatoriaMapper personaAutorizaConvocatoriaMapper;
    private final CoordinacionCentrosCostoMapper coordinacionCentrosCostoMapper;
    private final GrupoCargaMapper grupoCargaMapper;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String ESTADO_ACTIVO = "1";
    private static final int MIN_SEARCH_TERM_LENGTH = 2;
    private static final int MIN_HORAS = 1;
    private static final int MAX_HORAS = 40;

    private record ParticipantValidationResult(
            ProyectosEntity proyecto,
            TipoActividadComponenteEnum componenteEnum,
            Long idGrupo,
            boolean allowGrupo
    ) {}

    @Override
    @Transactional(readOnly = true)
    public List<ProyectosListaDTO> listProjects() {
        List<ProyectosListaProjection> projects = proyectosRepository.findParentProjectsList();
        return proyectosMapper.toProyectosListaDTOList(projects);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProyectosListaDTO> listAllProjects() {
        return listAllProjects(null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProyectosListaDTO> listAllProjects(Long idCoordinacion) {
        List<ProyectosListaProjection> rows = proyectosRepository.findAllProjectsList(idCoordinacion);
        return proyectosMapper.toProyectosListaDTOList(rows);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionSupervisionDTO> listSupervisionCoordinations() {
        Long idPersona = SecurityUtils.currentIdPersona().orElse(null);
        if (idPersona == null) {
            return Collections.emptyList();
        }
        List<CoordinacionSupervisionProjection> rows =
                coordinacionRepository.findSupervisionCoordinationsByPersona(idPersona);
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }
        return rows.stream()
                .map(r -> new CoordinacionSupervisionDTO(
                        r.getId(),
                        r.getIdPadre(),
                        r.getNombre(),
                        r.getEsAcademica(),
                        r.getNivel(),
                        r.getEsGestionable() != null && r.getEsGestionable() == 1
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProyectosListaDTO> listProducts(Long idProyecto) {
        if (idProyecto == null || !proyectosRepository.existsById(idProyecto)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe el proyecto con id " + idProyecto
            );
        }
        List<ProyectosListaProjection> products = proyectosRepository.findProductsByParentProjectId(idProyecto);
        return proyectosMapper.toProyectosListaDTOList(products);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoActividadProyectoDTO> listProjectActivityTypes() {
        List<TipoActividadProyectoProjection> rows = tipoActividadesRepository.findProjectActivityOptions();
        if (rows == null || rows.isEmpty()) {
            return Collections.emptyList();
        }

        return rows.stream()
                .map(row -> {
                    TipoActividadComponenteEnum compEnum = TipoActividadComponenteEnum.fromComponente(row.getComponente());
                    boolean reqFuncion = compEnum != null && compEnum.isRequiereFuncion();
                    boolean reqNivel = compEnum != null && compEnum.isRequiereNivel();
                    boolean reqHorario = compEnum != null && compEnum.isRequiereHorario();
                    boolean aplicaPrograma = compEnum != null && compEnum.isAplicaPrograma();

                    Integer minHoras = parseInteger(row.getMinimoHoras());
                    Integer maxHoras = parseInteger(row.getMaximoHoras());

                    return new TipoActividadProyectoDTO(
                            row.getId(),
                            row.getIdPadre(),
                            row.getNombre(),
                            row.getNombrePadre(),
                            row.getNombrePadre() != null && !row.getNombrePadre().isBlank()
                                    ? row.getNombrePadre() + " - " + row.getNombre()
                                    : row.getNombre(),
                            row.getDescripcion(),
                            row.getComponente(),
                            Integer.valueOf(1).equals(row.getEsSeleccionable()),
                            reqFuncion,
                            reqNivel,
                            reqHorario,
                            aplicaPrograma,
                            minHoras,
                            maxHoras
                    );
                })
                .toList();
    }

    @Override
    public List<TipoActividadComponenteDTO> listActivityComponents() {
        return Arrays.stream(TipoActividadComponenteEnum.values())
                .map(c -> new TipoActividadComponenteDTO(
                        c.name(),
                        c.getDescripcion(),
                        c.isRequiereFuncion(),
                        c.isRequiereNivel(),
                        c.isRequiereHorario(),
                        c.isAplicaPrograma()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionOpcionDTO> searchCoordinations(String term) {
        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        return proyectosRepository.searchCoordinations(normalized).stream()
                .map(p -> new CoordinacionOpcionDTO(p.getId(), p.getNombre(), p.getDescripcion()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CoordinacionCentrosCostoDTO listCostCenters(Long idProyecto, Long idCoordinacion) {
        Long targetCoordinacionId = idCoordinacion;
        if (targetCoordinacionId == null && idProyecto != null) {
            targetCoordinacionId = proyectosRepository.findById(idProyecto)
                    .map(ProyectosEntity::getIdCoordinacion)
                    .orElse(null);
        }

        String nombreCoordinacion = null;
        if (targetCoordinacionId != null) {
            nombreCoordinacion = coordinacionRepository.findById(targetCoordinacionId)
                    .map(c -> c.getUnidadArea() != null ? c.getUnidadArea().getNombre() : "Coordinación " + c.getId())
                    .orElse(null);
        }

        List<CatalogoAdministracionProjection> directCostCenters;
        if (targetCoordinacionId != null) {
            directCostCenters = centroCostoRepository.findCentrosCostoByCoordinacionIdIncludingChildren(targetCoordinacionId);
        } else {
            directCostCenters = centroCostoRepository.findAdministrationOptions();
        }

        List<ProgramaCentroCostoProjection> programasFilas = Collections.emptyList();
        if (targetCoordinacionId != null || idProyecto != null) {
            programasFilas = programaRepository.findCentrosCostoByCoordinacionAndProyecto(targetCoordinacionId, idProyecto);
        }

        return coordinacionCentrosCostoMapper.toDto(
                targetCoordinacionId,
                nombreCoordinacion,
                directCostCenters,
                programasFilas
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<CentroCostoDTO> searchCostCenters(String term) {
        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        if (!StringUtils.hasText(normalized) || normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            return Collections.emptyList();
        }

        return centroCostoRepository.findByTexto(normalized).stream()
                .map(item -> new CentroCostoDTO(item.getId(), item.getLabel(), item.getCodigo()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProyectoGrupoOpcionDTO> listProjectGroupOptions() {
        return proyectoGrupoRepository.findAllActiveOrderByNombre().stream()
                .map(pg -> new ProyectoGrupoOpcionDTO(pg.getId(), pg.getNombre(), pg.getDescripcion()))
                .toList();
    }

    @Override
    public List<FuncionProyectoOpcionDTO> listParticipantFunctions() {
        return Arrays.stream(FuncionProyectoEnum.values())
                .map(f -> new FuncionProyectoOpcionDTO(f.name(), f.getDescripcion()))
                .toList();
    }

    @Override
    public List<NivelProyectoOpcionDTO> listParticipantLevels() {
        return Arrays.stream(NivelProyectoEnum.values())
                .map(n -> new NivelProyectoOpcionDTO(n.name(), n.getDescripcion()))
                .toList();
    }

    @Override
    public List<DiaSemanaOpcionDTO> listDaysOfWeek() {
        return Arrays.stream(DiaSemanaEnum.values())
                .map(d -> new DiaSemanaOpcionDTO(d.name(), d.getNombre(), d.getAbreviacion()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupoDTO> listParticularSubjectGroups(Long idProyecto) {
        if (idProyecto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del proyecto es obligatorio");
        }

        ProyectosEntity proyecto = proyectosRepository.findById(idProyecto)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el proyecto con id " + idProyecto
                ));

        if (proyecto.getIdMateriaParticular() == null) {
            return Collections.emptyList();
        }

        MateriaParticularEntity materiaParticular = materiaParticularRepository
                .findById(proyecto.getIdMateriaParticular())
                .orElse(null);

        if (materiaParticular == null || !StringUtils.hasText(materiaParticular.getCodigoMateria())) {
            return Collections.emptyList();
        }

        String codigoMateria = materiaParticular.getCodigoMateria().trim();
        Long idProyectoGrupo = resolveProyectoGrupoId(proyecto);
        List<GrupoCargaProjection> grupos = resolveParticularSubjectGroups(codigoMateria, idProyectoGrupo);

        return grupoCargaMapper.toDtoList(grupos);
    }

    private Long resolveProyectoGrupoId(ProyectosEntity proyecto) {
        if (proyecto.getIdProyectoGrupo() != null) {
            return proyecto.getIdProyectoGrupo();
        }
        if (proyecto.getIdProyectoPadre() == null) {
            return null;
        }
        return proyectosRepository.findById(proyecto.getIdProyectoPadre())
                .map(ProyectosEntity::getIdProyectoGrupo)
                .orElse(null);
    }

    private List<GrupoCargaProjection> resolveParticularSubjectGroups(
            String codigoMateria,
            Long idProyectoGrupo
    ) {
        if (idProyectoGrupo != null) {
            List<GrupoCargaProjection> byProyectoGrupo =
                    grupoRepository.findByMateriaAndProyectoGrupo(codigoMateria, idProyectoGrupo, ESTADO_ACTIVO);
            if (!byProyectoGrupo.isEmpty()) {
                return byProyectoGrupo;
            }
        }

        List<GrupoCargaProjection> byActiveCalls =
                grupoRepository.findByMateriaAndActiveCalls(codigoMateria, ESTADO_ACTIVO);
        if (!byActiveCalls.isEmpty()) {
            return byActiveCalls;
        }

        return grupoRepository.findActiveByMateria(codigoMateria, ESTADO_ACTIVO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonaAutorizaConvocatoriaDTO> searchPersons(String term) {
        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        if (!StringUtils.hasText(normalized) || normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            return Collections.emptyList();
        }

        List<PersonaGeneralEntity> persons = personaGeneralRepository.searchByTerm(normalized);
        return personaAutorizaConvocatoriaMapper.toDtoList(persons);
    }

    @Override
    @Transactional
    public void saveProject(ProyectosFormularioDTO dto) {
        validateProject(dto);
        validateCoordinacionGestionable(dto.idCoordinacion());

        ProyectosEntity entity = new ProyectosEntity();
        mapDtoToEntity(dto, entity);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());

        proyectosRepository.save(entity);
    }

    @Override
    @Transactional
    public void updateProject(Long id, ProyectosFormularioDTO dto) {
        if (id == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del proyecto es obligatorio");
        }

        ProyectosEntity entity = proyectosRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el proyecto con id " + id
                ));

        validateCoordinacionGestionable(entity.getIdCoordinacion());
        validateProject(dto);
        if (dto.idCoordinacion() != null && !dto.idCoordinacion().equals(entity.getIdCoordinacion())) {
            validateCoordinacionGestionable(dto.idCoordinacion());
        }

        mapDtoToEntity(dto, entity);
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        entity.setFechaCambio(new Date());

        proyectosRepository.save(entity);
    }

    @Override
    @Transactional
    public void deleteProject(Long id) {
        if (id == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del proyecto es obligatorio");
        }

        ProyectosEntity entity = proyectosRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el proyecto con id " + id
                ));

        validateCoordinacionGestionable(entity.getIdCoordinacion());

        if (proyectosRepository.existsByIdProyectoPadre(id)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el proyecto porque tiene subproyectos asociados"
            );
        }

        if (personaProyectoRepository.existsByIdProyecto(id)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el proyecto porque tiene participantes vinculados"
            );
        }

        proyectosRepository.delete(entity);
    }

    @Override
    @Transactional
    public void deleteBulkProjects(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<Long> cleanIds = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (cleanIds.isEmpty()) {
            return;
        }

        List<ProyectosEntity> proyectos = proyectosRepository.findAllById(cleanIds);
        for (ProyectosEntity proy : proyectos) {
            validateCoordinacionGestionable(proy.getIdCoordinacion());
        }

        if (proyectosRepository.existsByIdProyectoPadreIn(cleanIds)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se pueden eliminar los proyectos seleccionados porque uno o más tienen subproyectos asociados"
            );
        }

        if (personaProyectoRepository.existsByIdProyectoIn(cleanIds)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se pueden eliminar los proyectos seleccionados porque uno o más tienen participantes vinculados"
            );
        }

        if (estudiantesRepository.existsByIdProyectoIn(cleanIds)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se pueden eliminar los proyectos seleccionados porque uno o más tienen estudiantes asociados"
            );
        }

        proyectosRepository.deleteAllById(cleanIds);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonaProyectoListaDTO> listProjectParticipants(Long idProyecto) {
        if (idProyecto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del proyecto es obligatorio");
        }

        List<PersonaProyectoListaProjection> projections = personaProyectoRepository.findByIdProyecto(idProyecto);
        List<Long> idsGrupo = personaProyectoMapper.idsGrupoFromLista(projections);
        Map<Long, String> gruposPorId = idsGrupo.isEmpty()
                ? Map.of()
                : personaProyectoMapper.buildGroupLabelMap(grupoRepository.findByIdsWithPeriodo(idsGrupo));
        return personaProyectoMapper.toPersonaProyectoListaDTOList(projections, gruposPorId);
    }

    @Override
    @Transactional
    public void saveProjectParticipant(PersonaProyectoFormularioDTO dto) {
        ParticipantValidationResult result = validateParticipant(dto);
        validateCoordinacionGestionable(result.proyecto().getIdCoordinacion());

        PersonaProyectoEntity entity = new PersonaProyectoEntity();
        entity.setIdProyecto(dto.idProyecto());
        entity.setIdPersonaGeneral(dto.idPersonaGeneral());
        entity.setHoras(StringUtils.hasText(dto.horas()) ? dto.horas().trim() : "0");
        entity.setObservacion(dto.observacion() != null ? dto.observacion().trim() : null);
        entity.setIdCentroCosto(dto.idCentroCosto());
        entity.setIdPrograma(dto.idPrograma());

        String jsonData = buildJsonData(
                null,
                dto.data(),
                dto.funcion(),
                dto.nivel(),
                result.idGrupo(),
                result.allowGrupo(),
                result.componenteEnum()
        );
        entity.setData(jsonData);

        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());

        personaProyectoRepository.save(entity);
    }

    @Override
    @Transactional
    public void updateProjectParticipant(Long id, PersonaProyectoFormularioDTO dto) {
        if (id == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador de asignación es obligatorio");
        }

        PersonaProyectoEntity entity = personaProyectoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Asignación no encontrada"));

        ProyectosEntity proyectoExistente = proyectosRepository.findById(entity.getIdProyecto()).orElse(null);
        if (proyectoExistente != null) {
            validateCoordinacionGestionable(proyectoExistente.getIdCoordinacion());
        }

        ParticipantValidationResult result = validateParticipant(dto, entity);
        if (!result.proyecto().getId().equals(entity.getIdProyecto())) {
            validateCoordinacionGestionable(result.proyecto().getIdCoordinacion());
        }

        entity.setIdProyecto(dto.idProyecto());
        entity.setIdPersonaGeneral(dto.idPersonaGeneral());
        entity.setHoras(StringUtils.hasText(dto.horas()) ? dto.horas().trim() : entity.getHoras());
        entity.setObservacion(dto.observacion() != null ? dto.observacion().trim() : null);
        entity.setIdCentroCosto(dto.idCentroCosto());
        entity.setIdPrograma(dto.idPrograma());

        String jsonDataUpdate = buildJsonData(
                entity.getData(),
                dto.data(),
                dto.funcion(),
                dto.nivel(),
                result.idGrupo(),
                result.allowGrupo(),
                result.componenteEnum()
        );
        entity.setData(jsonDataUpdate);

        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.UPDATE));
        entity.setFechaCambio(new Date());

        personaProyectoRepository.save(entity);
    }

    @Override
    @Transactional
    public void deleteProjectParticipant(Long id) {
        if (id == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador de asignación es obligatorio");
        }

        PersonaProyectoEntity entity = personaProyectoRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Asignación no encontrada"));

        ProyectosEntity proyectoExistente = proyectosRepository.findById(entity.getIdProyecto()).orElse(null);
        if (proyectoExistente != null) {
            validateCoordinacionGestionable(proyectoExistente.getIdCoordinacion());
        }

        personaProyectoRepository.delete(entity);
    }

    @Override
    @Transactional
    public void deleteBulkProjectParticipants(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }

        List<Long> cleanIds = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (cleanIds.isEmpty()) {
            return;
        }

        List<PersonaProyectoEntity> asignaciones = personaProyectoRepository.findAllById(cleanIds);
        for (PersonaProyectoEntity asig : asignaciones) {
            ProyectosEntity proy = proyectosRepository.findById(asig.getIdProyecto()).orElse(null);
            if (proy != null) {
                validateCoordinacionGestionable(proy.getIdCoordinacion());
            }
        }

        personaProyectoRepository.deleteAllById(cleanIds);
    }

    private void validateProject(ProyectosFormularioDTO dto) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La información del proyecto es requerida");
        }

        if (!StringUtils.hasText(dto.nombre())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El nombre del proyecto es obligatorio");
        }

        if (dto.idTipoActividad() == null || !tipoActividadesRepository.existsById(dto.idTipoActividad())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de actividad es obligatorio o no existe");
        }

        if (dto.idCoordinacion() == null || !coordinacionRepository.existsById(dto.idCoordinacion())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria o no existe");
        }

        if (dto.idProyectoPadre() != null && !proyectosRepository.existsById(dto.idProyectoPadre())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El proyecto padre no existe");
        }
    }

    private ParticipantValidationResult validateParticipant(PersonaProyectoFormularioDTO dto) {
        return validateParticipant(dto, null);
    }

    private ParticipantValidationResult validateParticipant(PersonaProyectoFormularioDTO dto, PersonaProyectoEntity existingEntity) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La información del participante es requerida");
        }

        if (dto.idProyecto() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El proyecto asociado es requerido");
        }

        ProyectosEntity proyecto = proyectosRepository.findById(dto.idProyecto())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El proyecto asociado no existe"));

        if (dto.idPersonaGeneral() == null || !personaGeneralRepository.existsById(dto.idPersonaGeneral())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La persona no existe en el sistema");
        }

        if (dto.idCentroCosto() != null) {
            if (!centroCostoRepository.existsById(dto.idCentroCosto())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El centro de costo seleccionado no existe");
            }
        }

        TipoActividadesEntity tipoActividad = null;
        if (proyecto.getIdTipoActividad() != null) {
            tipoActividad = tipoActividadesRepository.findById(proyecto.getIdTipoActividad()).orElse(null);
        }

        Integer minHoras = null;
        Integer maxHoras = null;
        String effectiveComponente = null;
        if (tipoActividad != null) {
            TipoActividadesEntity current = tipoActividad;
            java.util.Set<Long> visited = new java.util.HashSet<>();
            while (current != null && !visited.contains(current.getId())) {
                visited.add(current.getId());
                if (minHoras == null) {
                    Integer m = parseInteger(current.getMinimoHoras());
                    if (m != null && m > 0) {
                        minHoras = m;
                    }
                }
                Integer max = parseInteger(current.getMaximoHoras());
                if (max != null && max > 0) {
                    maxHoras = (maxHoras != null) ? Math.min(maxHoras, max) : max;
                }
                if (!StringUtils.hasText(effectiveComponente) && StringUtils.hasText(current.getComponente())) {
                    effectiveComponente = current.getComponente().trim();
                }
                if (current.getIdPadre() == null) {
                    break;
                }
                current = tipoActividadesRepository.findById(current.getIdPadre()).orElse(null);
            }
        }
        int effectiveMin = minHoras != null && minHoras > 0 ? minHoras : MIN_HORAS;
        int effectiveMax = maxHoras != null && maxHoras > 0 ? maxHoras : MAX_HORAS;

        if (StringUtils.hasText(dto.horas())) {
            try {
                int horas = Integer.parseInt(dto.horas().trim());
                if (horas < effectiveMin || horas > effectiveMax) {
                    String scope = (tipoActividad != null && StringUtils.hasText(tipoActividad.getNombre()))
                            ? " para " + tipoActividad.getNombre()
                            : "";
                    throw new ApiException(
                            HttpStatus.BAD_REQUEST,
                            "Las horas de dedicación deben estar entre " + effectiveMin + " y " + effectiveMax + scope
                    );
                }
            } catch (NumberFormatException e) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Las horas deben ser un número válido");
            }
        }

        TipoActividadComponenteEnum compEnum = null;
        if (StringUtils.hasText(effectiveComponente)) {
            compEnum = TipoActividadComponenteEnum.fromComponente(effectiveComponente);
        }

        if (compEnum != null) {
            if (compEnum.isRequiereFuncion() && !StringUtils.hasText(dto.funcion())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La función en el proyecto es obligatoria para este tipo de actividad");
            }
            if (compEnum.isRequiereNivel() && !StringUtils.hasText(dto.nivel())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El nivel académico es obligatorio para este tipo de actividad");
            }
        }

        boolean allowGrupo = proyecto.getIdMateriaParticular() != null;
        Long effectiveIdGrupo = resolveAndValidateParticipantGroup(proyecto, dto, allowGrupo);

        return new ParticipantValidationResult(proyecto, compEnum, effectiveIdGrupo, allowGrupo);
    }

    private Long resolveAndValidateParticipantGroup(
            ProyectosEntity proyecto,
            PersonaProyectoFormularioDTO dto,
            boolean allowGrupo
    ) {
        Long effectiveIdGrupo = dto.idGrupo() != null
                ? dto.idGrupo()
                : PersonaProyectoMapper.extractIdGrupo(dto.data());

        if (effectiveIdGrupo == null) {
            return null;
        }
        if (!allowGrupo) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El proyecto no tiene una materia particular asociada para relacionar un grupo"
            );
        }

        MateriaParticularEntity materiaParticular = materiaParticularRepository
                .findById(proyecto.getIdMateriaParticular())
                .orElse(null);
        if (materiaParticular == null || !StringUtils.hasText(materiaParticular.getCodigoMateria())) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La materia particular asociada al proyecto no tiene código de materia configurado"
            );
        }
        if (grupoRepository.countByIdAndCodigoMateria(effectiveIdGrupo, materiaParticular.getCodigoMateria().trim()) == 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El grupo seleccionado no existe o no pertenece a la materia particular del proyecto"
            );
        }
        return effectiveIdGrupo;
    }

    private void mapDtoToEntity(ProyectosFormularioDTO dto, ProyectosEntity entity) {
        entity.setCodigo(StringUtils.hasText(dto.codigo()) ? dto.codigo().trim() : null);
        entity.setNombre(dto.nombre().trim());
        entity.setDescripcion(StringUtils.hasText(dto.descripcion()) ? dto.descripcion().trim() : null);
        entity.setActaConsejo(StringUtils.hasText(dto.actaConsejo()) ? dto.actaConsejo().trim() : null);
        entity.setNumeroActa(StringUtils.hasText(dto.numeroActa()) ? dto.numeroActa().trim() : null);
        entity.setFechaActa(dto.fechaActa());
        entity.setActivo(StringUtils.hasText(dto.activo()) ? dto.activo().trim() : "1");
        entity.setIdTipoActividad(dto.idTipoActividad());
        entity.setIdCoordinacion(dto.idCoordinacion());
        entity.setIdProyectoPadre(dto.idProyectoPadre());
        entity.setIdMateriaParticular(dto.idMateriaParticular());
        entity.setIdProyectoGrupo(dto.idProyectoGrupo());
    }

    private String buildJsonData(
            String existingData,
            String incomingData,
            String funcion,
            String nivel,
            Long idGrupo,
            boolean allowGrupo,
            TipoActividadComponenteEnum compEnum
    ) {
        Map<String, Object> map = new LinkedHashMap<>();

        if (StringUtils.hasText(existingData)) {
            try {
                Map<String, Object> existingMap = OBJECT_MAPPER.readValue(existingData.trim(), new TypeReference<Map<String, Object>>() {});
                if (existingMap != null) {
                    map.putAll(existingMap);
                }
            } catch (Exception ignored) {
            }
        }

        boolean allowHorario = compEnum == null || compEnum.isRequiereHorario();
        boolean allowFuncion = compEnum == null || compEnum.isRequiereFuncion();
        boolean allowNivel = compEnum == null || compEnum.isRequiereNivel();

        if (allowHorario && StringUtils.hasText(incomingData)) {
            try {
                Map<String, Object> incomingMap = OBJECT_MAPPER.readValue(incomingData.trim(), new TypeReference<Map<String, Object>>() {});
                if (incomingMap != null) {
                    if (!incomingMap.containsKey(PersonaProyectoMapper.FIELD_HORARIO)) {
                        map.remove(PersonaProyectoMapper.FIELD_HORARIO);
                    }
                    map.putAll(incomingMap);
                }
            } catch (Exception ignored) {
            }
        } else {
            map.remove(PersonaProyectoMapper.FIELD_HORARIO);
        }

        if (allowFuncion && StringUtils.hasText(funcion)) {
            map.put(PersonaProyectoMapper.FIELD_FUNCION, funcion.trim());
        } else {
            map.remove(PersonaProyectoMapper.FIELD_FUNCION);
        }

        if (allowNivel && StringUtils.hasText(nivel)) {
            map.put(PersonaProyectoMapper.FIELD_NIVEL, nivel.trim());
        } else {
            map.remove(PersonaProyectoMapper.FIELD_NIVEL);
        }

        if (allowGrupo && idGrupo != null) {
            map.put(PersonaProyectoMapper.FIELD_ID_GRUPO, idGrupo);
        } else {
            map.remove(PersonaProyectoMapper.FIELD_ID_GRUPO);
        }

        if (map.isEmpty()) {
            return null;
        }

        try {
            return OBJECT_MAPPER.writeValueAsString(map);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteProyectoListaDTO> listProjectStudents(Long idProyecto) {
        if (idProyecto == null) {
            return Collections.emptyList();
        }
        return estudiantesRepository.findStudentsByProjectId(idProyecto).stream()
                .map(p -> new EstudianteProyectoListaDTO(
                        p.getId(),
                        p.getIdProyecto(),
                        p.getIdPersonaGeneral(),
                        p.getIdEstudiantePensum(),
                        p.getDocumento(),
                        p.getNombreCompleto(),
                        p.getIdPrograma(),
                        p.getNombrePrograma(),
                        p.getIdCentroCosto(),
                        p.getNombreCentroCosto()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstudianteBusquedaDTO> searchStudents(String term) {
        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        if (!StringUtils.hasText(normalized) || normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            return Collections.emptyList();
        }
        return estudiantesRepository.searchStudents(normalized).stream()
                .map(p -> new EstudianteBusquedaDTO(
                        p.getIdPersonaGeneral(),
                        p.getDocumento(),
                        p.getNombreCompleto(),
                        p.getIdEstudiantePensum(),
                        p.getIdPrograma(),
                        p.getNombrePrograma()
                ))
                .toList();
    }

    @Override
    @Transactional
    public void saveProjectStudent(EstudianteProyectoFormularioDTO dto) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La información del estudiante es requerida");
        }
        if (dto.idProyecto() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El proyecto asociado es requerido");
        }
        ProyectosEntity proyecto = proyectosRepository.findById(dto.idProyecto())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "El proyecto asociado no existe"));
        validateCoordinacionGestionable(proyecto.getIdCoordinacion());

        if (dto.idPersonaGeneral() == null || !personaGeneralRepository.existsById(dto.idPersonaGeneral())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La persona no existe en el sistema");
        }

        long count = estudiantesRepository.countByProyectoIdAndPersonaGeneralId(dto.idProyecto(), dto.idPersonaGeneral());
        if (count > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El estudiante ya se encuentra asociado a este proyecto");
        }

        EstudiantesEntity entity = new EstudiantesEntity();

        entity.setIdProyecto(dto.idProyecto());
        entity.setIdPersonaGeneral(dto.idPersonaGeneral());
        entity.setIdEstudiantePensum(dto.idEstudiantePensum());

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.INSERT)
        );

        entity.setFechaCambio(new Date());

        estudiantesRepository.save(entity);
    }

    @Override
    @Transactional
    public void deleteProjectStudent(Long id) {
        if (id == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del registro es obligatorio");
        }
        EstudiantesEntity est = estudiantesRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el estudiante asociado con id " + id));

        if (est.getIdProyecto() != null) {
            ProyectosEntity proy = proyectosRepository.findById(est.getIdProyecto()).orElse(null);
            if (proy != null) {
                validateCoordinacionGestionable(proy.getIdCoordinacion());
            }
        }

        estudiantesRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteBulkProjectStudents(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        List<Long> cleanIds = ids.stream().filter(Objects::nonNull).distinct().toList();
        if (cleanIds.isEmpty()) {
            return;
        }

        List<EstudiantesEntity> estudiantes = estudiantesRepository.findAllById(cleanIds);
        for (EstudiantesEntity est : estudiantes) {
            if (est.getIdProyecto() != null) {
                ProyectosEntity proy = proyectosRepository.findById(est.getIdProyecto()).orElse(null);
                if (proy != null) {
                    validateCoordinacionGestionable(proy.getIdCoordinacion());
                }
            }
        }

        estudiantesRepository.deleteAllById(cleanIds);
    }

    private void validateCoordinacionGestionable(Long idCoordinacion) {
        if (idCoordinacion == null) {
            return;
        }
        Long idPersona = SecurityUtils.currentIdPersona().orElse(null);
        if (idPersona == null) {
            return;
        }
        boolean hasAnyCoordination = personaCoordinacionRepository.existsActiveByPersona(idPersona);
        if (hasAnyCoordination) {
            boolean esGestionable = personaCoordinacionRepository.existsActiveByCoordinacionAndPersona(idCoordinacion, idPersona);
            if (!esGestionable) {
                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "Solo tiene permisos de supervisión sobre esta coordinación. No puede crear ni modificar proyectos en ella."
                );
            }
        }
    }

    private Integer parseInteger(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
