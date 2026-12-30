/**
 * Aplicación: rvd
 * Archivo: SoporteDocumentalMediaUtils.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.util
 * Autor: Leonel Perez
 * Fecha de creación: 29/12/2026
 */
package co.edu.unipamplona.ciadti.rvd.util;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Set;

import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;

public final class SoporteDocumentalMediaUtils {

    public static final String INDICADOR_ACTIVO = "1";
    public static final String INDICADOR_OBLIGATORIO = "1";
    public static final String HEADER_CONTENT_TYPE_OPTIONS = "X-Content-Type-Options";
    public static final String HEADER_NOSNIFF = "nosniff";
    public static final String REGEX_NOMBRE_FISICO_UUID_PREFIX = "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}\\.";

    private static final String EXT_PDF = "pdf";
    private static final String EXT_PNG = "png";
    private static final String EXT_JPG = "jpg";
    private static final String EXT_JPEG = "jpeg";

    private static final Set<String> EXTENSIONES_PERMITIDAS = Set.of(
            EXT_PDF,
            EXT_PNG,
            EXT_JPG,
            EXT_JPEG);

    private static final byte[] PNG_MAGIC_BYTES = new byte[] {
            (byte) 0x89, 0x50, 0x4E, 0x47,
            0x0D, 0x0A, 0x1A, 0x0A
    };

    private SoporteDocumentalMediaUtils() {
    }

    public static boolean isExtensionPermitida(String extension) {
        return extension != null
                && EXTENSIONES_PERMITIDAS.contains(extension.trim().toLowerCase(Locale.ROOT));
    }

    public static boolean isValidFileHeader(String extension, byte[] header) {
        if (extension == null || header == null) {
            return false;
        }
        return switch (extension.trim().toLowerCase(Locale.ROOT)) {
            case EXT_PDF -> header.length >= 5
                    && header[0] == '%'
                    && header[1] == 'P'
                    && header[2] == 'D'
                    && header[3] == 'F'
                    && header[4] == '-';
            case EXT_JPG, EXT_JPEG -> header.length >= 3
                    && header[0] == (byte) 0xFF
                    && header[1] == (byte) 0xD8
                    && header[2] == (byte) 0xFF;
            case EXT_PNG -> Arrays.equals(header, PNG_MAGIC_BYTES);
            default -> false;
        };
    }

    public static MediaType resolveMediaType(String extension) {
        if (extension == null) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
        return switch (extension.trim().toLowerCase(Locale.ROOT)) {
            case EXT_PDF -> MediaType.APPLICATION_PDF;
            case EXT_PNG -> MediaType.IMAGE_PNG;
            case EXT_JPG, EXT_JPEG -> MediaType.IMAGE_JPEG;
            default -> MediaType.APPLICATION_OCTET_STREAM;
        };
    }

    public static ResponseEntity<Resource> buildInlineResponse(
            CargaDocumentoArchivoDescargaDTO documento) {
        MediaType contentType = resolveMediaType(documento.extension());
        String nombreSeguro = documento.nombre().replaceAll("\\p{Cntrl}", "");
        ContentDisposition disposition = ContentDisposition.inline()
                .filename(nombreSeguro, StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .header(HEADER_CONTENT_TYPE_OPTIONS, HEADER_NOSNIFF)
                .contentType(contentType)
                .body(documento.resource());
    }
}
