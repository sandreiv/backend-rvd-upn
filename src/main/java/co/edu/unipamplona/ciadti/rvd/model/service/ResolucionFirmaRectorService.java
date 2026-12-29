package co.edu.unipamplona.ciadti.rvd.model.service;

import org.springframework.web.multipart.MultipartFile;

public interface ResolucionFirmaRectorService {

    String agregarFirmaArchivo(MultipartFile archivo);

    void eliminarFirmaArchivo(String rutaArchivo);
}
