package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;

import co.edu.unipamplona.ciadti.rvd.model.dto.ClasificacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DedicacionDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoHorasDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoContratoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.FormaPagoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionEntity;

import co.edu.unipamplona.ciadti.rvd.model.enums.TipoHorasEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.TipoContratoEnum;
import co.edu.unipamplona.ciadti.rvd.model.enums.FormaPago;

import co.edu.unipamplona.ciadti.rvd.model.repository.ClasificacionDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DedicacionDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionRepository;

import co.edu.unipamplona.ciadti.rvd.model.service.TipoVinculacionService;

import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TipoVinculacionServiceImpl
        implements TipoVinculacionService {

    private final TipoVinculacionRepository tipoVinculacionRepository;

    private final ClasificacionDocenteRepository clasificacionDocenteRepository;

    private final DedicacionDocenteRepository dedicacionDocenteRepository;

    private static final int MIN_SEARCH_TERM_LENGTH = 2;

    /*
     * LISTAR TIPOS DE VINCULACION
     */

    @Override
    @Transactional(readOnly = true)
    public List<TipoVinculacionDTO> listActive() {

        return tipoVinculacionRepository
                .findAllByOrderByIdAsc()
                .stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<TipoVinculacionDTO> listActivePaginated(Pageable pageable, String term) {
        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        Page<TipoVinculacionEntity> result;

        if (!StringUtils.hasText(normalized)) {
            result = tipoVinculacionRepository
                .findAllPaginated(pageable);
        } else if (normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            result = Page.empty(pageable);
        } else {
            result = tipoVinculacionRepository
                .findAllPaginatedWithText(normalized, pageable);
        }

        List<TipoVinculacionDTO> content = result.getContent()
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
     * CONSULTAR TIPO DE VINCULACION POR ID
     */

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionDTO getById(Long id) {

        validateId(id);

        TipoVinculacionEntity entity =
                tipoVinculacionRepository.findById(id)

                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "El tipo de vinculación seleccionado no existe."
                        ));

        return mapToDTO(entity);
    }


    /*
     * CREAR TIPO DE VINCULACION
     */

    @Override
    @Transactional
    public TipoVinculacionDTO create(TipoVinculacionDTO dto) {

        TipoVinculacionDTO normalized = validateForm(dto);

        validateDuplicate(normalized, null);

        TipoVinculacionEntity entity =
                new TipoVinculacionEntity();

        applyForm(entity, normalized);

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.INSERT)
        );

        entity.setFechaCambio(new Date());

        return mapToDTO(
                tipoVinculacionRepository.saveAndFlush(entity)
        );
    }


    /*
     * ACTUALIZAR TIPO DE VINCULACION
     */

    @Override
    @Transactional
    public TipoVinculacionDTO update(
            Long id,
            TipoVinculacionDTO dto
    ) {

        validateId(id);

        TipoVinculacionEntity entity =
                tipoVinculacionRepository.findByIdForUpdate(id)

                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "El tipo de vinculación seleccionado no existe."
                        ));

        TipoVinculacionDTO normalized = validateForm(dto);

        // Si no existen cambios reales, no actualizar.

        if (matchesConfiguration(entity, normalized)) {

            return mapToDTO(entity);
        }

        // Evitar modificar configuraciones base utilizadas
        // por otros módulos (se permite ajustar indicador de medio tiempo).

        if (!matchesBaseConfiguration(entity, normalized)) {

            validateAssociatedRecords(id);
        }

        validateDuplicate(normalized, id);

        applyForm(entity, normalized);

        entity.setRegistradoPor(
                RegistradoPorUtils.value(Accion.UPDATE)
        );

        entity.setFechaCambio(new Date());

        return mapToDTO(
                tipoVinculacionRepository.saveAndFlush(entity)
        );
    }


    /*
     * LISTAR CLASIFICACIONES DOCENTES
     */

    @Override
    @Transactional(readOnly = true)
    public List<ClasificacionDocenteDTO> listClasificacionesDocente() {

        return clasificacionDocenteRepository
                .findAllByOrderByDescripcionAsc()
                .stream()
                .map(c -> new ClasificacionDocenteDTO(
                        c.getId(),
                        c.getDescripcion()
                ))
                .toList();
    }


    /*
     * LISTAR DEDICACIONES DOCENTES
     */

    @Override
    @Transactional(readOnly = true)
    public List<DedicacionDocenteDTO> listDedicacionesDocente() {

        return dedicacionDocenteRepository
                .findAllByOrderByDescripcionAsc()
                .stream()
                .map(d -> new DedicacionDocenteDTO(
                        d.getId(),
                        d.getDescripcion()
                ))
                .toList();
    }


    /*
     * CATALOGO DE TIPOS DE HORAS
     */

    @Override
    public List<TipoHorasDTO> listTiposHoras() {

        return Arrays.stream(TipoHorasEnum.values())
                .map(tipo -> new TipoHorasDTO(
                        tipo.name(),
                        tipo.getDescripcion()
                ))
                .toList();
    }


    /*
     * CATALOGO DE TIPOS DE CONTRATO
     */

    @Override
    @Transactional(readOnly = true)
    public List<TipoContratoDTO> listTiposContrato() {

        return Arrays.stream(TipoContratoEnum.values())
                .map(tipo -> new TipoContratoDTO(
                        tipo.name(),
                        tipo.getDescripcion()
                ))
                .toList();
    }


    /*
     * CATALOGO DE FORMAS DE PAGO
     */

    @Override
    @Transactional(readOnly = true)
    public List<FormaPagoDTO> listFormasPago() {

        return Arrays.stream(FormaPago.values())
                .map(forma -> new FormaPagoDTO(
                        forma.name(),
                        forma.getDescripcion()
                ))
                .toList();
    }


    /*
     * VALIDAR Y NORMALIZAR FORMULARIO
     */

    private TipoVinculacionDTO validateForm(
            TipoVinculacionDTO dto
    ) {

        if (dto == null) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La información del tipo de vinculación es obligatoria."
            );
        }

        // Clasificación docente.

        if (dto.idClasificacionDocente() == null
                || dto.idClasificacionDocente() <= 0
                || !clasificacionDocenteRepository.existsById(
                        dto.idClasificacionDocente()
                )) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar una clasificación docente válida."
            );
        }

        // Dedicación docente.

        if (dto.idDedicacionDocente() == null
                || dto.idDedicacionDocente() <= 0
                || !dedicacionDocenteRepository.existsById(
                        dto.idDedicacionDocente()
                )) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar una dedicación docente válida."
            );
        }

        // Horas mínimas y máximas.

        BigDecimal minimo = parseHours(
                dto.minimo(),
                "Las horas mínimas"
        );

        BigDecimal maximo = parseHours(
                dto.maximo(),
                "Las horas máximas"
        );

        if (maximo.compareTo(minimo) < 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Las horas máximas no pueden ser inferiores a las horas mínimas."
            );
        }

        // Validar tipo de contrato.

        String tipoContrato = validateEnum(
                TipoContratoEnum.class,
                dto.tipoContrato(),
                "tipo de contrato"
        );

        // Validar forma de pago.

        String formaPago = validateEnum(
                FormaPago.class,
                dto.formaPago(),
                "forma de pago"
        );

        // Validar tipo de horas.

        String tipoHoras = validateEnum(
                TipoHorasEnum.class,
                dto.tipoHoras(),
                "tipo de horas"
        );

        // Validar indicador de planta.

        Integer esPlanta =
                dto.esPlanta() == null
                        ? 0
                        : dto.esPlanta();

        if (esPlanta != 0 && esPlanta != 1) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El indicador de planta debe ser 0 o 1."
            );
        }

        // Validar indicador de medio tiempo.

        Integer esMedioTiempo =
                dto.esMedioTiempo() == null
                        ? 0
                        : dto.esMedioTiempo();

        if (esMedioTiempo != 0 && esMedioTiempo != 1) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El indicador de medio tiempo debe ser 0 o 1."
            );
        }

        return new TipoVinculacionDTO(

                dto.id(),

                dto.idClasificacionDocente(),

                dto.idDedicacionDocente(),

                minimo.stripTrailingZeros().toPlainString(),

                maximo.stripTrailingZeros().toPlainString(),

                formaPago,

                tipoContrato,

                esPlanta,

                esMedioTiempo,

                tipoHoras

        );
    }


    /*
     * VALIDAR VALORES DE LOS ENUMS
     */

    private <E extends Enum<E>> String validateEnum(
            Class<E> enumClass,
            String value,
            String fieldName
    ) {

        if (value == null || value.isBlank()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar " + fieldName + "."
            );
        }

        String normalized =
                value.trim().toUpperCase(Locale.ROOT);

        try {

            return Enum.valueOf(
                    enumClass,
                    normalized
            ).name();

        } catch (IllegalArgumentException exception) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El valor seleccionado para "
                            + fieldName
                            + " no es válido."
            );
        }
    }


    /*
     * VALIDAR CANTIDAD DE HORAS
     */

    private BigDecimal parseHours(
            String value,
            String fieldName
    ) {

        if (value == null || value.isBlank()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " son obligatorias."
            );
        }

        String normalized = value.trim();

        if (!normalized.matches("[0-9]+(\\.[0-9]+)?")
                || normalized.length() > 30) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    fieldName + " deben ser un número válido mayor o igual a cero."
            );
        }

        return new BigDecimal(normalized);
    }


    /*
     * VALIDAR CONFIGURACIONES DUPLICADAS
     */

    private void validateDuplicate(
            TipoVinculacionDTO dto,
            Long excludedId
    ) {

        boolean exists = tipoVinculacionRepository

                .findAllByIdClasificacionDocenteAndIdDedicacionDocente(
                        dto.idClasificacionDocente(),
                        dto.idDedicacionDocente()
                )

                .stream()

                .filter(entity ->
                        !Objects.equals(
                                entity.getId(),
                                excludedId
                        )
                )

                .anyMatch(entity ->
                        matchesConfiguration(entity, dto)
                );

        if (exists) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Ya existe un tipo de vinculación con esta configuración."
            );
        }
    }


    /*
     * COMPARAR CONFIGURACIONES
     */

    private boolean matchesConfiguration(
            TipoVinculacionEntity entity,
            TipoVinculacionDTO dto
    ) {

        return matchesBaseConfiguration(entity, dto)

                && Objects.equals(
                    normalizeFlag(entity.getEsMedioTiempo()),
                    normalizeFlag(dto.esMedioTiempo())
                );
    }

    private boolean matchesBaseConfiguration(
            TipoVinculacionEntity entity,
            TipoVinculacionDTO dto
    ) {

        return Objects.equals(
                    entity.getIdClasificacionDocente(),
                    dto.idClasificacionDocente()
                )

                && Objects.equals(
                    entity.getIdDedicacionDocente(),
                    dto.idDedicacionDocente()
                )

                && sameNumber(
                    entity.getMinimo(),
                    dto.minimo()
                )

                && sameNumber(
                    entity.getMaximo(),
                    dto.maximo()
                )

                && normalize(entity.getFormaPago())
                    .equals(normalize(dto.formaPago()))

                && normalize(entity.getTipoContrato())
                    .equals(normalize(dto.tipoContrato()))

                && normalize(entity.getTipoHoras())
                    .equals(normalize(dto.tipoHoras()))

                && Objects.equals(
                    normalizeFlag(entity.getEsPlanta()),
                    normalizeFlag(dto.esPlanta())
                );
    }

    private Integer normalizeFlag(Integer value) {

        return value == null ? 0 : value;
    }


    /*
     * COMPARAR VALORES NUMERICOS
     */

    private boolean sameNumber(
            String first,
            String second
    ) {

        if (first == null || second == null) {

            return Objects.equals(first, second);
        }

        try {

            return new BigDecimal(first.trim())
                    .compareTo(
                            new BigDecimal(second.trim())
                    ) == 0;

        } catch (NumberFormatException exception) {

            return first.trim().equals(second.trim());
        }
    }


    /*
     * NORMALIZAR VALORES DE TEXTO
     */

    private String normalize(String value) {

        return value == null
                ? ""
                : value.trim().toUpperCase(Locale.ROOT);
    }


    /*
     * VALIDAR REGISTROS ASOCIADOS
     */

    private void validateAssociatedRecords(Long id) {

        if (tipoVinculacionRepository.countAssociatedCalls(id) > 0) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El tipo de vinculación se encuentra asociado a una o más convocatorias."
            );
        }

        if (tipoVinculacionRepository.countAssociatedActivities(id) > 0) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El tipo de vinculación tiene actividades asociadas."
            );
        }

        if (tipoVinculacionRepository.countAssociatedRestrictions(id) > 0) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El tipo de vinculación tiene restricciones de actividades asociadas."
            );
        }
    }


    /*
     * ASIGNAR DATOS DEL FORMULARIO
     */

    private void applyForm(
            TipoVinculacionEntity entity,
            TipoVinculacionDTO dto
    ) {

        entity.setIdClasificacionDocente(
                dto.idClasificacionDocente()
        );

        entity.setIdDedicacionDocente(
                dto.idDedicacionDocente()
        );

        entity.setMinimo(dto.minimo());

        entity.setMaximo(dto.maximo());

        entity.setFormaPago(dto.formaPago());

        entity.setTipoContrato(dto.tipoContrato());

        entity.setEsPlanta(dto.esPlanta());

        entity.setEsMedioTiempo(dto.esMedioTiempo());

        entity.setTipoHoras(dto.tipoHoras());
    }


    /*
     * VALIDAR IDENTIFICADOR
     */

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del tipo de vinculación no es válido."
            );
        }
    }


    /*
     * CONVERTIR ENTIDAD A DTO
     */

    private TipoVinculacionDTO mapToDTO(
            TipoVinculacionEntity entity
    ) {

        return new TipoVinculacionDTO(

                entity.getId(),

                entity.getIdClasificacionDocente(),

                entity.getIdDedicacionDocente(),

                entity.getMinimo(),

                entity.getMaximo(),

                entity.getFormaPago(),

                entity.getTipoContrato(),

                entity.getEsPlanta(),

                normalizeFlag(entity.getEsMedioTiempo()),

                entity.getTipoHoras()

        );
    }

        /*
        * ELIMINAR TIPO DE VINCULACION
        */

        @Override
        @Transactional
        public void delete(Long id) {

            validateId(id);

            deleteBatch(List.of(id));
        }


        /*
        * ELIMINAR VARIOS TIPOS DE VINCULACION
        */

        @Override
        @Transactional
        public void deleteBatch(List<Long> ids) {

            if (ids == null || ids.isEmpty()) {

                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Debe seleccionar al menos un tipo de vinculación."
                );
            }

            if (ids.stream().anyMatch(
                    id -> id == null || id <= 0
            )) {

                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Existen identificadores no válidos."
                );
            }

            List<Long> idsOrdenados = ids.stream()
                    .distinct()
                    .sorted()
                    .toList();

            // Consultar y bloquear los registros seleccionados.

            for (Long id : idsOrdenados) {

                tipoVinculacionRepository.findByIdForUpdate(id)

                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe el tipo de vinculación con id " + id
                        ));
            }

            // Validar todas las asociaciones antes de eliminar.

            for (Long id : idsOrdenados) {

                validateAssociatedRecords(id);
            }

            String registradoPor =
                    RegistradoPorUtils.value(Accion.DELETE);

            // Ejecutar el procedimiento almacenado.

            for (Long id : idsOrdenados) {

                BigDecimal result =
                        tipoVinculacionRepository.deleteByProcedure(
                                id,
                                registradoPor
                        );

                if (result == null
                        || BigDecimal.ONE.compareTo(result) != 0) {

                    throw new ApiException(
                            HttpStatus.CONFLICT,
                            "No fue posible eliminar el tipo de vinculación con id " + id
                    );
                }
            }
        }

    }