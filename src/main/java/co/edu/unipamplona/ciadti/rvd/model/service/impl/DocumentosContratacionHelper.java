package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoAdjuntoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentCategoryDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentFileDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocumentoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoDocumentoContratacionEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocumentoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoDocumentoContratacionRepository;
import co.edu.unipamplona.ciadti.rvd.util.SoporteDocumentalMediaUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
class DocumentosContratacionHelper {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String CDOC_RELATIVE_ROOT = "archivos/cdoc";
    private static final int SUPPORT_DOCUMENTS_SCHEMA_VERSION = 1;

    @Value("${file.cdoc.path}")
    private String cdocStoragePath;

    private final CargaDocumentoRepository cargaDocumentoRepository;
    private final TipoDocumentoContratacionRepository tipoDocumentoContratacionRepository;

    PublicSupportDocumentsDTO listarDocumentosRegistrados(Long idCargaDocente) {
        List<CargaDocumentoEntity> documentos = cargaDocumentoRepository.findAllByIdCargaDocenteOrderByIdAsc(idCargaDocente);

        Map<Long, List<CargaDocumentoEntity>> documentosPorTipo = documentos.stream()
                .filter(doc -> doc.getAdjunto() != null && !doc.getAdjunto().isBlank())
                .collect(Collectors.groupingBy(
                        CargaDocumentoEntity::getIdTipoDocumentoContratacion,
                        LinkedHashMap::new,
                        Collectors.toList()));

        List<PublicSupportDocumentCategoryDTO> categorias = new ArrayList<>();
        for (List<CargaDocumentoEntity> registros : documentosPorTipo.values()) {
            TipoDocumentoContratacionEntity tipo = registros.get(0).getTipoDocumentoContratacion();
            if (tipo == null) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No se encontró el tipo de documento registrado");
            }
            List<PublicSupportDocumentFileDTO> archivos = registros.stream()
                    .map(this::toSupportDocumentFile)
                    .toList();
            categorias.add(new PublicSupportDocumentCategoryDTO(
                    String.valueOf(tipo.getId()),
                    tipo.getNombre(),
                    SoporteDocumentalMediaUtils.INDICADOR_OBLIGATORIO.equals(tipo.getObligatorio()),
                    archivos));
        }

        return new PublicSupportDocumentsDTO(SUPPORT_DOCUMENTS_SCHEMA_VERSION, categorias);
    }

    PublicSupportDocumentsDTO listarDocumentosParaRevision(Long idCargaDocente) {
        PublicSupportDocumentsDTO documentos = listarDocumentosRegistrados(idCargaDocente);
        Map<String, PublicSupportDocumentCategoryDTO> categorias = new LinkedHashMap<>();

        tipoDocumentoContratacionRepository.findAllActiveDocumentTypes()
                .forEach(tipo -> {
                    String codigo = String.valueOf(tipo.getId());
                    categorias.put(
                            codigo,
                            new PublicSupportDocumentCategoryDTO(
                                    codigo,
                                    tipo.getNombre(),
                                    SoporteDocumentalMediaUtils.INDICADOR_OBLIGATORIO.equals(tipo.getObligatorio()),
                                    List.of()));
                });

        documentos.categorias()
                .forEach(categoria -> categorias.put(categoria.codigo(), categoria));

        return new PublicSupportDocumentsDTO(
                documentos.version(),
                new ArrayList<>(categorias.values()));
    }

    CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
            Long idCargaDocente,
            String fileId) {
        Long idDocumento = parseDocumentId(fileId);
        CargaDocumentoEntity documento = cargaDocumentoRepository
                .findByIdAndIdCargaDocente(idDocumento, idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el documento solicitado"));

        if (documento.getAdjunto() == null || documento.getAdjunto().isBlank()) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "El documento no contiene un archivo asociado");
        }

        try {
            CargaDocumentoAdjuntoDTO adjunto = JSON.readValue(
                    documento.getAdjunto(),
                    CargaDocumentoAdjuntoDTO.class);
            Path archivo = resolveSupportDocumentPath(documento, adjunto);
            Resource resource = new UrlResource(archivo.toUri());

            if (!resource.isReadable()) {
                throw new ApiException(
                        HttpStatus.NOT_FOUND,
                        "El archivo solicitado no está disponible");
            }

            return new CargaDocumentoArchivoDescargaDTO(
                    resource,
                    adjunto.nombre(),
                    adjunto.extension());
        } catch (IOException ex) {
            log.error("Error recuperando documento {}", idDocumento, ex);
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible recuperar el documento solicitado");
        }
    }

    Path resolveSupportDocumentPath(
            CargaDocumentoEntity documento,
            CargaDocumentoAdjuntoDTO adjunto) throws IOException {
        if (adjunto == null
                || adjunto.path() == null
                || adjunto.nombre() == null
                || adjunto.nombre().isBlank()
                || adjunto.extension() == null) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El documento contiene información incompleta");
        }

        String extension = adjunto.extension().toLowerCase(Locale.ROOT);
        if (!SoporteDocumentalMediaUtils.isExtensionPermitida(extension)) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "La extensión del documento no es válida");
        }

        String prefijoEsperado = CDOC_RELATIVE_ROOT
                + "/" + documento.getIdCargaDocente()
                + "/" + documento.getIdTipoDocumentoContratacion()
                + "/";
        if (!adjunto.path().startsWith(prefijoEsperado)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La ruta del documento no está autorizada");
        }

        String nombreFisico = adjunto.path().substring(prefijoEsperado.length());
        if (!nombreFisico.matches(
                SoporteDocumentalMediaUtils.REGEX_NOMBRE_FISICO_UUID_PREFIX + extension)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El nombre físico del archivo no es válido");
        }

        Path root = Paths.get(cdocStoragePath).toAbsolutePath().normalize();
        Path archivo = root
                .resolve(documento.getIdCargaDocente().toString())
                .resolve(documento.getIdTipoDocumentoContratacion().toString())
                .resolve(nombreFisico)
                .normalize();

        if (!archivo.startsWith(root)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La ruta del archivo no es válida");
        }
        if (!Files.isRegularFile(archivo)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "El archivo solicitado no existe");
        }

        Path rootReal = root.toRealPath();
        Path archivoReal = archivo.toRealPath();
        Path archivoEsperado = rootReal
                .resolve(documento.getIdCargaDocente().toString())
                .resolve(documento.getIdTipoDocumentoContratacion().toString())
                .resolve(nombreFisico)
                .normalize();

        if (!archivoReal.equals(archivoEsperado)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La ruta del archivo no está autorizada");
        }

        return archivoReal;
    }

    private Long parseDocumentId(String fileId) {
        try {
            return Long.valueOf(fileId);
        } catch (NumberFormatException ex) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del documento no es válido");
        }
    }

    private PublicSupportDocumentFileDTO toSupportDocumentFile(CargaDocumentoEntity documento) {
        try {
            CargaDocumentoAdjuntoDTO adjunto = JSON.readValue(
                    documento.getAdjunto(),
                    CargaDocumentoAdjuntoDTO.class);

            if (adjunto == null
                    || adjunto.nombre() == null
                    || adjunto.nombre().isBlank()
                    || adjunto.path() == null
                    || adjunto.path().isBlank()
                    || adjunto.extension() == null
                    || adjunto.tamano() == null
                    || adjunto.tamano() < 0) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "El documento registrado contiene información incompleta");
            }

            return new PublicSupportDocumentFileDTO(
                    String.valueOf(documento.getId()),
                    adjunto.nombre(),
                    adjunto.extension(),
                    adjunto.tamano(),
                    documento.getEstado(),
                    documento.getFechaCambio(),
                    documento.getObservacion());
        } catch (JsonProcessingException ex) {
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible interpretar el adjunto registrado");
        }
    }
}
