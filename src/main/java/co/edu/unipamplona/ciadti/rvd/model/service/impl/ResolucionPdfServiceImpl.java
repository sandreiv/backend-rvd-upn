/**
 * Aplicación: rvd
 * Archivo: ResolucionPdfServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 30/12/2026
 * Modificaciones:
 * 30/12/2026 - Andrés Hernández - Creación inicial
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.FileDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GenerarNormaPdfDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.DocumentoContratoCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.service.ResolucionPdfService;
import co.edu.unipamplona.ciadti.rvd.report.ResolucionVinculacionPdfExporter;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResolucionPdfServiceImpl implements ResolucionPdfService {
    
    private final ObjectMapper objectMapper;
    private final ResolucionVinculacionPdfExporter resolucionVinculacionPdfExporter;

    private record GrupoFechasKey(
        LocalDate fechaInicio,
        LocalDate fechaFin
    ) {}

    @Override
    @Transactional
    public FileDTO generateNormPdf(List<DocumentoContratoCargaDocenteEntity> documentos, String nombrePlantilla) {
        GenerarNormaPdfDTO datosPdf = construirDatosPdf(documentos);

        FileDTO pdf = resolucionVinculacionPdfExporter.export(datosPdf, nombrePlantilla);

        String fileName = "Resolucion-" + datosPdf.numeroNorma() + ".pdf";

        return new FileDTO(fileName, pdf.path(), pdf.content());
    }

    private GenerarNormaPdfDTO construirDatosPdf(List<DocumentoContratoCargaDocenteEntity> documentos) {
        Map<GrupoFechasKey, List<GenerarNormaPdfDTO.DocenteVinculadoDTO>> grupos = new LinkedHashMap<>();

        JsonNode resolucionBase = null;
        JsonNode plantillaBase = null;

        for (DocumentoContratoCargaDocenteEntity documento : documentos) {
            JsonNode raiz = leerDataResolucion(documento.getData());

            JsonNode resolucion = raiz.path("resolucion");
            JsonNode plantilla = raiz.path("plantilla");

            if (resolucionBase == null) {
                resolucionBase = resolucion;
                plantillaBase = plantilla;
            }

            LocalDate fechaInicio = fecha(plantilla, "fechaInicio");
            LocalDate fechaFin = fecha(plantilla, "fechaFin");

            if (fechaInicio == null || fechaFin == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Un docente no tiene fechas de vinculación válidas.");
            }

            GrupoFechasKey clave = new GrupoFechasKey(fechaInicio, fechaFin);

            grupos.computeIfAbsent(clave, ignored -> new ArrayList<>())
                .add(construirDocentePdf(plantilla.path("datosAcademicos")));
        }

        if (resolucionBase == null || plantillaBase == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No fue posible construir la información de la resolución.");
        }

        List<GenerarNormaPdfDTO.GrupoVinculacionFechasDTO> fechas = grupos.entrySet()
            .stream()
            .map(entry -> new GenerarNormaPdfDTO.GrupoVinculacionFechasDTO(
                entry.getKey().fechaInicio(),
                entry.getKey().fechaFin(),
                entry.getValue()
            ))
            .toList();

        return new GenerarNormaPdfDTO(
            plantillaBase.path("anioVigencia").asInt(),
            texto(plantillaBase, "tipoVinculacion"),
            fecha(plantillaBase, "fechaRectoral"),
            texto(plantillaBase, "numeroRectoral"),
            texto(plantillaBase, "adicionalRectoral"),
            fecha(plantillaBase, "fechaNegociaciones"),
            fecha(plantillaBase, "fechaVinculoInvestigadores"),
            texto(plantillaBase, "numeroVinculoInvestigadores"),
            fecha(plantillaBase, "fechaVinculacionInvestigadores"),
            fecha(plantillaBase, "fechaCiarp"),
            texto(plantillaBase, "numeroCiarp"),
            fecha(plantillaBase, "fechaCdp"),
            texto(plantillaBase, "numeroCdp"),
            texto(resolucionBase, "numero"),
            fecha(resolucionBase, "fechaExpedicion"),
            construirFirmantesPdf(plantillaBase.path("firmas")),
            fechas
        );
    }

    private JsonNode leerDataResolucion(String data) {
        try {
            if (!StringUtils.hasText(data)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El documento de contrato no contiene información JSON.");
            }

            JsonNode raiz = objectMapper.readTree(data);

            if (raiz == null
                || !raiz.isObject()
                || !raiz.path("resolucion").isObject()
                || !raiz.path("plantilla").isObject()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "La información del documento no tiene una estructura válida.");
            }

            return raiz;

        } catch (JsonProcessingException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No fue posible leer la información del documento.");
        }
    }

    private GenerarNormaPdfDTO.DocenteVinculadoDTO construirDocentePdf(JsonNode datos) {
        if (!datos.isObject()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se encontró información académica válida para un docente.");
        }

        List<GenerarNormaPdfDTO.CentroCostoVinculacionDTO> centros = new ArrayList<>();

        JsonNode centrosNode = datos.path("centrosCosto");

        if (centrosNode.isArray()) {
            for (JsonNode centro : centrosNode) {
                centros.add(
                    new GenerarNormaPdfDTO.CentroCostoVinculacionDTO(
                        texto(centro, "codigo"),
                        decimal(centro.path("horas"))
                    )
                );
            }
        }

        return new GenerarNormaPdfDTO.DocenteVinculadoDTO(
            texto(datos, "documento"),
            texto(datos, "nombreCompleto"),
            texto(datos, "facultad"),
            texto(datos, "departamento"),
            texto(datos, "categoria"),
            centros,
            decimal(datos.path("totalHorasCentrosCosto"))
        );
    }

    private List<GenerarNormaPdfDTO.FirmanteResolucionDTO> construirFirmantesPdf(JsonNode firmas) {
        if (!firmas.isArray()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se encontró una lista válida de firmantes para la resolución.");
        }

        List<GenerarNormaPdfDTO.FirmanteResolucionDTO> resultado = new ArrayList<>();

        for (JsonNode firma : firmas) {
            resultado.add(
                new GenerarNormaPdfDTO.FirmanteResolucionDTO(
                    texto(firma, "rol"),
                    texto(firma, "nombre"),
                    texto(firma, "funcion"),
                    texto(firma, "ruta")
                )
            );
        }

        if (resultado.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La resolución debe tener al menos un firmante.");
        }

        return resultado;
    }

    private String texto(JsonNode nodo, String propiedad) {
        JsonNode valor = nodo.path(propiedad);

        return valor.isMissingNode() || valor.isNull()
            ? null
            : valor.asText();
    }

    private LocalDate fecha(JsonNode nodo, String propiedad) {
        String valor = texto(nodo, propiedad);

        return StringUtils.hasText(valor)
            ? LocalDate.parse(valor)
            : null;
    }

    private BigDecimal decimal(JsonNode nodo) {
        if (nodo == null || nodo.isNull() || nodo.isMissingNode()) {
            return BigDecimal.ZERO;
        }

        try {
            return nodo.isNumber()
                ? nodo.decimalValue()
                : new BigDecimal(nodo.asText());
        } catch (NumberFormatException ex) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Se encontró un valor numérico inválido en los datos de la resolución."
            );
        }
    }
}
