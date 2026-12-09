package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.EntityManager;
import jakarta.persistence.ParameterMode;
import jakarta.persistence.StoredProcedureQuery;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;

import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaParticularMateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoMateriaDTO;

import co.edu.unipamplona.ciadti.rvd.model.entity.MateriaParticularEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.MateriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.ProgramaEntity;

import co.edu.unipamplona.ciadti.rvd.model.enums.TipoMateriaEnum;

import co.edu.unipamplona.ciadti.rvd.model.repository.MateriaParticularRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.MateriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ProgramaRepository;

import co.edu.unipamplona.ciadti.rvd.model.service.MateriaParticularService;

import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MateriaParticularServiceImpl
        implements MateriaParticularService {

    private final MateriaParticularRepository materiaParticularRepository;

    private final MateriaRepository materiaRepository;

    private final ProgramaRepository programaRepository;

    private final EntityManager entityManager;

    private static final int MAX_SEARCH_RESULTS = 20;

    private static final int MIN_SEARCH_LENGTH = 2;

    private static final int MAX_SEARCH_LENGTH = 150;


    /*
     * LISTAR MATERIAS PARTICULARES
     */

    @Override
    @Transactional(readOnly = true)
    public List<MateriaParticularAdministracionDTO> listSubjects() {

        List<MateriaParticularEntity> registros =
                materiaParticularRepository
                        .findAllByOrderByIdAsc();

        if (registros.isEmpty()) {

            return List.of();
        }

        // Obtener los códigos académicos requeridos.

        List<String> codigosMaterias = registros.stream()

                .map(MateriaParticularEntity::getCodigoMateria)

                .filter(Objects::nonNull)

                .map(String::valueOf)

                .distinct()

                .toList();

        // Obtener los identificadores de programas.

        List<Long> idsProgramas = registros.stream()

                .map(MateriaParticularEntity::getIdPrograma)

                .filter(Objects::nonNull)

                .distinct()

                .toList();

        // Consultar las materias correspondientes.

        Map<String, MateriaEntity> materiasPorCodigo =
                materiaRepository.findAllById(codigosMaterias)

                        .stream()

                        .collect(Collectors.toMap(

                                MateriaEntity::getCodigoMateria,

                                Function.identity()

                        ));

        // Consultar los programas correspondientes.

        Map<Long, ProgramaEntity> programasPorId =
                programaRepository.findAllById(idsProgramas)

                        .stream()

                        .collect(Collectors.toMap(

                                ProgramaEntity::getId,

                                Function.identity()

                        ));

        return registros.stream()

                .map(registro -> mapToDTO(

                        registro,

                        materiasPorCodigo.get(
                                String.valueOf(
                                        registro.getCodigoMateria()
                                )
                        ),

                        programasPorId.get(
                                registro.getIdPrograma()
                        )

                ))

                .toList();
    }


    /*
     * CONSULTAR MATERIA PARTICULAR POR ID
     */

    @Override
    @Transactional(readOnly = true)
    public MateriaParticularAdministracionDTO getSubjectById(
            Long id
    ) {

        return mapToDTO(
                findSubject(id)
        );
    }


    /*
     * CREAR MATERIA PARTICULAR
     */

    @Override
    @Transactional
    public MateriaParticularAdministracionDTO saveSubject(
            MateriaParticularFormularioDTO dto
    ) {

        validateForm(dto);

        // Serializar modificaciones de configuraciones
        // relacionadas con la misma materia académica.

        lockAcademicSubject(dto.codigoMateria());

        validateAcademicReferences(dto);

        validateDuplicate(dto, null);

        MateriaParticularEntity entity =
                new MateriaParticularEntity();

        applyForm(entity, dto);

        entity.setRegistradoPor(

                RegistradoPorUtils.value(
                        Accion.INSERT
                )

        );

        entity.setFechaCambio(new Date());

        MateriaParticularEntity saved =
                materiaParticularRepository
                        .saveAndFlush(entity);

        return mapToDTO(saved);
    }


    /*
     * ACTUALIZAR MATERIA PARTICULAR
     */

    @Override
    @Transactional
    public MateriaParticularAdministracionDTO updateSubject(

            Long id,

            MateriaParticularFormularioDTO dto

    ) {

        validateForm(dto);

        lockAcademicSubject(dto.codigoMateria());

        MateriaParticularEntity entity =
                findSubjectForUpdate(id);

        validateAcademicReferences(dto);

        validateDuplicate(dto, id);

        boolean configuracionModificada =

                !Objects.equals(
                        entity.getCodigoMateria(),
                        dto.codigoMateria()
                )

                || !Objects.equals(
                        entity.getIdPrograma(),
                        dto.idPrograma()
                )

                || !Objects.equals(
                        entity.getTipoMateria(),
                        dto.tipoMateria()
                )

                || !Objects.equals(
                        entity.getDocentesxgrupo(),
                        dto.docentesXgrupo()
                );

        if (!configuracionModificada) {

            return mapToDTO(entity);
        }

        // Proteger configuraciones utilizadas en proyectos.

        validateAssociatedProjects(id);

        applyForm(entity, dto);

        entity.setRegistradoPor(

                RegistradoPorUtils.value(
                        Accion.UPDATE
                )

        );

        entity.setFechaCambio(new Date());

        MateriaParticularEntity updated =
                materiaParticularRepository
                        .saveAndFlush(entity);

        return mapToDTO(updated);
    }


    /*
     * ELIMINAR MATERIA PARTICULAR
     */

    @Override
    @Transactional
    public void deleteSubject(Long id) {

        validateId(id);

        deleteSubjects(List.of(id));
    }


    /*
     * ELIMINAR VARIAS MATERIAS PARTICULARES
     */

    @Override
    @Transactional
    public void deleteSubjects(List<Long> ids) {

        if (ids == null || ids.isEmpty()) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "Debe seleccionar al menos una materia particular."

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

        // Bloquear todos los registros seleccionados.

        List<MateriaParticularEntity> registros =
                idsOrdenados.stream()

                        .map(this::findSubjectForUpdate)

                        .toList();

        // Validar todos antes de eliminar alguno.

        for (MateriaParticularEntity registro : registros) {

            validateAssociatedProjects(
                    registro.getId()
            );
        }

        // Eliminar mediante procedimiento almacenado.

        for (MateriaParticularEntity registro : registros) {

            executeDeleteProcedure(
                    registro.getId()
            );

            entityManager.detach(registro);
        }
    }


    /*
     * LISTAR TIPOS DE MATERIA DESDE EL ENUM
     */

    @Override
    @Transactional(readOnly = true)
    public List<TipoMateriaDTO> listSubjectTypes() {

        return Arrays.stream(

                TipoMateriaEnum.values()

        )

        .map(tipo -> new TipoMateriaDTO(

                tipo.name(),

                tipo.getDescripcion()

        ))

        .toList();
    }


    /*
     * BUSCAR PROGRAMAS ACADEMICOS
     */

    @Override
    @Transactional(readOnly = true)
    public List<MateriaParticularProgramaDTO> searchPrograms(
            String term
    ) {

        String search = validateSearchTerm(term);

        if (search.length() < MIN_SEARCH_LENGTH) {

            return List.of();
        }

        return programaRepository.findAdministrationOptions()

                .stream()

                .filter(programa ->
                        programa.getId() != null
                )

                .filter(programa ->

                        normalize(
                                programa.getLabel()
                        ).contains(search)

                        || normalize(
                                programa.getCodigo()
                        ).contains(search)

                        || String.valueOf(
                                programa.getId()
                        ).contains(search)

                )

                .limit(MAX_SEARCH_RESULTS)

                .map(programa ->
                        new MateriaParticularProgramaDTO(

                                programa.getId(),

                                programa.getCodigo(),

                                programa.getLabel()

                        )
                )

                .toList();
    }


    /*
     * BUSCAR MATERIAS DE UN PROGRAMA
     */

   @Override
   @Transactional(readOnly = true)
        public List<MateriaParticularMateriaDTO> searchSubjects(
                Long idPrograma,
                String term
        ) {

        String search = validateSearchTerm(term);

        if (search.length() < MIN_SEARCH_LENGTH) {

                return List.of();
        }

        Map<Long, MateriaParticularMateriaDTO> materias =
                new LinkedHashMap<>();

        // Busqueda general, sin programa academico.

        if (idPrograma == null) {

                for (var materia :
                        materiaRepository.searchAdministrationSubjects(search)) {

                Long codigo = parseAcademicCode(
                        materia.getCodigoMateria()
                );

                if (codigo == null
                        || codigo > 9_007_199_254_740_991L) {

                        continue;
                }

                materias.putIfAbsent(

                        codigo,

                        new MateriaParticularMateriaDTO(
                                codigo,
                                materia.getLabel()
                        )
                );

                if (materias.size() >= MAX_SEARCH_RESULTS) {

                        break;
                }
                }

                return List.copyOf(materias.values());
        }

        // Busqueda por programa academico.

        validateId(idPrograma);

        if (!programaRepository.existsById(idPrograma)) {

                throw new ApiException(

                        HttpStatus.NOT_FOUND,

                        "El programa académico seleccionado no existe."

                );
        }

        for (var materia :
                materiaRepository.findByPrograma(idPrograma)) {

                Long codigo = parseAcademicCode(
                        materia.getCodigoMateria()
                );

                if (codigo == null
                        || codigo > 9_007_199_254_740_991L) {

                continue;
                }

                boolean matches =

                        normalize(
                                materia.getNombre()
                        ).contains(search)

                        || String.valueOf(codigo)
                                .contains(search);

                if (!matches) {

                continue;
                }

                materias.putIfAbsent(

                        codigo,

                        new MateriaParticularMateriaDTO(

                                codigo,

                                materia.getNombre()

                        )
                );

                if (materias.size() >= MAX_SEARCH_RESULTS) {

                break;
                }
        }

        return List.copyOf(materias.values());
     }


    /*
     * VALIDAR FORMULARIO
     */

    private void validateForm(
            MateriaParticularFormularioDTO dto
    ) {

        if (dto == null) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "La información de la materia particular es obligatoria."

            );
        }

        if (dto.idPrograma() != null
                && dto.idPrograma() <= 0) {

        throw new ApiException(

                HttpStatus.BAD_REQUEST,

                "El programa académico seleccionado no es válido."

        );
        }

        if (dto.idPrograma() == null
                || dto.idPrograma() <= 0) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "Debe seleccionar un programa académico válido."

            );
        }

        if (dto.tipoMateria() == null) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "Debe seleccionar el tipo de materia."

            );
        }

        if (dto.docentesXgrupo() != null
                && dto.docentesXgrupo() <= 0) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "La cantidad de docentes por grupo debe ser mayor que cero."

            );
        }
    }


    /*
     * VALIDAR REFERENCIAS ACADEMICAS
     */

    private void validateAcademicReferences(
                MateriaParticularFormularioDTO dto
        ) {

        String codigoMateria =
                String.valueOf(dto.codigoMateria());

        // La materia siempre es obligatoria.

        if (!materiaRepository.existsById(codigoMateria)) {

                throw new ApiException(

                        HttpStatus.NOT_FOUND,

                        "La materia académica seleccionada no existe."

                );
        }

        // El programa academico es opcional.

        if (dto.idPrograma() == null) {

                return;
        }

        // Si se selecciona un programa, debe existir.

        if (!programaRepository.existsById(
                dto.idPrograma()
        )) {

                throw new ApiException(

                        HttpStatus.NOT_FOUND,

                        "El programa académico seleccionado no existe."

                );
        }

        // Validar que la materia pertenezca al programa.

        boolean materiaPerteneceAlPrograma =

                materiaRepository

                        .findByPrograma(dto.idPrograma())

                        .stream()

                        .anyMatch(materia ->

                                codigoMateria.equals(

                                        materia.getCodigoMateria()

                                )

                        );

        if (!materiaPerteneceAlPrograma) {

                throw new ApiException(

                        HttpStatus.BAD_REQUEST,

                        "La materia seleccionada no pertenece al programa académico."

                );
        }
     }


    /*
     * VALIDAR REGISTROS DUPLICADOS
     */

    private void validateDuplicate(

            MateriaParticularFormularioDTO dto,

            Long id

    ) {

        boolean exists;

        if (id == null) {

            exists = materiaParticularRepository

                    .existsByCodigoMateriaAndIdProgramaAndTipoMateria(

                            dto.codigoMateria(),

                            dto.idPrograma(),

                            dto.tipoMateria()

                    );

        } else {

            exists = materiaParticularRepository

                    .existsByCodigoMateriaAndIdProgramaAndTipoMateriaAndIdNot(

                            dto.codigoMateria(),

                            dto.idPrograma(),

                            dto.tipoMateria(),

                            id

                    );
        }

        if (exists) {

            throw new ApiException(

                    HttpStatus.CONFLICT,

                    "La materia ya se encuentra registrada con el mismo programa y tipo."

            );
        }
    }


    /*
     * VALIDAR PROYECTOS ASOCIADOS
     */

    private void validateAssociatedProjects(Long id) {

        long total =
                materiaParticularRepository
                        .countAssociatedProjects(id);

        if (total > 0) {

            throw new ApiException(

                    HttpStatus.CONFLICT,

                    "No se puede modificar o eliminar la materia particular "
                            + "porque se encuentra asociada a uno o más proyectos."

            );
        }
    }


    /*
     * BLOQUEAR MATERIA ACADEMICA
     */

    private void lockAcademicSubject(Long codigoMateria) {

        MateriaEntity materia = entityManager.find(

                MateriaEntity.class,

                String.valueOf(codigoMateria),

                jakarta.persistence.LockModeType.PESSIMISTIC_WRITE

        );

        if (materia == null) {

            throw new ApiException(

                    HttpStatus.NOT_FOUND,

                    "La materia académica seleccionada no existe."

            );
        }
    }


    /*
     * ASIGNAR INFORMACION DEL FORMULARIO
     */

    private void applyForm(

            MateriaParticularEntity entity,

            MateriaParticularFormularioDTO dto

    ) {

        entity.setCodigoMateria(
                dto.codigoMateria()
        );

        entity.setIdPrograma(
                dto.idPrograma()
        );

        entity.setTipoMateria(
                dto.tipoMateria()
        );

        entity.setDocentesxgrupo(
                dto.docentesXgrupo()
        );
    }


    /*
     * BUSCAR MATERIA PARTICULAR
     */

    private MateriaParticularEntity findSubject(Long id) {

        validateId(id);

        return materiaParticularRepository.findById(id)

                .orElseThrow(() -> new ApiException(

                        HttpStatus.NOT_FOUND,

                        "La materia particular seleccionada no existe."

                ));
    }


    /*
     * BUSCAR Y BLOQUEAR MATERIA PARTICULAR
     */

    private MateriaParticularEntity findSubjectForUpdate(
            Long id
    ) {

        validateId(id);

        return materiaParticularRepository

                .findByIdForUpdate(id)

                .orElseThrow(() -> new ApiException(

                        HttpStatus.NOT_FOUND,

                        "La materia particular seleccionada no existe."

                ));
    }


    /*
     * VALIDAR IDENTIFICADOR
     */

    private void validateId(Long id) {

        if (id == null || id <= 0) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "El identificador proporcionado no es válido."

            );
        }
    }


    /*
     * VALIDAR TEXTO DE BUSQUEDA
     */

    private String validateSearchTerm(String term) {

        String value = term == null

                ? ""

                : term.trim();

        if (value.length() > MAX_SEARCH_LENGTH) {

            throw new ApiException(

                    HttpStatus.BAD_REQUEST,

                    "El criterio de búsqueda no puede superar los 150 caracteres."

            );
        }

        return normalize(value);
    }


    /*
     * NORMALIZAR BUSQUEDA
     */

    private String normalize(String value) {

        if (value == null) {

            return "";
        }

        return Normalizer.normalize(

                value.trim(),

                Normalizer.Form.NFD

        )

        .replaceAll("\\p{M}+", "")

        .toLowerCase(Locale.ROOT);
    }


    /*
     * CONVERTIR CODIGO ACADEMICO
     */

    private Long parseAcademicCode(String codigo) {

        if (codigo == null) {

            return null;
        }

        try {

            Long value = Long.valueOf(codigo);

            if (value <= 0) {

                return null;
            }

            // Evitar perder ceros iniciales u otros caracteres.

            if (!codigo.equals(String.valueOf(value))) {

                return null;
            }

            return value;

        } catch (NumberFormatException exception) {

            return null;
        }
    }


    /*
     * CONVERTIR REGISTRO A DTO
     */

    private MateriaParticularAdministracionDTO mapToDTO(
            MateriaParticularEntity entity
    ) {

        MateriaEntity materia =

                entity.getCodigoMateria() == null

                ? null

                : materiaRepository.findById(

                        String.valueOf(
                                entity.getCodigoMateria()
                        )

                ).orElse(null);

        ProgramaEntity programa =

                entity.getIdPrograma() == null

                ? null

                : programaRepository.findById(

                        entity.getIdPrograma()

                ).orElse(null);

        return mapToDTO(

                entity,

                materia,

                programa

        );
    }


    /*
     * CONVERTIR REGISTRO A DTO CON CATALOGOS
     */

    private MateriaParticularAdministracionDTO mapToDTO(

            MateriaParticularEntity entity,

            MateriaEntity materia,

            ProgramaEntity programa

    ) {

        TipoMateriaEnum tipo =
                entity.getTipoMateria();

        return new MateriaParticularAdministracionDTO(

                entity.getId(),

                entity.getCodigoMateria(),

                materia == null
                        ? null
                        : materia.getNombre(),

                entity.getIdPrograma(),

                programa == null
                        ? null
                        : programa.getNombre(),

                tipo,

                tipo == null
                        ? null
                        : tipo.getDescripcion(),

                entity.getDocentesxgrupo()

        );
    }


    /*
     * ELIMINAR MEDIANTE PROCEDIMIENTO ALMACENADO
     */

    private void executeDeleteProcedure(Long id) {

        StoredProcedureQuery procedure =
                entityManager.createStoredProcedureQuery(

                        "RVDIES.PR_RVD_D_MATERIAPARTICULAR"

                );

        procedure.registerStoredProcedureParameter(

                1,

                Long.class,

                ParameterMode.IN

        );

        procedure.registerStoredProcedureParameter(

                2,

                String.class,

                ParameterMode.IN

        );

        procedure.registerStoredProcedureParameter(

                3,

                BigDecimal.class,

                ParameterMode.OUT

        );

        procedure.setParameter(

                1,

                id

        );

        procedure.setParameter(

                2,

                RegistradoPorUtils.value(
                        Accion.DELETE
                )

        );

        procedure.execute();

        Object result =
                procedure.getOutputParameterValue(3);

        if (!(result instanceof Number number)
                || number.intValue() != 1) {

            throw new ApiException(

                    HttpStatus.CONFLICT,

                    "No fue posible eliminar la materia particular."

            );
        }
    }

}