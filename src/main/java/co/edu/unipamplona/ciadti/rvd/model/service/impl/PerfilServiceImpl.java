package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;

import jakarta.persistence.EntityManager;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.CodigoPerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilEstadoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilPersonaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PerfilPersonaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PermisoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProcesoPerfilDTO;
import co.edu.unipamplona.ciadti.rvd.model.enums.CodigoPerfilEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.ProcesoPerfilEnum;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilPersonaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaNaturalGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PermisoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoSiguienteEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.PermisoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoSiguienteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadosRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilPersonaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.PerfilService;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PerfilServiceImpl implements PerfilService {

    private final PerfilRepository perfilRepository;

    private final PerfilEstadoRepository perfilEstadoRepository;

    private final EstadosRepository estadosRepository;

    private final EstadoSiguienteRepository estadoSiguienteRepository;

    private final PermisoRepository permisoRepository;

    private final PerfilPersonaRepository perfilPersonaRepository;

    private final PersonaGeneralRepository personaGeneralRepository;

    private final EntityManager entityManager;

    private static final String SI = "1";

    private static final String NO = "0";

    private static final int MIN_SEARCH_TERM_LENGTH = 2;

    /*
     * LISTAR PERFILES
     */

    @Override
    @Transactional(readOnly = true)
    public List<PerfilDTO> listProfiles() {

        return perfilRepository.findAll(
                Sort.by(Sort.Direction.ASC, "id")
        ).stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProcesoPerfilDTO> listAvailableProcesses() {
        return Arrays.stream(ProcesoPerfilEnum.values())
                .map(proceso -> new ProcesoPerfilDTO(
                        proceso.getCodigo(),
                        proceso.getDescripcion()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CodigoPerfilDTO> listAvailableCodes() {
        return Arrays.stream(CodigoPerfilEnum.values())
                .map(item -> new CodigoPerfilDTO(
                        item.getCodigo(),
                        item.getDescripcion()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PerfilDTO> listProfilesPaginated(Pageable pageable, String term) {

        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        Page<PerfilEntity> result;

        if (!StringUtils.hasText(normalized)) {
            result = perfilRepository
                .findAllPaginated(pageable);
        } else if (normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            result = Page.empty(pageable);
        } else {
            result = perfilRepository
                .findAllPaginatedWithText(normalized, pageable);
        }

        List<PerfilDTO> content = result.getContent()
            .stream()
            .map(this::mapToDTO)
            .toList();
        
        return new PageResponseDTO<>(
            content,
            result.getNumber(),
            result.getSize(),
            result.getTotalElements(),
            result.getTotalPages(),
            result.isFirst(),
            result.isLast()
        );
    }

    /*
     * CONSULTAR PERFIL POR ID
     */

    @Override
    @Transactional(readOnly = true)
    public PerfilDTO getProfileById(Long id) {

        return mapToDTO(findProfile(id));
    }

    /*
    * LISTAR ESTADOS ASOCIADOS AL PERFIL
    */

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listProfileStates(Long idPerfil) {

        findProfile(idPerfil);

        List<Long> estadosIds = perfilEstadoRepository
                .findAllByIdPerfil(idPerfil)
                .stream()
                .filter(relacion -> SI.equals(relacion.getEstado()))
                .map(PerfilEstadoEntity::getIdEstado)
                .distinct()
                .toList();

        List<EstadosEntity> estados =
                estadosRepository.findAllById(estadosIds);

        if (estados.size() != estadosIds.size()) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El perfil contiene relaciones con estados "
                            + "que no existen."
            );
        }

        return estados.stream()
                .sorted(
                        java.util.Comparator.comparing(
                                EstadosEntity::getId
                        )
                )
                .map(this::mapEstadoToDTO)
                .toList();
    }

    /*
    * GUARDAR ESTADOS ASOCIADOS AL PERFIL
    */

    @Override
    @Transactional
    public void saveProfileStates(
            Long idPerfil,
            PerfilEstadoFormularioDTO dto
    ) {

        if (dto == null || dto.estadosIds() == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar la lista de estados."
            );
        }

        if (dto.estadosIds().stream()
                .anyMatch(id -> id == null || id <= 0)) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Existen identificadores de estados no válidos."
            );
        }

        // Validar identificadores de transiciones.

        if (dto.estadosSiguientesIds() != null
                && dto.estadosSiguientesIds().stream()
                        .anyMatch(id -> id == null || id <= 0)) {

        throw new ApiException(

                HttpStatus.BAD_REQUEST,

                "Existen identificadores de permisos no válidos."

        );
        }

        findProfileForUpdate(idPerfil);

        Set<Long> estadosSeleccionados =
                new LinkedHashSet<>(dto.estadosIds());

        for (Long idEstado : estadosSeleccionados.stream()
                .sorted()
                .toList()) {

            estadosRepository.findByIdForUpdate(idEstado)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "El estado con identificador "
                                    + idEstado
                                    + " no existe."
                    ));
        }

        // Sincronizar los permisos del perfil.

        syncProfilePermissions(

                idPerfil,

                estadosSeleccionados,

                dto.estadosSiguientesIds()

        );

        List<PerfilEstadoEntity> relacionesActuales =
                perfilEstadoRepository
                        .findAllByIdPerfil(idPerfil)
                        .stream()
                        .sorted(
                                java.util.Comparator.comparing(
                                        PerfilEstadoEntity::getId
                                )
                        )
                        .toList();

        Set<Long> estadosConservados = new HashSet<>();

        List<PerfilEstadoEntity> relacionesEliminar =
                new ArrayList<>();

        List<PerfilEstadoEntity> relacionesActualizar =
                new ArrayList<>();

        for (PerfilEstadoEntity relacion : relacionesActuales) {

            Long idEstado = relacion.getIdEstado();

            if (!estadosSeleccionados.contains(idEstado)) {

                relacionesEliminar.add(relacion);

                continue;
            }

            if (!estadosConservados.add(idEstado)) {

                relacionesEliminar.add(relacion);

                continue;
            }

            if (!SI.equals(relacion.getEstado())) {

                relacion.setEstado(SI);

                relacion.setRegistradoPor(
                        RegistradoPorUtils.value(Accion.UPDATE)
                );

                relacion.setFechaCambio(new Date());

                relacionesActualizar.add(relacion);
            }
        }

        for (PerfilEstadoEntity relacion : relacionesEliminar) {

            executeDeleteProfileStateProcedure(
                    relacion.getId()
            );

            entityManager.detach(relacion);
        }

        if (!relacionesActualizar.isEmpty()) {

            perfilEstadoRepository.saveAll(
                    relacionesActualizar
            );
        }

        List<PerfilEstadoEntity> relacionesCrear =
                new ArrayList<>();

        for (Long idEstado : estadosSeleccionados) {

            if (estadosConservados.contains(idEstado)) {

                continue;
            }

            PerfilEstadoEntity relacion =
                    new PerfilEstadoEntity();

            relacion.setIdPerfil(idPerfil);

            relacion.setIdEstado(idEstado);

            relacion.setEstado(SI);

            relacion.setRegistradoPor(
                    RegistradoPorUtils.value(Accion.INSERT)
            );

            relacion.setFechaCambio(new Date());

            relacionesCrear.add(relacion);
        }

        if (!relacionesCrear.isEmpty()) {

            perfilEstadoRepository.saveAll(
                    relacionesCrear
            );
        }

        perfilEstadoRepository.flush();
    }

    /*
     * CREAR PERFIL
     */

    @Override
    @Transactional
    public void saveProfile(PerfilFormularioDTO dto) {

        validateForm(dto);
        String codigoNormalizado = validateAndNormalizeCode(dto.codigo(), null);
        String procesosNormalizados = validateAndNormalizeProcesses(dto, null);

        PerfilEntity entity = new PerfilEntity();

        applyForm(entity, dto, codigoNormalizado, procesosNormalizados);

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.INSERT)
        );

        entity.setFechaCambio(new Date());

        perfilRepository.saveAndFlush(entity);
    }

    /*
     * ACTUALIZAR PERFIL
     */

    @Override
    @Transactional
    public void updateProfile(
            Long id,
            PerfilFormularioDTO dto
    ) {

        validateForm(dto);

        PerfilEntity entity = findProfileForUpdate(id);

        String codigoNormalizado = validateAndNormalizeCode(dto.codigo(), id);
        String procesosNormalizados = validateAndNormalizeProcesses(dto, id);

        applyForm(entity, dto, codigoNormalizado, procesosNormalizados);

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.UPDATE)
        );

        entity.setFechaCambio(new Date());

        perfilRepository.saveAndFlush(entity);
    }

    /*
     * ELIMINAR PERFIL
     */

    @Override
    @Transactional
    public void deleteProfile(Long id) {

        PerfilEntity entity = findProfileForUpdate(id);

        validateNotProcessForDeletion(entity);
        validateDeletion(entity.getId());

        executeDeleteProcedure(entity.getId());

        entityManager.clear();
    }

    /*
     * ELIMINAR MULTIPLES PERFILES
     */

    @Override
    @Transactional
    public void deleteProfiles(List<Long> ids) {

        if (ids == null
                || ids.isEmpty()
                || ids.stream().anyMatch(
                        id -> id == null || id <= 0
                )) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar perfiles válidos."
            );
        }

        /*
         * Eliminar identificadores duplicados.
         * Ordenar los identificadores para adquirir
         * los bloqueos siempre en el mismo orden.
         */

        List<Long> uniqueIds = ids.stream()
                .distinct()
                .sorted()
                .toList();

        /*
         * Validar y bloquear todos los perfiles
         * antes de ejecutar cualquier eliminación.
         */

        for (Long id : uniqueIds) {

            PerfilEntity entity = findProfileForUpdate(id);

            validateNotProcessForDeletion(entity);
            validateDeletion(id);
        }

        /*
         * Ejecutar las eliminaciones mediante
         * el procedimiento almacenado.
         */

        for (Long id : uniqueIds) {

            executeDeleteProcedure(id);
        }

        entityManager.clear();
    }

    /*
     * BUSCAR PERFIL
     */

    private PerfilEntity findProfile(Long id) {

        validateId(id);

        return perfilRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Perfil no encontrado."
                ));
    }

    /*
     * BUSCAR Y BLOQUEAR PERFIL
     */

    private PerfilEntity findProfileForUpdate(Long id) {

        validateId(id);

        return perfilRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Perfil no encontrado."
                ));
    }

    /*
     * VALIDAR IDENTIFICADOR
     */

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del perfil no es válido."
            );
        }
    }

    /*
     * APLICAR DATOS DEL FORMULARIO
     */

    private void applyForm(
            PerfilEntity entity,
            PerfilFormularioDTO dto,
            String codigoNormalizado,
            String procesosNormalizados
    ) {

        entity.setNombre(
                dto.nombre().trim()
        );

        entity.setDescripcion(
                dto.descripcion().trim()
        );

        entity.setProceso(procesosNormalizados);

        entity.setEsProceso(
                dto.esProceso().trim()
        );

        entity.setCodigo(codigoNormalizado);
    }

    /*
     * VALIDAR FORMULARIO
     */

    private void validateForm(
            PerfilFormularioDTO dto
    ) {

        if (dto == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La información del perfil es obligatoria."
            );
        }

        validateRequiredText(
                dto.nombre(),
                "El nombre del perfil",
                150
        );

        validateRequiredText(
                dto.descripcion(),
                "La descripción del perfil",
                150
        );

        validateOptionalLength(
                dto.proceso(),
                "El proceso",
                500
        );

        validateOptionalLength(
                dto.codigo(),
                "El código del perfil",
                30
        );

        if (!StringUtils.hasText(dto.esProceso())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe indicar si el perfil es un proceso."
            );
        }

        String esProceso = dto.esProceso().trim();

        if (!SI.equals(esProceso)
                && !NO.equals(esProceso)) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El indicador de proceso debe ser 1 o 0."
            );
        }
    }

    private String validateAndNormalizeProcesses(PerfilFormularioDTO dto, Long excludeId) {
        if (!SI.equals(dto.esProceso().trim())) {
            return null;
        }

        List<String> codigos = ProcesoPerfilEnum.parseCodigos(dto.proceso());
        if (codigos.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar al menos un proceso válido."
            );
        }

        List<String> canonicos = new ArrayList<>();
        for (String codigo : codigos) {
            ProcesoPerfilEnum proceso = ProcesoPerfilEnum.findByCodigo(codigo)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.BAD_REQUEST,
                            "El proceso " + codigo + " no existe en el catálogo del sistema."
                    ));

            BigDecimal existingCount = perfilRepository.countByProcesoAndEsProcesoExcludingId(
                    proceso.getCodigo(),
                    SI,
                    excludeId);
            if (existingCount != null && existingCount.compareTo(BigDecimal.ZERO) > 0) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "El proceso " + proceso.getCodigo() + " ya está asignado a otro perfil de proceso."
                );
            }

            canonicos.add(proceso.getCodigo());
        }

        String joined = String.join(ProcesoPerfilEnum.SEPARADOR_PROCESOS, canonicos);
        if (joined.length() > 500) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La lista de procesos no puede superar 500 caracteres."
            );
        }

        return joined;
    }

    private boolean isProcessProfile(PerfilEntity entity) {
        return entity != null && SI.equals(entity.getEsProceso());
    }

    private void validateNotProcessForDeletion(PerfilEntity entity) {
        if (isProcessProfile(entity)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar un perfil de proceso."
            );
        }
    }

    private String validateAndNormalizeCode(String codigo, Long excludeId) {
        if (!StringUtils.hasText(codigo)) {
            return null;
        }

        CodigoPerfilEnum codigoCatalogo = CodigoPerfilEnum.findByCodigo(codigo)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "El código de perfil indicado no pertenece al catálogo del sistema."
                ));

        String canonico = codigoCatalogo.getCodigo();
        if (perfilRepository.existsByCodigoIgnoreCaseAndIdNot(canonico, excludeId)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Ya existe un perfil registrado con el código " + canonico + "."
            );
        }

        return canonico;
    }

    /*
     * VALIDAR TEXTO OBLIGATORIO
     */

    private void validateRequiredText(
            String value,
            String field,
            int maxLength
    ) {

        if (!StringUtils.hasText(value)) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    field + " es obligatorio."
            );
        }

        if (value.trim().length() > maxLength) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    field + " no puede superar "
                            + maxLength + " caracteres."
            );
        }
    }

    /*
     * VALIDAR LONGITUD DE CAMPO OPCIONAL
     */

    private void validateOptionalLength(
            String value,
            String field,
            int maxLength
    ) {

        if (StringUtils.hasText(value)
                && value.trim().length() > maxLength) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    field + " no puede superar "
                            + maxLength + " caracteres."
            );
        }
    }

    /*
     * NORMALIZAR CAMPOS OPCIONALES
     */

    private String normalizeOptional(String value) {

        return StringUtils.hasText(value)
                ? value.trim()
                : null;
    }

    /*
     * VALIDAR DEPENDENCIAS DEL PERFIL
     */

    private void validateDeletion(Long id) {

        boolean hasStates = hasReferences(
                """
                SELECT COUNT(p)
                FROM PerfilEstadoEntity p
                WHERE p.idPerfil = :id
                """,
                id
        );

        if (hasStates) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el perfil porque "
                            + "tiene estados asociados."
            );
        }

        boolean hasPersons = hasReferences(
                """
                SELECT COUNT(p)
                FROM PerfilPersonaEntity p
                WHERE p.idPerfil = :id
                """,
                id
        );

        if (hasPersons) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el perfil porque "
                            + "tiene personas asociadas."
            );
        }

        boolean hasPermissions = hasReferences(
                """
                SELECT COUNT(p)
                FROM PermisoEntity p
                WHERE p.idPerfil = :id
                """,
                id
        );

        if (hasPermissions) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el perfil porque "
                            + "tiene permisos asociados."
            );
        }
    }

    /*
     * CONSULTAR EXISTENCIA DE RELACIONES
     */

    private boolean hasReferences(
            String query,
            Long id
    ) {

        return entityManager
                .createQuery(query, Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    /*
     * EJECUTAR PROCEDIMIENTO DE ELIMINACION
     */

    private void executeDeleteProcedure(Long id) {

        BigDecimal result =
                perfilRepository.deleteByProcedure(
                        id,
                        RegistradoPorUtils.value(Accion.DELETE)
                );

        if (result == null
                || BigDecimal.ONE.compareTo(result) != 0) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No fue posible eliminar el perfil."
                );
        }
     }

    /*
     * CONVERTIR ENTIDAD A DTO
     */

    private PerfilDTO mapToDTO(
            PerfilEntity entity
    ) {

        return new PerfilDTO(

                entity.getId(),

                entity.getNombre(),

                entity.getDescripcion(),

                entity.getProceso(),

                entity.getEsProceso(),

                entity.getCodigo()
        );
    }


    /*
    * ELIMINAR RELACION PERFIL-ESTADO
    * MEDIANTE PROCEDIMIENTO ALMACENADO
    */

    private void executeDeleteProfileStateProcedure(
                Long idRelacion
        ) {

        BigDecimal result =
                perfilEstadoRepository.deleteByProcedure(
                        idRelacion,
                        RegistradoPorUtils.value(Accion.DELETE)
                );

        if (result == null
                || BigDecimal.ONE.compareTo(result) != 0) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No fue posible eliminar la relación "
                                + "entre el perfil y el estado."
                );
        }
     }

    /*
    * CONVERTIR ESTADO A DTO
    */

    private EstadoDTO mapEstadoToDTO(
            EstadosEntity entity
    ) {

        return new EstadoDTO(

                entity.getId(),

                entity.getNombre(),

                entity.getDescripcion(),

                entity.getTipo(),

                entity.getOrden()
        );
    }

    /*
    * BUSCAR PERSONAS PARA ASOCIAR A PERFILES
    */

    @Override
    @Transactional(readOnly = true)
    public List<PerfilPersonaDTO> searchPersons(String term) {

        if (term == null) {

            return List.of();
        }

        String search = term.trim();

        if (search.length() < 2) {

            return List.of();
        }

        if (search.length() > 150) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "El criterio de búsqueda no puede superar "
                            + "los 150 caracteres."

            );
        }

        if (search.contains("%") || search.contains("_")) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "El criterio de búsqueda contiene "
                            + "caracteres no permitidos."

            );
        }

        return personaGeneralRepository
                .searchPersonsForProfiles(

                        search,

                        PageRequest.of(0, 20)

                )
                .stream()
                .map(this::mapPersonaToDTO)
                .toList();
    }

    /*
    * LISTAR PERSONAS ASOCIADAS AL PERFIL
    */

    @Override
    @Transactional(readOnly = true)
    public List<PerfilPersonaDTO> listProfilePersons(
            Long idPerfil
    ) {

        // Verificar existencia del perfil.

        findProfile(idPerfil);

        // Obtener las relaciones activas.

        List<Long> personasIds = perfilPersonaRepository

                .findAllByIdPerfil(idPerfil)

                .stream()

                .filter(
                        relacion -> SI.equals(
                                relacion.getEstado()
                        )
                )

                .map(
                        PerfilPersonaEntity::getIdPersonaGeneral
                )

                .distinct()

                .toList();

        // Evitar consultas con una lista vacía.

        if (personasIds.isEmpty()) {

            return List.of();
        }

        List<PersonaGeneralEntity> personas =
                findPersonsByIdsInBatches(personasIds);

        // Verificar posibles relaciones huérfanas.

        if (personas.size() != personasIds.size()) {

            throw new ApiException(

                    HttpStatus.CONFLICT,

                    "El perfil contiene relaciones con personas "
                            + "que no existen en el catálogo institucional."

            );
        }

        return personas.stream()

                .map(this::mapPersonaToDTO)

                .sorted(
                        java.util.Comparator.comparing(
                                PerfilPersonaDTO::nombreCompleto
                        )
                )

                .toList();
    }

    /*
    * CONSULTAR PERSONAS POR BLOQUES
    */

    private List<PersonaGeneralEntity> findPersonsByIdsInBatches(

            List<Long> ids

    ) {

        if (ids.isEmpty()) {

            return List.of();
        }

        List<PersonaGeneralEntity> result =
                new ArrayList<>();

        final int batchSize = 900;

        for (int i = 0; i < ids.size(); i += batchSize) {

            List<Long> batch = ids.subList(

                    i,

                    Math.min(i + batchSize, ids.size())

            );

            result.addAll(

                    personaGeneralRepository
                            .findPersonsForProfilesByIds(batch)

            );
        }

        return result;
    }


    /*
    * GUARDAR PERSONAS ASOCIADAS AL PERFIL
    */

    @Override
    @Transactional
    public void saveProfilePersons(

            Long idPerfil,

            PerfilPersonaFormularioDTO dto

    ) {

        // Validar la información recibida.

        if (dto == null || dto.personasIds() == null) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "Debe proporcionar la lista de personas."

            );
        }

        if (dto.personasIds().stream()
                .anyMatch(id -> id == null || id <= 0)) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "Existen identificadores de personas no válidos."

            );
        }

        // Verificar y bloquear el perfil.

        PerfilEntity perfil = findProfileForUpdate(idPerfil);

        if (isProcessProfile(perfil)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Un perfil de proceso no admite asignación de personas."
            );
        }

        // Eliminar duplicados de la selección.

        Set<Long> personasSeleccionadas =
                new LinkedHashSet<>(dto.personasIds());

        // Verificar existencia de las personas seleccionadas.

        List<PersonaGeneralEntity> personasExistentes =
                findPersonsByIdsInBatches(

                        new ArrayList<>(personasSeleccionadas)

                );

        if (personasExistentes.size()
                != personasSeleccionadas.size()) {

            throw new ApiException(

                    HttpStatus.NOT_FOUND,

                    "Una o más personas seleccionadas "
                            + "no existen en el catálogo institucional."

            );
        }

        // Consultar las relaciones actuales.

        List<PerfilPersonaEntity> relacionesActuales =
                perfilPersonaRepository

                        .findAllByIdPerfil(idPerfil)

                        .stream()

                        .sorted(

                                java.util.Comparator.comparing(
                                        PerfilPersonaEntity::getId
                                )

                        )

                        .toList();

        Set<Long> personasConservadas =
                new HashSet<>();

        List<PerfilPersonaEntity> relacionesEliminar =
                new ArrayList<>();

        List<PerfilPersonaEntity> relacionesActualizar =
                new ArrayList<>();

        // Determinar las relaciones que deben conservarse,
        // actualizarse o eliminarse.

        for (PerfilPersonaEntity relacion : relacionesActuales) {

            Long idPersona =
                    relacion.getIdPersonaGeneral();

            // La persona fue retirada de la selección.

            if (!personasSeleccionadas.contains(idPersona)) {

                relacionesEliminar.add(relacion);

                continue;
            }

            // Evitar relaciones duplicadas.

            if (!personasConservadas.add(idPersona)) {

                relacionesEliminar.add(relacion);

                continue;
            }

            // Reactivar una relación existente.

            if (!SI.equals(relacion.getEstado())) {

                relacion.setEstado(SI);

                relacion.setRegistradoPor(

                        RegistradoPorUtils.value(
                                Accion.UPDATE
                        )

                );

                relacion.setFechaCambio(new Date());

                relacionesActualizar.add(relacion);
            }
        }

        // Eliminar las relaciones retiradas.

        for (PerfilPersonaEntity relacion : relacionesEliminar) {

            executeDeleteProfilePersonProcedure(

                    relacion.getId()

            );

            entityManager.detach(relacion);
        }

        // Guardar las relaciones reactivadas.

        if (!relacionesActualizar.isEmpty()) {

            perfilPersonaRepository.saveAll(

                    relacionesActualizar

            );
        }

        // Crear nuevas relaciones.

        List<PerfilPersonaEntity> relacionesCrear =
                new ArrayList<>();

        for (Long idPersona : personasSeleccionadas) {

            if (personasConservadas.contains(idPersona)) {

                continue;
            }

            PerfilPersonaEntity relacion =
                    new PerfilPersonaEntity();

            relacion.setIdPerfil(idPerfil);

            relacion.setIdPersonaGeneral(idPersona);

            relacion.setEstado(SI);

            relacion.setRegistradoPor(

                    RegistradoPorUtils.value(
                            Accion.INSERT
                    )

            );

            relacion.setFechaCambio(new Date());

            relacionesCrear.add(relacion);
        }

        if (!relacionesCrear.isEmpty()) {

            perfilPersonaRepository.saveAll(

                    relacionesCrear

            );
        }

        perfilPersonaRepository.flush();
    }

    /*
    * ELIMINAR RELACION PERFIL-PERSONA
    * MEDIANTE PROCEDIMIENTO ALMACENADO
    */

    private void executeDeleteProfilePersonProcedure(
                Long idRelacion
        ) {

        BigDecimal result =
                perfilPersonaRepository.deleteByProcedure(
                        idRelacion,
                        RegistradoPorUtils.value(Accion.DELETE)
                );

        if (result == null
                || BigDecimal.ONE.compareTo(result) != 0) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No fue posible eliminar la relación "
                                + "entre el perfil y la persona."
                );
        }
     }

    /*
    * CONVERTIR PERSONA A DTO
    */

    private PerfilPersonaDTO mapPersonaToDTO(

            PersonaGeneralEntity entity

    ) {

        PersonaNaturalGeneralEntity persona =
                entity.getPersonaNaturalGeneral();

        String nombreCompleto = "";

        if (persona != null) {

            nombreCompleto = Stream.of(

                    persona.getPrimerNombre(),

                    persona.getSegundoNombre(),

                    persona.getPrimerApellido(),

                    persona.getSegundoApellido()

            )

            .filter(Objects::nonNull)

            .map(String::trim)

            .filter(value -> !value.isEmpty())

            .collect(Collectors.joining(" "));
        }

        return new PerfilPersonaDTO(

                entity.getId(),

                entity.getDocumentoIdentidad(),

                nombreCompleto

        );
    }

    /*
     * LISTAR TRANSICIONES DISPONIBLES
     */

    @Override
    @Transactional(readOnly = true)
        public List<PermisoDTO> listAvailableTransitions() {

        return buildTransitionCatalog();
    }

    /*
     * CONSTRUIR CATALOGO DE TRANSICIONES
    */

    private List<PermisoDTO> buildTransitionCatalog() {

        Map<Long, EstadosEntity> estadosPorId =
                new HashMap<>();

        for (EstadosEntity estado : estadosRepository.findAll()) {

                estadosPorId.put(
                        estado.getId(),
                        estado
                );
        }

        List<EstadoSiguienteEntity> relaciones =
                estadoSiguienteRepository
                        .findAllByOrderByIdAsc();

        List<PermisoDTO> transiciones =
                new ArrayList<>();

        for (EstadoSiguienteEntity relacion : relaciones) {

                Long idOrigen =
                        relacion.getIdEstadoOrigen();

                Long idDestino =
                        relacion.getIdEstadoDestino();

                EstadosEntity origen =
                        estadosPorId.get(idOrigen);

                EstadosEntity destino =
                        estadosPorId.get(idDestino);

                if (origen == null || destino == null) {

                continue;
                }

                transiciones.add(

                        new PermisoDTO(

                                relacion.getId(),

                                idOrigen,

                                idDestino,

                                destino.getNombre()

                        )
                );
        }

        return transiciones;
    }

    /*
     * LISTAR PERMISOS ASOCIADOS AL PERFIL
     */

     @Override
     @Transactional(readOnly = true)
     public List<PermisoDTO> listProfilePermissions(
                Long idPerfil
        ) {

        // Verificar que el perfil exista.

        findProfile(idPerfil);

        // Consultar las transiciones autorizadas.

        Set<Long> permisosIds = permisoRepository

                .findAllByIdPerfil(idPerfil)

                .stream()

                .map(PermisoEntity::getIdEstadoSiguiente)

                .collect(Collectors.toSet());

        if (permisosIds.isEmpty()) {

                return List.of();
        }

        // Obtener la información de las transiciones.

        List<PermisoDTO> permisos =
                buildTransitionCatalog()

                        .stream()

                        .filter(
                                transicion -> permisosIds.contains(
                                        transicion.idEstadoSiguiente()
                                )
                        )

                        .toList();

        // Verificar posibles permisos huerfanos.

        if (permisos.size() != permisosIds.size()) {

                throw new ApiException(

                        HttpStatus.CONFLICT,

                        "El perfil contiene permisos asociados "
                                + "a transiciones que no existen."

                );
        }

        return permisos;
     }

     /*
      * SINCRONIZAR PERMISOS DEL PERFIL
      */

        private void syncProfilePermissions(

                Long idPerfil,

                Set<Long> estadosSeleccionados,

                List<Long> estadosSiguientesIds

        ) {

        // Consultar permisos existentes.

        List<PermisoEntity> permisosActuales =
                permisoRepository

                        .findAllByIdPerfil(idPerfil)

                        .stream()

                        .sorted(
                                java.util.Comparator.comparing(
                                        PermisoEntity::getId
                                )
                        )

                        .toList();

        // Consultar transiciones existentes.

        Map<Long, EstadoSiguienteEntity> transicionesPorId =
                estadoSiguienteRepository

                        .findAllByOrderByIdAsc()

                        .stream()

                        .collect(
                                Collectors.toMap(
                                        EstadoSiguienteEntity::getId,
                                        relacion -> relacion
                                )
                        );

        Set<Long> permisosSeleccionados =
                new LinkedHashSet<>();

        /*
        * Mantener compatibilidad con el frontend anterior.
        *
        * Si no envia permisos, conservar los existentes
        * cuyo estado de origen siga asociado al perfil.
        */

        if (estadosSiguientesIds == null) {

                for (PermisoEntity permiso : permisosActuales) {

                EstadoSiguienteEntity transicion =
                        transicionesPorId.get(
                                permiso.getIdEstadoSiguiente()
                        );

                if (transicion != null
                        && estadosSeleccionados.contains(
                                transicion.getIdEstadoOrigen()
                        )) {

                        permisosSeleccionados.add(
                                permiso.getIdEstadoSiguiente()
                        );
                }
                }

        } else {

                permisosSeleccionados.addAll(
                        estadosSiguientesIds
                );
        }

        /*
        * Validar que las transiciones seleccionadas existan
        * y pertenezcan a un estado asociado al perfil.
        */

        for (Long idEstadoSiguiente : permisosSeleccionados) {

                EstadoSiguienteEntity transicion =
                        transicionesPorId.get(
                                idEstadoSiguiente
                        );

                if (transicion == null) {

                throw new ApiException(

                        HttpStatus.NOT_FOUND,

                        "Una de las transiciones seleccionadas "
                                + "no existe."

                );
                }

                if (!estadosSeleccionados.contains(
                        transicion.getIdEstadoOrigen()
                )) {

                throw new ApiException(

                        HttpStatus.BAD_REQUEST,

                        "No se puede asignar un permiso cuyo "
                                + "estado de origen no está "
                                + "asociado al perfil."

                );
                }

                if (!estadosRepository.existsById(
                        transicion.getIdEstadoDestino()
                )) {

                throw new ApiException(

                        HttpStatus.CONFLICT,

                        "El estado destino de una transición "
                                + "seleccionada no existe."

                );
                }
        }

        // Controlar los permisos que se conservaran.

        Set<Long> permisosConservados =
                new HashSet<>();

        List<PermisoEntity> permisosEliminar =
                new ArrayList<>();

        /*
        * Determinar permisos eliminados y duplicados.
        */

        for (PermisoEntity permiso : permisosActuales) {

                Long idEstadoSiguiente =
                        permiso.getIdEstadoSiguiente();

                if (!permisosSeleccionados.contains(
                        idEstadoSiguiente
                )) {

                permisosEliminar.add(permiso);

                continue;
                }

                if (!permisosConservados.add(
                        idEstadoSiguiente
                )) {

                permisosEliminar.add(permiso);
                }
        }

        /*
        * Eliminar permisos mediante procedimiento almacenado.
        */

        for (PermisoEntity permiso : permisosEliminar) {

                executeDeletePermissionProcedure(
                        permiso.getId()
                );

                entityManager.detach(permiso);
        }

        /*
        * Crear solamente los permisos nuevos.
        */

        List<PermisoEntity> permisosCrear =
                new ArrayList<>();

        for (Long idEstadoSiguiente : permisosSeleccionados) {

                if (permisosConservados.contains(
                        idEstadoSiguiente
                )) {

                continue;
                }

                PermisoEntity permiso =
                        new PermisoEntity();

                permiso.setIdPerfil(
                        idPerfil
                );

                permiso.setIdEstadoSiguiente(
                        idEstadoSiguiente
                );

                permiso.setRegistradoPor(

                        RegistradoPorUtils.value(
                                Accion.INSERT
                        )

                );

                permiso.setFechaCambio(
                        new Date()
                );

                permisosCrear.add(permiso);
        }

        if (!permisosCrear.isEmpty()) {

                permisoRepository.saveAll(
                        permisosCrear
                );
        }

        permisoRepository.flush();
    }

    /*
     * ELIMINAR PERMISO MEDIANTE PROCEDIMIENTO ALMACENADO
     */

    private void executeDeletePermissionProcedure(
                Long idPermiso
        ) {

        BigDecimal result =
                permisoRepository.deleteByProcedure(
                        idPermiso,
                        RegistradoPorUtils.value(Accion.DELETE)
                );

        if (result == null
                || BigDecimal.ONE.compareTo(result) != 0) {

                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No fue posible eliminar el permiso seleccionado."
                );
        }
    }





}