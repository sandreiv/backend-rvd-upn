/**
 * Aplicación: rvd
 * Archivo: TransicionCargaServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 03/12/2026
 * Modificaciones:
 * 03/12/2026 - Creación inicial. Transición de estado de la carga por perfil.
 * 03/12/2026 - Liquidación de cátedra al salir de Registrado.
 * 04/12/2026 - Comentario opcional en ESCA_COMENTARIO al cambiar el estado.
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.config.security.docente.DocenteSecurity;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoSiguienteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.ProcesoPerfilEnum;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoSiguienteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadosRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PermisoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.EstadoDestinoProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.AlcanceTransicionCarga;
import co.edu.unipamplona.ciadti.rvd.model.service.ContratoCargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.UsuarioContextoService;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransicionCargaServiceImpl implements TransicionCargaService {

    private static final String ESTADO_PERFIL_ACTIVO = "1";
    private static final String INDICADOR_ES_PROCESO = "1";
    private static final String ORDEN_ESTADO_REGISTRADO = "1";

    private final CargaDocenteRepository cargaDocenteRepository;
    private final EstadoCargaRepository estadoCargaRepository;
    private final EstadoSiguienteRepository estadoSiguienteRepository;
    private final EstadosRepository estadosRepository;
    private final PerfilRepository perfilRepository;
    private final PermisoRepository permisoRepository;
    private final UsuarioContextoService usuarioContextoService;
    private final ContratoCargaService contratoCargaService;

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextStates(Long idEstado, String codigoPerfil) {
        if (idEstado == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El estado actual es obligatorio.");
        }
        if (!StringUtils.hasText(codigoPerfil)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El perfil es obligatorio.");
        }
        if (!estadosRepository.existsById(idEstado)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el estado.");
        }
        Long idPersona = requireIdPersona();
        return permisoRepository
                .findDestinosPermitidos(idEstado, codigoPerfil.trim(), idPersona, ESTADO_PERFIL_ACTIVO)
                .stream()
                .sorted(Comparator.comparingInt(TransicionCargaServiceImpl::ordenEstado))
                .map(estado -> new EstadoDTO(
                        estado.getId(),
                        estado.getNombre(),
                        estado.getDescripcion(),
                        estado.getTipo(),
                        estado.getOrden()))
                .toList();
    }

    @Override
    @Transactional
    public void changeLoadState(
            CambioEstadoCargaFormularioDTO dto,
            String codigoPerfil,
            AlcanceTransicionCarga alcance) {

        changeLoadStateInternal(
                dto,
                codigoPerfil,
                alcance,
                false);
    }

    @Override
    @Transactional
    public void changePublicLoadState(
            CambioEstadoCargaFormularioDTO dto,
            AlcanceTransicionCarga alcance) {

        changeLoadStateInternal(
                dto,
                ProcesoPerfilEnum.CARGUE_DOCUMENTOS_ACEPTACION_PT.getCodigo(),
                alcance,
                true);
    }

    private void changeLoadStateInternal(
            CambioEstadoCargaFormularioDTO dto,
            String codigoPerfil,
            AlcanceTransicionCarga alcance,
            boolean docentePublico) {
        if (dto == null || dto.idCargaDocente() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (dto.idEstado() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El estado actual es obligatorio.");
        }
        if (dto.idEstadoDestino() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El estado destino es obligatorio.");
        }
        if (!StringUtils.hasText(codigoPerfil)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El perfil es obligatorio.");
        }

        Long idPersona = docentePublico
                ? DocenteSecurity.requireIdPersonaGeneral()
                : requireIdPersona();

        String perfil = codigoPerfil.trim();

        CargaDocenteEntity carga = cargaDocenteRepository.findByIdForUpdate(dto.idCargaDocente())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente."));

        if (docentePublico
                && !idPersona.equals(carga.getIdPersonaGeneral())) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la contratación seleccionada.");
        }

        Long idEstadoActual = carga.getIdEstado();

        if (idEstadoActual == null) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "La carga no tiene un estado actual.");
        }

        if (!idEstadoActual.equals(dto.idEstado())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El estado enviado no coincide con el estado actual de la carga.");
        }

        EstadosEntity estadoActual = estadosRepository.findById(idEstadoActual)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el estado."));
        if (alcance != null) {
            alcance.validar(carga, estadoActual, idPersona);
        }

        if (dto.idEstadoDestino().equals(idEstadoActual)) {
            throw new ApiException(HttpStatus.CONFLICT, "La carga ya está en ese estado.");
        }
        if (!estadosRepository.existsById(dto.idEstadoDestino())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el estado destino.");
        }

        EstadoSiguienteEntity salida = estadoSiguienteRepository
                .findAllByIdEstadoOrigen(idEstadoActual)
                .stream()
                .filter(item -> dto.idEstadoDestino().equals(item.getIdEstadoDestino()))
                .findFirst()
                .orElseThrow(() -> new ApiException(
                        HttpStatus.CONFLICT,
                        "El estado actual no permite pasar al estado indicado."));

        PerfilEntity perfilTransicion = docentePublico
                ? perfilRepository.findByProcesoAndEsProceso(perfil, INDICADOR_ES_PROCESO)
                        .orElseThrow(() -> {
                            log.warn(
                                    "changeLoadState ===> No existe un perfil de proceso configurado para {}.",
                                    perfil);
                            return new ApiException(
                                    HttpStatus.CONFLICT,
                                    "El proceso de contratación docente no se encuentra habilitado en este momento.");
                        })
                : perfilRepository.findByCodigoIgnoreCase(perfil)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe el perfil con código " + perfil + "."));
        boolean perfilAsignado;

        try {

            if (docentePublico) {
                perfilAsignado = true;
            } else {

                Set<Long> perfilesPersona =
                        usuarioContextoService.idsPerfilesActuales();

                perfilAsignado =
                        perfilesPersona.contains(
                                perfilTransicion.getId());
            }

        } catch (IllegalStateException ex) {

            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    ex.getMessage());
        }

        if (!perfilAsignado
                || salida.getId() == null
                || !permisoRepository.existsByIdPerfilAndIdEstadoSiguiente(
                        perfilTransicion.getId(),
                        salida.getId())) {

            String nombreEtiqueta = StringUtils.hasText(perfilTransicion.getNombre())
                    ? perfilTransicion.getNombre()
                    : etiquetaPerfil(perfil);
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El perfil " + nombreEtiqueta
                            + " no permite pasar al estado indicado.");
        }

        // Cátedra se liquida aquí, antes de escribir el estado. Salir de Registrado congela
        // las actividades, y el cálculo usa su suma de horas. Salario no entra en este método.
        // Si faltan horas o el valor hora, la transición no se guarda.
        if (esRegistrado(estadoActual)) {
            contratoCargaService.liquidarCatedra(carga);
        }

        Date ahora = new Date();
        EstadoCargaEntity historial = new EstadoCargaEntity();
        historial.setIdCargaDocente(carga.getId());
        historial.setIdEstadoAnterior(idEstadoActual);
        historial.setIdEstadoNuevo(dto.idEstadoDestino());
        historial.setIdPersonaGeneral(idPersona);
        // Opcional. Vacío queda nulo y no aparece en el resumen del decano.
        historial.setComentario(comentario(dto.comentario()));
        historial.setFecha(ahora);
        historial.setRegistradoPor(
                docentePublico
                        ? RegistradoPorUtils.valueDocente(Accion.INSERT)
                        : RegistradoPorUtils.value(Accion.INSERT)
        );
        historial.setFechaCambio(ahora);
        estadoCargaRepository.save(historial);

        carga.setIdEstado(dto.idEstadoDestino());
        carga.setRegistradoPor(
                docentePublico
                        ? RegistradoPorUtils.valueDocente(Accion.UPDATE)
                        : RegistradoPorUtils.value(Accion.UPDATE)
        );
        carga.setFechaCambio(ahora);
        cargaDocenteRepository.save(carga);
        log.info(
                "changeLoadState ===> Estado de la carga actualizado. idCargaDocente={}, idEstadoDestino={}, perfil={}",
                carga.getId(),
                dto.idEstadoDestino(),
                perfil);
    }

    private Long requireIdPersona() {
        try {
            return SecurityUtils.requireIdPersona();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
    }

    private static String comentario(String valor) {
        if (!StringUtils.hasText(valor)) {
            return null;
        }
        return valor.trim();
    }

    private static boolean esRegistrado(EstadosEntity estado) {
        return estado.getOrden() != null && ORDEN_ESTADO_REGISTRADO.equals(estado.getOrden().trim());
    }

    private static String etiquetaPerfil(String nombrePerfil) {
        String limpio = nombrePerfil.trim().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(limpio.charAt(0)) + limpio.substring(1);
    }

    private static int ordenEstado(EstadoDestinoProjection estado) {
        if (estado.getOrden() == null || estado.getOrden().isBlank()) {
            return Integer.MAX_VALUE;
        }
        try {
            return Integer.parseInt(estado.getOrden().trim());
        } catch (NumberFormatException ex) {
            return Integer.MAX_VALUE;
        }
    }
}
