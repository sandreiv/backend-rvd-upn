package co.edu.unipamplona.ciadti.rvd.config;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.ServletInitializer;
import co.edu.unipamplona.ciadti.rvd.config.security.SecurityAuthProperties;
import co.edu.unipamplona.ciadti.rvd.config.security.docente.DocenteSessionProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigurationStartupLogger {

    private static final String DEV_DOCENTE_HMAC_PLACEHOLDER = "rvd-docente-dev-hmac-secret-cambiar-32b";

    private final SecurityAuthProperties securityAuthProperties;
    private final DocenteSessionProperties docenteSessionProperties;

    @Value("${spring.datasource.url:}")
    private String datasourceUrl;

    @Value("${cors.allowed-origins:}")
    private String corsAllowedOrigins;

    @Value("${file.storage.root-path:}")
    private String storageRootPath;

    @Value("${logging.file.path:}")
    private String loggingFilePath;

    // Imprime un resumen seguro (sin contraseñas ni secretos) para confirmar en Tomcat qué configuración quedó activa.
    @EventListener(ApplicationReadyEvent.class)
    public void logEffectiveConfiguration() {
        log.info("[RVD-CONFIG] Configuración activa -> datasourceUrl='{}', securityAuthBaseUrl='{}', "
                        + "applicationId='{}', enforceFuncionalidad={}, corsAllowedOrigins='{}', "
                        + "storageRootPath='{}', loggingFilePath='{}'",
                sanitizeJdbcUrl(datasourceUrl),
                securityAuthProperties.baseUrl(),
                securityAuthProperties.applicationId(),
                securityAuthProperties.enforceFuncionalidad(),
                corsAllowedOrigins,
                storageRootPath,
                loggingFilePath);

        warnIfTomcatMissingExternalConfig();
    }

    private void warnIfTomcatMissingExternalConfig() {
        String catalinaBase = System.getProperty("catalina.base");
        if (!StringUtils.hasText(catalinaBase)) {
            return;
        }

        String catalinaHome = System.getProperty("catalina.home", catalinaBase);
        Path baseProps = ServletInitializer.resolveConfPath(catalinaBase);
        Path homeProps = ServletInitializer.resolveConfPath(catalinaHome);

        if (!Files.exists(baseProps) && !Files.exists(homeProps)) {
            log.warn("[RVD-CONFIG] Ejecutando en Tomcat sin archivo externo '{}' ni '{}'. "
                            + "Se están usando los valores por defecto empaquetados en application.yml.",
                    baseProps,
                    homeProps);
        }

        if (DEV_DOCENTE_HMAC_PLACEHOLDER.equals(docenteSessionProperties.hmacSecret())) {
            log.warn("[RVD-CONFIG] rvd.security.docente.hmac-secret conserva el valor de desarrollo. "
                            + "Defina un secreto propio en conf/rvd/rvd.properties.");
        }
    }

    private static String sanitizeJdbcUrl(String url) {
        if (!StringUtils.hasText(url)) {
            return "";
        }
        int queryIdx = url.indexOf('?');
        return queryIdx >= 0 ? url.substring(0, queryIdx) : url;
    }
}
