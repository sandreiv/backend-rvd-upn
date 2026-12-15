/**
 * Aplicación: rvd
 * Archivo: AuthenticationController.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.auth
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 04/08/2026
 * Modificaciones:
 * 04/08/2026 - Sebastian Jaimes - Bootstrap SSO Vortal → SecurityAuth → RVD
 */
package co.edu.unipamplona.ciadti.rvd.auth;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import co.edu.unipamplona.ciadti.rvd.config.security.AuthUserDetails;
import co.edu.unipamplona.ciadti.rvd.config.security.SecurityAuthProperties;
import co.edu.unipamplona.ciadti.rvd.config.security.permissions.SecurityAuthPermissionsService;
import co.edu.unipamplona.ciadti.rvd.model.dto.JwtAuthResponseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.SecurityAuthBootstrapRequestDTO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private static final String BEARER_PREFIX = "Bearer ";

    private final SecurityAuthBootstrapService securityAuthBootstrapService;
    private final SecurityAuthPermissionsService securityAuthPermissionsService;
    private final SecurityAuthProperties securityAuthProperties;

    @Operation(
            summary = "Bootstrap SSO desde Vortal/SecurityAuth",
            description = "Valida el accessToken RS256 de SecurityAuth "
                    + "y devuelve la sesión RVD. Sin login local.")
    @PostMapping("/bootstrap")
    public ResponseEntity<JwtAuthResponseDTO> bootstrap(@Valid @RequestBody SecurityAuthBootstrapRequestDTO body) {
        return ResponseEntity.ok(securityAuthBootstrapService.validateAndBuildResponse(body));
    }

    @Operation(
            summary = "Árbol de funcionalidades del menú",
            description = "Consulta el árbol de roles en SecurityAuth desde el backend "
                    + "para el usuario autenticado.")
    @GetMapping("/arbol-roles")
    public ResponseEntity<JsonNode> obtenerArbolRoles(Authentication authentication, @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorizationHeader) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthUserDetails user)) {
            return ResponseEntity.ok(JsonNodeFactory.instance.arrayNode());
        }

        String accessToken = resolveAccessToken(authentication, authorizationHeader);
        if (!StringUtils.hasText(accessToken)) {
            log.warn("No se pudo extraer el Bearer token para consultar el árbol de menú de usuario={}", user.getUsername());
            return ResponseEntity.ok(JsonNodeFactory.instance.arrayNode());
        }

        JsonNode arbol = securityAuthPermissionsService.obtenerArbolRoles(
                securityAuthProperties.applicationId(),
                user.getRoles(),
                accessToken);
        return ResponseEntity.ok(arbol);
    }

    private static String resolveAccessToken(Authentication authentication, String authorizationHeader) {
        if (authentication.getCredentials() instanceof Jwt jwt) {
            return jwt.getTokenValue();
        }
        if (StringUtils.hasText(authorizationHeader) && authorizationHeader.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())) {
            return authorizationHeader.substring(BEARER_PREFIX.length()).trim();
        }
        return null;
    }
}
