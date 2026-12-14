package co.edu.unipamplona.ciadti.rvd;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

@Slf4j
public class ServletInitializer extends SpringBootServletInitializer {

    public static final String CONF_DIR = "conf";
    public static final String APP_CONF_SUBDIR = "rvd";
    public static final String CONF_FILENAME = "rvd.properties";

    public static Path resolveConfPath(String catalinaRoot) {
        return Paths.get(catalinaRoot, CONF_DIR, APP_CONF_SUBDIR, CONF_FILENAME);
    }

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        String catalinaBase = System.getProperty("catalina.base", ".");
        String catalinaHome = System.getProperty("catalina.home", ".");
        Path baseProps = resolveConfPath(catalinaBase);
        Path homeProps = resolveConfPath(catalinaHome);

        log.info("[RVD-INIT] Iniciando despliegue WAR en Tomcat. catalina.base='{}', catalina.home='{}'", catalinaBase, catalinaHome);
        log.info("[RVD-INIT] Archivo conf en catalina.base ('{}') existe: {}", baseProps, Files.exists(baseProps));
        if (!catalinaBase.equals(catalinaHome)) {
            log.info("[RVD-INIT] Archivo conf en catalina.home ('{}') existe: {}", homeProps, Files.exists(homeProps));
        }

        return application.sources(RvdApplication.class);
    }

}
