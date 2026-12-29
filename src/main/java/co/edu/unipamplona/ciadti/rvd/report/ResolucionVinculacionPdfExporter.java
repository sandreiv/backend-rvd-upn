package co.edu.unipamplona.ciadti.rvd.report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Locale;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Entities;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.openhtmltopdf.pdfboxout.PdfBoxRenderer;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;

import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.GenerarNormaPdfDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ResolucionVinculacionPdfExporter {

    private static final String TEMPLATE = "resoluciones/masivo-ocasional";
    private static final String HEADER_IMAGE = "templates/resoluciones/img/encabezado.png";

    private final SpringTemplateEngine templateEngine;

    @Value("${file.resolution-signature.path}")
    private String rutaFirmas;

    public byte[] export(GenerarNormaPdfDTO norma) {
        Context context = new Context(Locale.forLanguageTag("es-CO"));
        context.setVariable("norma", norma);
        context.setVariable("fmt", new ResolucionVinculacionPdfFormat());
        context.setVariable("headerImage", loadHeader());
        context.setVariable("firmaRectorImagen", loadFirmaRector(norma));
        String html = templateEngine.process(TEMPLATE, context);
        return renderPdf(toXhtml(html));
    }

    private String loadHeader() {
        try {
            byte[] bytes = new ClassPathResource(HEADER_IMAGE).getContentAsByteArray();
            return toDataUri(bytes, "image/png");
        } catch (IOException ex) {
            throw error("No fue posible cargar el encabezado de la resolución", ex);
        }
    }

    private String loadFirmaRector(GenerarNormaPdfDTO norma) {
        if (norma.firmas() == null || norma.firmas().isEmpty()) {
            return null;
        }
        String ruta = norma.firmas().get(0).rutaArchivo();
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        try {
            Path archivo = Path.of(rutaFirmas).resolve(Path.of(ruta).getFileName());

            String nombre = ruta.toLowerCase(Locale.ROOT);
            String mime = nombre.endsWith(".jpg") || nombre.endsWith(".jpeg")
                    ? "image/jpeg" : "image/png";
            return toDataUri(Files.readAllBytes(archivo), mime);
        } catch (IOException ex) {
            throw error("No fue posible cargar la firma del rector", ex);
        }
    }

    private String toDataUri(byte[] bytes, String mime) {
        return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
    }

    private String toXhtml(String html) {
        Document document = Jsoup.parse(html);
        document.outputSettings()
            .syntax(Document.OutputSettings.Syntax.xml)
            .escapeMode(Entities.EscapeMode.xhtml)
            .prettyPrint(false);
            
        if (document.selectFirst("html") != null) {
            document.selectFirst("html")
                .attr("xmlns", "http://www.w3.org/1999/xhtml");
        }
        return document.html();
    }

    private byte[] renderPdf(String xhtml) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
                PDDocument pdf = new PDDocument()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withHtmlContent(xhtml, null);
            builder.usePDDocument(pdf);
            try (PdfBoxRenderer renderer = builder.buildPdfRenderer()) {
                renderer.layout();
                renderer.createPDFWithoutClosing();
                for (PDPage page : pdf.getPages()) {
                    dibujarMarco(pdf, page);
                }
                pdf.save(out);
            }
            return out.toByteArray();
        } catch (Exception ex) {
            throw error("No fue posible generar el PDF de la resolución", ex);
        }
    }

    /** Borde redondeado, abierto en la parte superior para dar espacio al logo. */
    private void dibujarMarco(PDDocument pdf, PDPage page) throws IOException {
        float alto = page.getMediaBox().getHeight();
        float izq = mm(10.3f);
        float der = mm(205.7f);
        float sup = alto - mm(10);
        float inf = alto - mm(316);
        float r = mm(6);
        float c = r * 0.4477f; // distancia del punto de control a la esquina

        try (PDPageContentStream cs = new PDPageContentStream(
                pdf, page, PDPageContentStream.AppendMode.APPEND, true, true)) {
            cs.setLineWidth(mm(0.4f));
            cs.moveTo(mm(135), sup);
            cs.lineTo(der - r, sup);
            cs.curveTo(der - c, sup, der, sup - c, der, sup - r);
            cs.lineTo(der, inf + r);
            cs.curveTo(der, inf + c, der - c, inf, der - r, inf);
            cs.lineTo(izq + r, inf);
            cs.curveTo(izq + c, inf, izq, inf + c, izq, inf + r);
            cs.lineTo(izq, sup - r);
            cs.curveTo(izq, sup - c, izq + c, sup, izq + r, sup);
            cs.lineTo(mm(81), sup);
            cs.stroke();
        }
    }

    private float mm(float valor) {
        return valor * 72f / 25.4f;
    }

    private ApiException error(String mensaje, Exception ex) {
        log.error("ResolucionVinculacionPdfExporter ===> {}", mensaje, ex);
        return new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, mensaje);
    }
}
