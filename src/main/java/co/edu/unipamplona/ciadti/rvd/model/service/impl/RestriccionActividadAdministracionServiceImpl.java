/**
 * Aplicación: rvd
 * Archivo: RestriccionActividadAdministracionServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 02/12/2026
 * Modificaciones:
 * 02/12/2026 - Juan Diego Florez Vera - Creación inicial para administración de tablas básicas
 * 02/12/2026 - Borrado directo: RVDIES no tiene procedimiento PR_RVD_D_* para
 *              RESTRICCIONACTIVIDADES y ninguna tabla de RVDIES referencia
 *              REAC_ID (las columnas REAC_ID de ACADEMICO son otro concepto).
 * 18/12/2026 - Andrés Hernández - Implementación de paginación
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.RestriccionActividadAdministracionMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.OpcionAgrupadaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadAdministracionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.RestriccionActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.RestriccionActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.RestriccionActividadAdministracionProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.RestriccionActividadAdministracionService;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestriccionActividadAdministracionServiceImpl
        implements RestriccionActividadAdministracionService {

    private final RestriccionActividadesRepository restriccionActividadesRepository;

    private final RestriccionActividadAdministracionMapper
            restriccionActividadAdministracionMapper;

    private static final int MIN_SEARCH_TERM_LENGTH = 2;

    @Override
    @Transactional(readOnly = true)
    public List<RestriccionActividadAdministracionListadoDTO> listRestricciones() {

        List<RestriccionActividadAdministracionListadoDTO> result =
                restriccionActividadAdministracionMapper.toListadoDTOList(
                        restriccionActividadesRepository
                                .findAllRestricciones()
                );

        log.info(
                "listRestricciones ===> Restricciones listadas. total={}",
                result.size()
        );

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<RestriccionActividadAdministracionListadoDTO> listRestriccionesPaginated(Pageable pageable, String term) {
        log.info("listRestriccionesPaginated ===> Listando restricciones. page={}, size={}",
            pageable.getPageNumber(),
            pageable.getPageSize()
        );

        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        Page<RestriccionActividadAdministracionProjection> result;

        if (!StringUtils.hasText(normalized)) {
            result = restriccionActividadesRepository
                .findAllRestriccionesPaginated(pageable);
        } else if (normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            result = Page.empty(pageable);
        } else {
            result = restriccionActividadesRepository
                .findAllRestriccionesPaginatedWithText(normalized, pageable);
        }

        List<RestriccionActividadAdministracionListadoDTO> content = restriccionActividadAdministracionMapper.toListadoDTOList(result.getContent());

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
    public List<OpcionAgrupadaDTO> listTiposVinculacion() {

        List<OpcionAgrupadaDTO> result =
                restriccionActividadAdministracionMapper.toOpcionDTOList(
                        restriccionActividadesRepository.findTiposVinculacion()
                );

        log.info(
                "listTiposVinculacion ===> Tipos de vinculación. total={}",
                result.size()
        );

        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public List<OpcionAgrupadaDTO> listTiposActividadPrimerNivel() {

        List<OpcionAgrupadaDTO> result =
                restriccionActividadAdministracionMapper.toOpcionDTOList(
                        restriccionActividadesRepository
                                .findTiposActividadPrimerNivel()
                );

        log.info(
                "listTiposActividadPrimerNivel ===> Actividades de primer nivel. total={}",
                result.size()
        );

        return result;
    }

    @Override
    @Transactional
    public void saveRestriccion(
            RestriccionActividadAdministracionFormularioDTO dto
    ) {

        validate(dto);

        log.info(
                "saveRestriccion ===> Guardando. tiviId={}, tiacId={}",
                dto.idTipoVinculacion(),
                dto.idTipoActividad()
        );

        if (
            restriccionActividadesRepository.countByVinculacionYActividad(
                    dto.idTipoVinculacion(),
                    dto.idTipoActividad()
            ) > 0
        ) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Ya existe una restricción para ese tipo de vinculación y esa actividad"
            );
        }

        RestriccionActividadesEntity entity =
                new RestriccionActividadesEntity();

        fill(entity, dto);

        restriccionActividadesRepository.save(entity);

        log.info(
                "saveRestriccion ===> Restricción guardada. tiviId={}, tiacId={}",
                dto.idTipoVinculacion(),
                dto.idTipoActividad()
        );
    }

    @Override
    @Transactional
    public void updateRestriccion(
            Long id,
            RestriccionActividadAdministracionFormularioDTO dto
    ) {

        validate(dto);

        log.info(
                "updateRestriccion ===> Actualizando. id={}, tiviId={}, tiacId={}",
                id,
                dto.idTipoVinculacion(),
                dto.idTipoActividad()
        );

        RestriccionActividadesEntity entity =
                restriccionActividadesRepository.findById(id)
                        .orElseThrow(
                                () -> new ApiException(
                                        HttpStatus.NOT_FOUND,
                                        "No existe la restricción con id " + id
                                )
                        );

        if (
            restriccionActividadesRepository
                    .countByVinculacionYActividadAndIdNot(
                            dto.idTipoVinculacion(),
                            dto.idTipoActividad(),
                            id
                    ) > 0
        ) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Ya existe una restricción para ese tipo de vinculación y esa actividad"
            );
        }

        fill(entity, dto);

        restriccionActividadesRepository.save(entity);

        log.info(
                "updateRestriccion ===> Restricción actualizada. id={}",
                id
        );
    }

    @Override
    @Transactional
    public void deleteRestriccion(Long id) {

        log.info(
                "deleteRestriccion ===> Eliminando. id={}",
                id
        );

        RestriccionActividadesEntity entity =
                restriccionActividadesRepository.findById(id)
                        .orElseThrow(
                                () -> new ApiException(
                                        HttpStatus.NOT_FOUND,
                                        "No existe la restricción con id " + id
                                )
                        );

        restriccionActividadesRepository.delete(entity);
        restriccionActividadesRepository.flush();

        log.info(
                "deleteRestriccion ===> Restricción eliminada. id={}",
                id
        );
    }

    @Override
    @Transactional
    public void deleteBulkRestricciones(List<Long> ids) {

        if (
            ids == null ||
            ids.isEmpty()
        ) {
            return;
        }

        log.info(
                "deleteBulkRestricciones ===> Eliminación masiva. total={}",
                ids.size()
        );

        for (Long id : ids) {
            deleteRestriccion(id);
        }
    }

    private void fill(
            RestriccionActividadesEntity entity,
            RestriccionActividadAdministracionFormularioDTO dto
    ) {

        entity.setIdTipoVinculacion(
                dto.idTipoVinculacion()
        );

        entity.setIdTipoActividad(
                dto.idTipoActividad()
        );

        entity.setRegistradoPor(
                RegistradoPorUtils.value(
                        entity.getId() == null
                                ? Accion.INSERT
                                : Accion.UPDATE
                )
        );

        entity.setFechaCambio(
                new Date()
        );
    }

    private void validate(
            RestriccionActividadAdministracionFormularioDTO dto
    ) {

        if (dto == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La información del registro es obligatoria"
            );
        }

        if (dto.idTipoVinculacion() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de vinculación es obligatorio"
            );
        }

        if (
            restriccionActividadesRepository
                    .countTipoVinculacion(dto.idTipoVinculacion()) == 0
        ) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de vinculación seleccionado no existe"
            );
        }

        if (dto.idTipoActividad() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La actividad es obligatoria"
            );
        }

        if (
            restriccionActividadesRepository
                    .countTipoActividadPrimerNivel(dto.idTipoActividad()) == 0
        ) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La actividad seleccionada no existe o no es de primer nivel: "
                            + "sólo se pueden restringir actividades sin IDPADRE"
            );
        }
    }
}
