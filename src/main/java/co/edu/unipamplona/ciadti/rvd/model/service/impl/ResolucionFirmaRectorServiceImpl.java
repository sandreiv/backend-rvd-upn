package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.Locale;
import java.util.UUID;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.service.ResolucionFirmaRectorService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class ResolucionFirmaRectorServiceImpl implements ResolucionFirmaRectorService {

    private static final String RUTA_RELATIVA = "archivos/resoluciones/firma-rector";

    private static final long TAMANO_MAXIMO = 1 * 1024 * 1024;

    private static final int DIMENSION_MAXIMA = 2000;

    private static final long PIXELES_MAXIMOS = 2_000_000L;

    private final Path directorioFirmas;

    public ResolucionFirmaRectorServiceImpl(@Value("${file.resolution-signature.path}") String rutaAlmacenamiento) {
        this.directorioFirmas = Path.of(rutaAlmacenamiento)
            .toAbsolutePath()
            .normalize();
    }

    @Override
    public String agregarFirmaArchivo(MultipartFile archivo) {

        validarArchivo(archivo);

        String extension = validarContenidoImagen(archivo);

        Path destino = null;
        Path directorioReal = null;

        try {
            directorioReal = resolverDirectorioSeguro(true);

            String nombreArchivo = UUID.randomUUID() + "." + extension;

            destino = directorioReal.resolve(nombreArchivo).normalize();

            validarRutaDentroDelDirectorio(directorioReal, destino);

            try (InputStream inputStream = archivo.getInputStream()) {
                Files.copy(inputStream, destino);
            }

            String rutaArchivo = RUTA_RELATIVA + "/" + nombreArchivo;

            log.info("agregarFirmaArchivo ===> Firma almacenada. rutaArchivo={}", rutaArchivo);

            return rutaArchivo;
        } catch (IOException ex) {
            log.error("No fue posible almacenar el archivo de firma", ex);

            cleanupCreatedFile(destino, directorioReal);

            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No fue posible almacenar la imagen de la firma");
        }
    }

    @Override
    public void eliminarFirmaArchivo(String rutaArchivo) {
        if (rutaArchivo == null || rutaArchivo.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La ruta del archivo de firma es obligatoria");
        }

        String prefijo = RUTA_RELATIVA + "/";

        if (!rutaArchivo.startsWith(prefijo)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La ruta del archivo de firma no es válida");
        }

        String nombreArchivo = rutaArchivo.substring(prefijo.length());

        if (!nombreArchivo.matches(
                "(?i)^[0-9a-f]{8}-"
                    + "[0-9a-f]{4}-"
                    + "[0-9a-f]{4}-"
                    + "[0-9a-f]{4}-"
                    + "[0-9a-f]{12}"
                    + "\\.(png|jpg|jpeg)$"
        )) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador del archivo de firma no es válido");
        }

        try {
            Path directorioReal = resolverDirectorioSeguro(false);
            
            if (directorioReal == null) {
                return;
            }

            Path archivo = directorioReal.resolve(nombreArchivo).normalize();

            if (!Files.exists(archivo, LinkOption.NOFOLLOW_LINKS)) {
                log.warn("eliminarFirmaArchivo ===> El archivo de firma no existe. rutaArchivo={}", rutaArchivo);
                return;
            }

            validarArchivoFisico(directorioReal, archivo);

            Files.deleteIfExists(archivo);

            log.info("eliminarFirmaArchivo ===> Firma eliminada. rutaArchivo={}", rutaArchivo);
        } catch (IOException ex) {
            log.error("No fue posible eliminar el archivo de firma: {}", rutaArchivo, ex);

            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "No fue posible eliminar la imagen de la firma");
        }
    }

    private void validarArchivo(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Debe seleccionar una imagen de firma");
        }

        if (archivo.getSize() > TAMANO_MAXIMO) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La imagen de firma no puede superar 1 MB");
        }
    }

    /**
     * Verifica el formato real de la imagen utilizando un ImageReader.
     * No se confía en la extensión ni en el Content-Type del cliente.
     */
    private String validarContenidoImagen(MultipartFile archivo) {
        try (InputStream inputStream = archivo.getInputStream();
                ImageInputStream imageInput = ImageIO.createImageInputStream(inputStream)) {

            if (imageInput == null) {
                throw new ApiException( HttpStatus.BAD_REQUEST, "El archivo seleccionado no es una imagen válida");
            }

            Iterator<ImageReader> readers = ImageIO.getImageReaders(imageInput);

            if (!readers.hasNext()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El formato de la imagen no es compatible");
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(imageInput, true, true);

                String formato = reader.getFormatName().toLowerCase(Locale.ROOT);

                String extension = switch (formato) {
                    case "png" -> "png";
                    case "jpeg", "jpg" -> "jpg";
                    default -> null;
                };

                if (extension == null) {
                    throw new ApiException(HttpStatus.BAD_REQUEST, "Solo se permiten imágenes PNG y JPG");
                }

                int ancho = reader.getWidth(0);
                int alto = reader.getHeight(0);

                if (ancho <= 0
                    || alto <= 0
                    || ancho > DIMENSION_MAXIMA
                    || alto > DIMENSION_MAXIMA
                    || (long) ancho * alto > PIXELES_MAXIMOS) {

                    throw new ApiException(HttpStatus.BAD_REQUEST, "Las dimensiones de la imagen no son válidas");
                }

                return extension;

            } finally {
                reader.dispose();
            }

        } catch (IOException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No fue posible leer la imagen seleccionada");
        }
    }

    private void validarComponentesSinEnlaces(Path ruta) {
        Path absoluta = ruta.toAbsolutePath().normalize();

        Path recorrido = absoluta.getRoot();

        for (Path segmento : absoluta) {
            recorrido = recorrido.resolve(segmento);

            if (Files.isSymbolicLink(recorrido)) {
                throw new ApiException(HttpStatus.FORBIDDEN, "La ruta contiene un enlace simbólico no autorizado");
            }
        }
    }

    private void validarRutaDentroDelDirectorio(Path directorioReal, Path archivo) {
        Path root = directorioReal.toAbsolutePath().normalize();

        Path file = archivo.toAbsolutePath().normalize();

        if (!file.startsWith(root) || file.equals(root) || !root.equals(file.getParent())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La ruta del archivo de firma no está autorizada");
        }
    }

    private void cleanupCreatedFile(Path archivo, Path directorioReal) {
        if (archivo == null || directorioReal == null) {
            return;
        }

        try {
            if (!Files.exists(archivo, LinkOption.NOFOLLOW_LINKS)) {
                return;
            }

            validarArchivoFisico(directorioReal, archivo);

            Files.deleteIfExists(archivo);

        } catch (IOException | RuntimeException ex) {
            log.warn(
                "cleanupCreatedFile ===> "
                        + "No fue posible limpiar el archivo de firma: {}",
                archivo,
                ex
            );
        }
    }

    private Path resolverDirectorioSeguro(boolean crear) throws IOException {
        validarComponentesSinEnlaces(directorioFirmas);

        if (crear) {
            Files.createDirectories(directorioFirmas);
        }

        if (!Files.exists(directorioFirmas, LinkOption.NOFOLLOW_LINKS)) {
            return null;
        }

        validarComponentesSinEnlaces(directorioFirmas);

        Path directorioReal = directorioFirmas.toRealPath();

        if (!Files.isDirectory(directorioReal, LinkOption.NOFOLLOW_LINKS)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "El directorio de almacenamiento no es válido");
        }

        return directorioReal;
    }

    private void validarArchivoFisico(Path directorioReal, Path archivo) throws IOException {
        validarRutaDentroDelDirectorio(directorioReal, archivo);

        if (Files.isSymbolicLink(archivo)
            || !Files.isRegularFile(archivo, LinkOption.NOFOLLOW_LINKS)) {

            throw new ApiException(HttpStatus.FORBIDDEN, "El archivo de firma no es un archivo regular autorizado");
        }

        if (!archivo.toRealPath().startsWith(directorioReal)) {
            throw new ApiException(HttpStatus.FORBIDDEN,"El archivo de firma está fuera del directorio autorizado");
        }
    }
}