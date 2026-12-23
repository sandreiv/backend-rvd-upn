/**
 * Aplicación: rvd
 * Archivo: PuntosCategoriaServiceImpl.java
 * Paquete: Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 01/12/2026
 * Modificaciones:
 * 01/12/2026 - Andrés Hernández - Creación inicial
 * 18/12/2026 - Andrés Hernández - Implementación de paginación
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.CatalogoAdministracionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PageResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaCatalogoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PuntosCategoriaListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosCategoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.CategoriaCatedraticoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.NivelEducativoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosCategoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CatalogoAdministracionProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PuntosCategoriaListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.PuntosCategoriaService;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class PuntosCategoriaServiceImpl implements PuntosCategoriaService {
    
    private final PuntosCategoriaRepository puntosCategoriaRepository;
    private final NivelEducativoRepository nivelEducativoRepository;
    private final CategoriaCatedraticoRepository categoriaCatedraticoRepository;

    private static final int MIN_SEARCH_TERM_LENGTH = 2;

    @Override
    @Transactional(readOnly = true)
    public PuntosCategoriaCatalogoDTO getCatalogs() {
        log.debug("getCatalogs ===> Consultando catálogos");

        PuntosCategoriaCatalogoDTO result = new PuntosCategoriaCatalogoDTO(
            mapCatalog(nivelEducativoRepository.findAdministrationOptions()),
            mapCatalog(categoriaCatedraticoRepository.findAdministrationOptions())
        );

        log.info("getCatalogs ===> Catálogos consultados");
        return result;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<PuntosCategoriaListadoDTO> listCategoryPoints() {
        log.info("listCategoryPoints ===> Listando puntos por categoría");

        List<PuntosCategoriaListadoDTO> result = puntosCategoriaRepository.findAllCategoryPoints()
            .stream()
            .map(puntosCat -> new PuntosCategoriaListadoDTO(
                puntosCat.getId(),
                puntosCat.getIdNivelEducativo(),
                puntosCat.getNivelEducativo(),
                puntosCat.getIdCategoriaCatedratico(),
                puntosCat.getCategoriaCatedratico(),
                puntosCat.getPuntos(),
                puntosCat.getValorPunto(),
                puntosCat.getEstado()
            ))
            .toList();

        log.info("listCategoryPoints ===> Puntos por categoría listados. total={}", result.size());
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<PuntosCategoriaListadoDTO> listCategoryPointsPaginated(Pageable pageable, String term) {
        log.info("listCategoryPointsPaginated ===> Listando puntos por categoría. page={}, size={}",
            pageable.getPageNumber(),
            pageable.getPageSize()
        );

        String normalized = StringUtils.hasText(term) ? term.trim() : null;
        Page<PuntosCategoriaListadoProjection> result;

        if (!StringUtils.hasText(normalized)) {
            result = puntosCategoriaRepository
                .findAllCategoryPointsPaginated(pageable);
        } else if (normalized.length() < MIN_SEARCH_TERM_LENGTH) {
            result = Page.empty(pageable);
        } else {
            result = puntosCategoriaRepository
                .findAllCategoryPointsPaginatedWithText(normalized, pageable);
        }

        List<PuntosCategoriaListadoDTO> content = result.getContent()
            .stream()
            .map(puntosCat -> new PuntosCategoriaListadoDTO(
                puntosCat.getId(),
                puntosCat.getIdNivelEducativo(),
                puntosCat.getNivelEducativo(),
                puntosCat.getIdCategoriaCatedratico(),
                puntosCat.getCategoriaCatedratico(),
                puntosCat.getPuntos(),
                puntosCat.getValorPunto(),
                puntosCat.getEstado()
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
    @Transactional
    public void saveCategoryPoints(PuntosCategoriaFormularioDTO dto) {
        log.info("saveCategoryPoints ===> Guardando puntos por categoría. idCategoría={}",
            dto != null ? dto.idCategoriaCatedratico() : null
        );

        validate(dto);

        if (puntosCategoriaRepository.existsByIdNivelEducativoAndIdCategoriaCatedratico(dto.idNivelEducativo(), dto.idCategoriaCatedratico())) {
            throw new ApiException(HttpStatus.CONFLICT, "Ya existen puntos registrados para el nivel educativo y la categoría");
        }

        PuntosCategoriaEntity entity = new PuntosCategoriaEntity();
        fill(entity, dto);

        puntosCategoriaRepository.save(entity);

        log.info("saveCategoryPoints ===> Puntos por categoría guardado. idCategoría={}", dto.idCategoriaCatedratico());
    }

    @Override
    @Transactional
    public void updateCategoryPoints(Long id, PuntosCategoriaFormularioDTO dto) {
        log.info("updateCategoryPoints ===> Actualizando puntos por categoría. id={}, idCategoría={}",
            id,
            dto != null ? dto.idCategoriaCatedratico() : null
        );

        validate(dto);

        PuntosCategoriaEntity entity = puntosCategoriaRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el punto por categoría con id " + id));
        
        fill(entity, dto);

        puntosCategoriaRepository.save(entity);

        log.info("updateCategoryPoints ===> Puntos por categoría actualizado. id={}", id);
    }

    @Override
    @Transactional
    public void deleteCategoryPoints(Long id) {
        log.info("deleteCategoryPoints ===> Eliminando puntos por categoría. id={}", id);

        if (id == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del punto por categoría es obligatorio");
        }

        PuntosCategoriaEntity entity = puntosCategoriaRepository.findById(id)
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el punto por categoría con id " + id));

        puntosCategoriaRepository.delete(entity);

        log.info("deleteCategoryPoints ===> Puntos por categoría eliminado. id={}", id);
    }

    @Override
    @Transactional
    public void deleteBulkCategoryPoints(List<Long> ids) {
        log.info("deleteBulkCategoryPoints ===> Eliminando masivamente puntos por categoría. total={}",
            ids != null ? ids.size() : 0);
        
        if (ids == null || ids.isEmpty()) {
            log.debug("deleteBulkCategoryPoints ===> Lista vacía. No se realiza eliminación");
            return;
        }

        for (Long id: ids) {
            deleteCategoryPoints(id);
        }

        log.info("deleteBulkCategoryPoints ===> Eliminación masiva de puntos por categoría finalizada. total={}", ids.size());
    }


    private void fill(PuntosCategoriaEntity entity, PuntosCategoriaFormularioDTO dto) {
        entity.setIdNivelEducativo(dto.idNivelEducativo());
        entity.setIdCategoriaCatedratico(dto.idCategoriaCatedratico());
        entity.setPuntos(normalizeDecimal(dto.puntos(), "La cantidad de puntos"));
        entity.setValorPunto(dto.valorPunto() != null
            ? normalizeDecimal(dto.valorPunto(), "El valor del punto")
            : "0");
        entity.setEstado(normalizeStatus(dto.estado()));

        entity.setRegistradoPor(
            RegistradoPorUtils.value(
                entity.getId() == null
                    ? Accion.INSERT
                    : Accion.UPDATE
            )
        );
        entity.setFechaCambio(new Date());
    }

    private void validate(PuntosCategoriaFormularioDTO dto) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La información del punto por categoría es obligatoria");
        }

        if (dto.puntos() == null || dto.puntos().compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La cantidad de puntos debe ser un número positivo");
        }

        if (dto.valorPunto() != null && dto.valorPunto().compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El valor del punto debe ser un número positivo");
        }
    }

    private String normalizeDecimal(BigDecimal valor, String campo) {
        String normalized = valor.stripTrailingZeros().toPlainString();

        if (normalized.length() > 30) {
            throw new ApiException(HttpStatus.BAD_REQUEST, campo + " no puede superar 30 caracteres");
        }

        return normalized;
    }
    
    private String normalizeStatus(String status) {
        if (!StringUtils.hasText(status)) {
            return "1";
        }

        String normalized = status.trim().toUpperCase();

        return "0".equals(normalized) || "INACTIVO".equals(normalized) || "I".equals(normalized) ? "0" : "1";
    }

    private List<CatalogoAdministracionDTO> mapCatalog(List<CatalogoAdministracionProjection> projections) {
        return projections
            .stream()
            .map(item -> new CatalogoAdministracionDTO(item.getId(), item.getLabel(), item.getCodigo()))
            .toList();
    }
}
