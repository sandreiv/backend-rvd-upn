package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoSiguienteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoSiguienteDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoSiguienteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadosRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoSiguienteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PermisoRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.EstadosService;
import co.edu.unipamplona.ciadti.rvd.util.EstadoOrdenUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EstadosServiceImpl implements EstadosService {

    private final EstadosRepository estadosRepository;
    private final EstadoSiguienteRepository estadoSiguienteRepository;
    private final PermisoRepository permisoRepository;
    private final EntityManager entityManager;

    private static final String ORDEN_ESTADO_INICIAL = "1";
    private static final String SORT_COL_ORDEN_NUMERICO = "ESTA_ORDEN_NUM";
    private static final int MIN_SEARCH_TERM_LENGTH = 2;

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listStates() {

        List<EstadosEntity> estados = estadosRepository.findAll().stream()
                .sorted(Comparator
                        .comparingInt(EstadosServiceImpl::ordenNumericoParaOrdenar)
                        .thenComparing(EstadosEntity::getId, Comparator.nullsLast(Comparator.naturalOrder())))
                .toList();

        if (estados.isEmpty()) {

            return List.of();
        }

        Map<Long, EstadosEntity> estadosPorId =
                estados.stream()
                        .collect(
                                Collectors.toMap(
                                        EstadosEntity::getId,
                                        Function.identity()
                                )
                        );

        List<EstadoSiguienteEntity> relaciones =
                estadoSiguienteRepository.findAllByOrderByIdAsc();

        Map<Long, List<EstadoSiguienteDTO>> estadosSiguientesPorOrigen =
                new HashMap<>();

        Map<Long, Set<Long>> destinosPorOrigen =
                new HashMap<>();

        for (EstadoSiguienteEntity relacion : relaciones) {

            Long idOrigen = relacion.getIdEstadoOrigen();

            Long idDestino = relacion.getIdEstadoDestino();

            if (!estadosPorId.containsKey(idOrigen)) {

                continue;
            }

            EstadosEntity destino =
                    estadosPorId.get(idDestino);

            if (destino == null) {

                continue;
            }

            Set<Long> destinosRegistrados =
                    destinosPorOrigen.computeIfAbsent(
                            idOrigen,
                            key -> new HashSet<>()
                    );

            if (!destinosRegistrados.add(idDestino)) {

                continue;
            }

            EstadoSiguienteDTO estadoSiguiente =
                    new EstadoSiguienteDTO(
                            destino.getId(),
                            destino.getNombre()
                    );

            estadosSiguientesPorOrigen
                    .computeIfAbsent(
                            idOrigen,
                            key -> new ArrayList<>()
                    )
                    .add(estadoSiguiente);
        }

        return estados.stream()

                .map(estado -> new EstadoDTO(

                        estado.getId(),

                        estado.getNombre(),

                        estado.getDescripcion(),

                        estado.getTipo(),

                        estado.getOrden(),

                        estadosSiguientesPorOrigen.getOrDefault(
                                estado.getId(),
                                List.of()
                        )

                ))

                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<EstadoDTO> listStatesPaginated(Pageable pageable, String term) {

        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        Page<EstadosEntity> result;

        if (StringUtils.hasText(normalized) && normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            result = Page.empty(pageable);
        } else {
            Sort.Order ordenNumericoSort = pageable.getSort().getOrderFor(SORT_COL_ORDEN_NUMERICO);
            if (ordenNumericoSort != null || pageable.getSort().isUnsorted()) {
                Pageable unsorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());
                boolean desc = ordenNumericoSort != null && ordenNumericoSort.isDescending();
                if (!StringUtils.hasText(normalized)) {
                    result = desc
                            ? estadosRepository.findAllPaginatedOrderByNumericOrdenDesc(unsorted)
                            : estadosRepository.findAllPaginatedOrderByNumericOrdenAsc(unsorted);
                } else {
                    result = desc
                            ? estadosRepository.findAllPaginatedWithTextOrderByNumericOrdenDesc(normalized, unsorted)
                            : estadosRepository.findAllPaginatedWithTextOrderByNumericOrdenAsc(normalized, unsorted);
                }
            } else if (!StringUtils.hasText(normalized)) {
                result = estadosRepository.findAllPaginated(pageable);
            } else {
                result = estadosRepository.findAllPaginatedWithText(normalized, pageable);
            }
        }

        if (result.isEmpty()) {
            return new PageResponseDTO<>(
                List.of(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isFirst(),
                result.isLast()
            );
        }

        Set<Long> idsOrigen = result.getContent()
            .stream()
            .map(EstadosEntity::getId)
            .collect(Collectors.toSet());
        
        List<EstadoSiguienteEntity> relaciones = estadoSiguienteRepository.findAllByIdEstadoOrigenInOrderByIdAsc(idsOrigen);

        Set<Long> idsDestino = relaciones
            .stream()
            .map(EstadoSiguienteEntity::getIdEstadoDestino)
            .collect(Collectors.toSet());

        Map<Long, EstadosEntity> estadosPorId =
            estadosRepository.findAllById(idsDestino)
                .stream()
                .collect(
                    Collectors.toMap(
                        EstadosEntity::getId,
                        Function.identity()
                    )
                );

        Map<Long, List<EstadoSiguienteDTO>> estadosSiguientesPorOrigen = new HashMap<>();

        Map<Long, Set<Long>> destinosPorOrigen = new HashMap<>();

        for (EstadoSiguienteEntity relacion : relaciones) {

            Long idOrigen = relacion.getIdEstadoOrigen();
            Long idDestino = relacion.getIdEstadoDestino();

            EstadosEntity destino = estadosPorId.get(idDestino);
            if (destino == null) {
                continue;
            }

            Set<Long> destinosRegistrados =
                destinosPorOrigen.computeIfAbsent(
                    idOrigen,
                    key -> new HashSet<>()
                );

            if (!destinosRegistrados.add(idDestino)) {
                continue;
            }

            EstadoSiguienteDTO estadoSiguiente = new EstadoSiguienteDTO(
                destino.getId(),
                destino.getNombre()
            );

            estadosSiguientesPorOrigen
                .computeIfAbsent(
                    idOrigen,
                    key -> new ArrayList<>()
                )
                .add(estadoSiguiente);
        }

        List<EstadoDTO> content = result.getContent()
            .stream()
            .map(estado -> new EstadoDTO(
                estado.getId(),
                estado.getNombre(),
                estado.getDescripcion(),
                estado.getTipo(),
                estado.getOrden(),
                estadosSiguientesPorOrigen.getOrDefault(estado.getId(), List.of())
            ))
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

    @Override
    @Transactional(readOnly = true)
    public EstadoDTO getStateById(Long id) {
        return mapToDTO(findState(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextStates(Long idEstadoOrigen) {

        findState(idEstadoOrigen);

        return estadoSiguienteRepository
                .findAllByIdEstadoOrigen(idEstadoOrigen)
                .stream()
                .map(EstadoSiguienteEntity::getIdEstadoDestino)
                .distinct()
                .map(this::findState)
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional
    public void saveNextStates(
            Long idEstadoOrigen,
            EstadoSiguienteFormularioDTO dto
    ) {

        if (idEstadoOrigen == null || idEstadoOrigen <= 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del estado de origen no es válido."
            );
        }

        if (dto == null || dto.estadosDestinoIds() == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe proporcionar la lista de estados siguientes."
            );
        }

        estadosRepository.findByIdForUpdate(idEstadoOrigen)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "El estado de origen no existe."
                ));

        if (dto.estadosDestinoIds().stream()
                .anyMatch(id -> id == null || id <= 0)) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Existen identificadores de estados no válidos."
            );
        }

        Set<Long> destinosSeleccionados =
                new LinkedHashSet<>(dto.estadosDestinoIds());

        if (destinosSeleccionados.contains(idEstadoOrigen)) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Un estado no puede ser su propio estado siguiente."
            );
        }

        List<EstadosEntity> estadosDestino =
                estadosRepository.findAllById(destinosSeleccionados);

        if (estadosDestino.size() != destinosSeleccionados.size()) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "Uno o más estados seleccionados no existen."
            );
        }

        List<EstadoSiguienteEntity> relacionesActuales =
                estadoSiguienteRepository
                        .findAllByIdEstadoOrigen(idEstadoOrigen);

        Set<Long> destinosConservados = new HashSet<>();

        List<EstadoSiguienteEntity> relacionesEliminar =
                new ArrayList<>();

        for (EstadoSiguienteEntity relacion : relacionesActuales) {

            Long idDestino = relacion.getIdEstadoDestino();

            if (!destinosSeleccionados.contains(idDestino)) {

                relacionesEliminar.add(relacion);

            } else if (!destinosConservados.add(idDestino)) {

                relacionesEliminar.add(relacion);
            }
        }

        /*
        * Verificar que las transiciones que se van a eliminar
        * no estén siendo utilizadas por permisos.
        */

        for (EstadoSiguienteEntity relacion : relacionesEliminar) {

        if (permisoRepository.existsByIdEstadoSiguiente(
                relacion.getId()
        )) {

                throw new ApiException(

                        HttpStatus.CONFLICT,

                        "No se puede eliminar un estado siguiente "
                                + "porque la transición está asociada "
                                + "a permisos de uno o más perfiles. "
                                + "Retire primero los permisos correspondientes."

                );
        }
        }

        List<EstadoSiguienteEntity> relacionesCrear =
                new ArrayList<>();

        for (Long idDestino : destinosSeleccionados) {

            if (destinosConservados.contains(idDestino)) {
                continue;
            }

            EstadoSiguienteEntity relacion =
                    new EstadoSiguienteEntity();

            relacion.setIdEstadoOrigen(idEstadoOrigen);
            relacion.setIdEstadoDestino(idDestino);

            relacion.setRegistradoPor(
                    RegistradoPorUtils.value(Accion.INSERT)
            );

            relacion.setFechaCambio(new Date());

            relacionesCrear.add(relacion);
        }

        try {

            if (!relacionesEliminar.isEmpty()) {

                estadoSiguienteRepository.deleteAll(
                        relacionesEliminar
                );

                estadoSiguienteRepository.flush();
            }

            if (!relacionesCrear.isEmpty()) {

                estadoSiguienteRepository.saveAll(
                        relacionesCrear
                );
            }

            estadoSiguienteRepository.flush();

        } catch (DataIntegrityViolationException ex) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No fue posible guardar los estados siguientes "
                    + "debido a una restricción de integridad."
            );
        }
    }

    @Override
    @Transactional
    public void saveState(EstadoFormularioDTO dto) {

        validateForm(dto);

        validateInitialOrder(dto.orden().trim(), null);

        EstadosEntity entity = new EstadosEntity();

        applyForm(entity, dto);

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.INSERT)
        );

        entity.setFechaCambio(new Date());

        estadosRepository.save(entity);
    }

    @Override
    @Transactional
    public void updateState(
            Long id,
            EstadoFormularioDTO dto
    ) {

        validateForm(dto);

        EstadosEntity entity = findState(id);

        String nuevoOrden = dto.orden().trim();

        if (ORDEN_ESTADO_INICIAL.equals(entity.getOrden())
                && !ORDEN_ESTADO_INICIAL.equals(nuevoOrden)) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede modificar el orden del estado inicial."
            );
        }

        validateInitialOrder(nuevoOrden, id);

        applyForm(entity, dto);

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.UPDATE)
        );

        entity.setFechaCambio(new Date());

        estadosRepository.save(entity);
    }

    @Override
    @Transactional
    public void deleteState(Long id) {

        EstadosEntity entity = findStateForUpdate(id);

        validateDeletion(entity);

        try {

            estadosRepository.delete(entity);
            estadosRepository.flush();

        } catch (DataIntegrityViolationException ex) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el estado porque "
                    + "tiene registros asociados."
            );
        }
    }

    @Override
    @Transactional
    public void deleteStates(List<Long> ids) {

        if (ids == null
                || ids.isEmpty()
                || ids.stream().anyMatch(
                        id -> id == null || id <= 0
                )) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar estados válidos."
            );
        }

        List<EstadosEntity> entities = ids.stream()
            .distinct()
            .sorted()
            .map(this::findStateForUpdate)
            .toList();

        // Validar todos antes de eliminar.
        entities.forEach(this::validateDeletion);

        try {

            estadosRepository.deleteAll(entities);
            estadosRepository.flush();

        } catch (DataIntegrityViolationException ex) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se pudieron eliminar los estados "
                    + "porque existen registros asociados."
            );
        }
    }

    private static int ordenNumericoParaOrdenar(EstadosEntity estado) {
        Integer parsed = estado == null ? null : EstadoOrdenUtils.parseOrden(estado.getOrden());
        return parsed != null ? parsed : Integer.MAX_VALUE;
    }

    private EstadosEntity findState(Long id) {

        if (id == null || id <= 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del estado es obligatorio."
            );
        }

        return estadosRepository.findById(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Estado no encontrado."
                ));
    }

    private EstadosEntity findStateForUpdate(Long id) {

        if (id == null || id <= 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del estado no es válido."
            );
        }

        return estadosRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "Estado no encontrado."
                ));
    }

    private void applyForm(
            EstadosEntity entity,
            EstadoFormularioDTO dto
    ) {

        entity.setNombre(dto.nombre().trim());
        entity.setDescripcion(dto.descripcion().trim());
        entity.setTipo(dto.tipo().trim());
        entity.setOrden(dto.orden().trim());
    }

    private void validateForm(EstadoFormularioDTO dto) {

        if (dto == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La información del estado es obligatoria."
            );
        }

        if (!StringUtils.hasText(dto.nombre())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El nombre del estado es obligatorio."
            );
        }

        if (!StringUtils.hasText(dto.descripcion())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La descripción del estado es obligatoria."
            );
        }

        if (!StringUtils.hasText(dto.tipo())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo del estado es obligatorio."
            );
        }

        if (!StringUtils.hasText(dto.orden())) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El orden del estado es obligatorio."
            );
        }

        if (dto.tipo().trim().length() > 30) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo no puede superar los 30 caracteres."
            );
        }

        if (dto.orden().trim().length() > 30) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El orden no puede superar los 30 caracteres."
            );
        }
    }

    private void validateInitialOrder(
            String orden,
            Long id
    ) {

        if (!ORDEN_ESTADO_INICIAL.equals(orden)) {
            return;
        }

        estadosRepository.findFirstByOrden(orden)
                .ifPresent(existing -> {

                    if (!Objects.equals(existing.getId(), id)) {

                        throw new ApiException(
                                HttpStatus.CONFLICT,
                                "Ya existe un estado con el orden inicial."
                        );
                    }
                });
    }

    private void validateDeletion(EstadosEntity entity) {

        if (ORDEN_ESTADO_INICIAL.equals(entity.getOrden())) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el estado inicial."
            );
        }

        Long id = entity.getId();

        boolean hasReferences =
                hasReferences(
                        """
                        SELECT COUNT(e)
                        FROM EstadoCargaEntity e
                        WHERE e.idEstadoAnterior = :id
                           OR e.idEstadoNuevo = :id
                        """,
                        id
                )
                || hasReferences(
                        """
                        SELECT COUNT(e)
                        FROM EstadoSiguienteEntity e
                        WHERE e.idEstadoOrigen = :id
                           OR e.idEstadoDestino = :id
                        """,
                        id
                )
                || hasReferences(
                        """
                        SELECT COUNT(p)
                        FROM PerfilEstadoEntity p
                        WHERE p.idEstado = :id
                        """,
                        id
                );

        if (hasReferences) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No se puede eliminar el estado porque "
                    + "tiene registros asociados."
            );
        }
    }

    private boolean hasReferences(String query, Long id) {

        return entityManager
                .createQuery(query, Long.class)
                .setParameter("id", id)
                .getSingleResult() > 0;
    }

    private EstadoDTO mapToDTO(EstadosEntity entity) {

        return new EstadoDTO(
                entity.getId(),
                entity.getNombre(),
                entity.getDescripcion(),
                entity.getTipo(),
                entity.getOrden()
        );
    }
}