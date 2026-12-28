/**
 * Aplicación: rvd
 * Archivo: CargaServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 10/06/2026
 * Modificaciones:
 * 10/06/2026 - Sebastian Jaimes - Creación inicial
 * 05/11/2026 - Forma de pago desde RVDIES.TIPOVINCULACION.TIVI_FORMAPAGO.
 * 05/11/2026 - Búsqueda de docente con valor del punto y asignación salarial.
 * 06/11/2026 - Búsqueda de docente de carrera vigente en trabajador labor.
 * 06/11/2026 - Alta de carga docente.
 * 09/11/2026 - Listado de docentes por tipo de vinculación de la convocatoria.
 * 09/11/2026 - Árbol de tipos de actividad desde RVDIES.TIPOACTIVIDADES.
 * 09/11/2026 - Restricciones de actividad por tipo de vinculación.
 * 11/11/2026 - Programas por unidad, coordinación y periodo con restricción de director.
 * 11/11/2026 - Pensum por programa y materias del pensum.
 * 11/11/2026 - Grupos de la materia en el periodo de la convocatoria y sus extensiones.
 * 12/11/2026 - Componentes de una materia electiva.
 * 12/11/2026 - Alta de detalles de actividad de la carga docente.
 * 12/11/2026 - Listado de detalle de carga docente.
 * 17/11/2026 - Indicativo de docente titular en DECD_DATA.
 * 17/11/2026 - Materias de la carga con programa y centro de costo.
 * 17/11/2026 - Borrado de los detalles de una carga docente.
 * 17/11/2026 - Proyectos de la persona de la carga docente.
 * 19/11/2026 - Centros de costo de la coordinación y de sus programas.
 * 19/11/2026 - Listado de todos los centros de costo.
 * 26/11/2026 - Totales de la coordinación en una convocatoria.
 * 26/11/2026 - Horas de la carga en árbol padre-hijo.
 * 30/11/2026 - Historial inicial en RVDIES.ESTADOCARGA al registrar la carga.
 * 30/11/2026 - Cambio de estado de la carga según RVDIES.ESTADOSIGUIENTE.
 * 30/11/2026 - El destino se calcula desde el estado actual enviado.
 * 30/11/2026 - El destino lo elige el front entre los estados siguientes.
 * 01/12/2026 - Los estados siguientes se agrupan por el perfil del estado actual.
 * 01/12/2026 - Las salidas se filtran con RVDIES.PERMISOS por perfil.
 * 02/12/2026 - Tipos de vinculación con docentes anidados por convocatoria.
 * 02/12/2026 - El cambio de estado exige un perfil RVD de la persona con permiso.
 * 02/12/2026 - El listado de estados siguientes no filtra por el perfil de la persona.
 * 02/12/2026 - La funcionalidad de carga usa el perfil Director en estados siguientes y cambio.
 * 03/12/2026 - Los estados siguientes salen de una consulta por perfil y persona en sesión.
 * 03/12/2026 - La transición de estado delega en el servicio compartido por perfil.
 * 07/12/2026 - Herencia de docentes de once meses al abrir la coordinación en el segundo periodo.
 * 09/12/2026 - Andrés Hernández - Comprobación de horas mínimas al aprobar la precarga de un docente
 * 10/12/2026 - Andrés Hernández - Validación única de categoría catedrático o escalafón para la carga docente
 * 17/12/2026 - Código de materia y materia banco como texto, igual que ACADEMICO.MATERIA.
 * 20/12/2026 - Tipos con docentes filtrados por coordinación.
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.time.ZoneId;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.config.security.AuthUserDetails;
import co.edu.unipamplona.ciadti.rvd.config.security.SecurityUtils;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.mapper.BusquedaDocenteMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DocenteCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.GrupoCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.HorarioClaseMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.MateriaComponenteBancoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.MateriaPensumMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.MateriaProgramaCargaMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.PersonaProyectoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.PensumListadoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.ProgramaListadoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.RestriccionActividadListadoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.CentroCostoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionCentrosCostoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.CoordinacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.DetalleCargaDocenteMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoActividadListadoMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.TipoVinculacionMapper;
import co.edu.unipamplona.ciadti.rvd.mapper.PublicHiringRecordMapper;
import co.edu.unipamplona.ciadti.rvd.model.dto.BusquedaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocenteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleMateriaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DistribucionActividadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionCentrosCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GrupoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.HorarioClaseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaComponenteBancoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaProgramaCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PensumDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PensumListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalHorasCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValidacionHorarioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorPuntosCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorPuntosPrecargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicHiringRecordDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicBasicInformationDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicActivitiesDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentCategoryDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoAdjuntoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocumentoEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoDocumentoContratacionEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PersonaNaturalGeneralEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.ConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.CoordinacionesEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.DetalleCargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EscalafonEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadoCargaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.EstadosEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosCategoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosVigenciaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoActividadesEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PerfilEstadoEntity;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocumentoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoDocumentoContratacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.BancoMateriasRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CategoriaCatedraticoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CategoriaEscalafonRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CentroCostoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ClaseSemanalRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.CoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EscalafonRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadoCargaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.EstadosRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.GrupoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.MateriaComponenteBancoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.MateriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PensumRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaProyectoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PeriodoUniversidadRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaCoordinacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PersonaGeneralRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.ProgramaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosCategoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosVigenciaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.RestriccionActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoActividadesRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PerfilEstadoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PermisoRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PublicHiringRecordProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.EstadoDestinoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CargaActivaConvocatoriaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.CoordinacionPersonaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaDocenteCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DetalleCargaHorarioResumenProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PensumListadoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.PersonaProyectoCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TitularGrupoProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TipoActividadArbolProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.TotalCargaProjection;
import co.edu.unipamplona.ciadti.rvd.model.repository.projection.DocentePreasignacionProjection;
import co.edu.unipamplona.ciadti.rvd.model.service.CargaService;
import co.edu.unipamplona.ciadti.rvd.model.service.TransicionCargaService;
import co.edu.unipamplona.ciadti.rvd.util.BigDecimalUtils;
import co.edu.unipamplona.ciadti.rvd.util.FechasConvocatoriaCalculator;
import co.edu.unipamplona.ciadti.rvd.util.NormalizarParametros;
import co.edu.unipamplona.ciadti.rvd.util.ParseUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils;
import co.edu.unipamplona.ciadti.rvd.util.RegistradoPorUtils.Accion;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class CargaServiceImpl implements CargaService {

    private static final String ORDEN_ESTADO_INICIAL = "1";
    private static final String PERFIL_FUNCIONALIDAD_CARGA = "DIRECTOR";
    private static final String PERFIL_FUNCIONALIDAD_PUBLICA = "DOCENTE";
    private static final String ESTADO_PERFIL_PUBLICO_ACTIVO = "1";
    private static final String INDICADOR_ONCE_MESES = "1";
    private static final String TIPO_DOCENTE = "tipoDocente";
    private static final String TITULAR = "TITULAR";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final String CDOC_RELATIVE_ROOT = "archivos/cdoc";
    
    @Value("${file.cdoc.path}")
    private String cdocStoragePath;

    @Value("${file.cdoc.max-size-bytes}")
    private long cdocMaxSizeBytes;

    private final VerificacionCargaHelper verificacionCargaHelper;
    private final TipoDocumentoContratacionRepository tipoDocumentoContratacionRepository;
    private final CargaDocumentoRepository cargaDocumentoRepository;
    private final DocumentosContratacionHelper documentosContratacionHelper;

    private final CoordinacionRepository coordinacionRepository;
    private final ConvocatoriaRepository convocatoriaRepository;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final TipoVinculacionRepository tipoVinculacionRepository;
    private final CoordinacionMapper coordinacionMapper;
    private final TipoVinculacionMapper tipoVinculacionMapper;
    private final BusquedaDocenteMapper busquedaDocenteMapper;
    private final DocenteCargaMapper docenteCargaMapper;
    private final PersonaGeneralRepository personaGeneralRepository;
    private final PuntosVigenciaRepository puntosVigenciaRepository;
    private final PuntosCategoriaRepository puntosCategoriaRepository;
    private final EscalafonRepository escalafonRepository;
    private final CargaDocenteRepository cargaDocenteRepository;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final EstadoCargaRepository estadoCargaRepository;
    private final EstadosRepository estadosRepository;
    private final PerfilRepository perfilRepository;
    private final PerfilEstadoRepository perfilEstadoRepository;
    private final PermisoRepository permisoRepository;
    private final PublicHiringRecordMapper publicHiringRecordMapper;
    private final TransicionCargaService transicionCargaService;
    private final CategoriaCatedraticoRepository categoriaCatedraticoRepository;
    private final CategoriaEscalafonRepository categoriaEscalafonRepository;
    private final TipoActividadesRepository tipoActividadesRepository;
    private final TipoActividadListadoMapper tipoActividadListadoMapper;
    private final RestriccionActividadesRepository restriccionActividadesRepository;
    private final RestriccionActividadListadoMapper restriccionActividadListadoMapper;
    private final ProgramaRepository programaRepository;
    private final ProgramaListadoMapper programaListadoMapper;
    private final PeriodoUniversidadRepository periodoUniversidadRepository;
    private final PersonaCoordinacionRepository personaCoordinacionRepository;
    private final PensumRepository pensumRepository;
    private final PensumListadoMapper pensumListadoMapper;
    private final MateriaRepository materiaRepository;
    private final MateriaPensumMapper materiaPensumMapper;
    private final GrupoRepository grupoRepository;
    private final GrupoCargaMapper grupoCargaMapper;
    private final ClaseSemanalRepository claseSemanalRepository;
    private final HorarioClaseMapper horarioClaseMapper;
    private final ValidadorHorarioCargaService validadorHorarioCargaService;
    private final BancoMateriasRepository bancoMateriasRepository;
    private final MateriaComponenteBancoRepository materiaComponenteBancoRepository;
    private final MateriaComponenteBancoMapper materiaComponenteBancoMapper;
    private final DetalleCargaDocenteMapper detalleCargaDocenteMapper;
    private final MateriaProgramaCargaMapper materiaProgramaCargaMapper;
    private final PersonaProyectoRepository personaProyectoRepository;
    private final PersonaProyectoMapper personaProyectoMapper;
    private final CentroCostoRepository centroCostoRepository;
    private final CoordinacionCentrosCostoMapper coordinacionCentrosCostoMapper;
    private final CentroCostoMapper centroCostoMapper;
    private final HorasActividadArbolBuilder horasActividadArbolBuilder;

    @Override
    @Transactional(readOnly = true)
    public List<CoordinacionDTO> findCoordinationsByPerson(Long idConvocatoria, Long idPeriodoUniversidad) {
        if (idPeriodoUniversidad == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El periodo universitario es obligatorio");
        }
        Long idPersona;
        try {
            idPersona = SecurityUtils.requireIdPersona();
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, ex.getMessage());
        }
        if (idConvocatoria != null
                && !convocatoriaRepository.existsByIdAndIdPeriodoUniversidad(idConvocatoria, idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no pertenece al periodo indicado");
        }
    
        return coordinacionMapper.toDtoList(
                coordinacionRepository.findByConvocatoriaWithCarga(
                        idPeriodoUniversidad, idConvocatoria, idPersona));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no existe");
        }
        
        return tipoVinculacionMapper.toListadoDto(
                tipoVinculacionConvocatoriaRepository.findByIdConvocatoria(idConvocatoria));
    }

    @Override
    @Transactional(readOnly = true)
    public TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria, Long idCoordinacion) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria");
        }
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no existe");
        }
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación con id " + idCoordinacion);
        }
        validarAccesoCoordinacionListado(idCoordinacion);

        List<DocenteCargaDTO> docentes = docenteCargaMapper.toDtoList(
                cargaDocenteRepository.findProfessorsByConvocatoria(idConvocatoria, idCoordinacion));
        Map<Long, List<DocenteCargaDTO>> docentesPorTipo = docentes.stream()
                .filter(docente -> docente.idTipoVinculacionConvocatoria() != null)
                .collect(Collectors.groupingBy(
                        DocenteCargaDTO::idTipoVinculacionConvocatoria,
                        LinkedHashMap::new,
                        Collectors.toList()));

        return tipoVinculacionMapper.toConDocentesListadoDto(
                tipoVinculacionConvocatoriaRepository.findByIdConvocatoria(idConvocatoria),
                docentesPorTipo);
    }


    @Override
    @Transactional(readOnly = true)
    public List<BusquedaDocenteDTO> searchProfessor(String nombre, String documento, Long anio) {
        return searchProfessors(nombre, documento, anio, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BusquedaDocenteDTO> searchCareerProfessor(String nombre, String documento, Long anio) {
        return searchProfessors(nombre, documento, anio, true);
    }

    private List<BusquedaDocenteDTO> searchProfessors(
            String nombre,
            String documento,
            Long anio,
            boolean career) {
        String nombreParam = NormalizarParametros.normalizeParam(nombre);
        String documentoParam = NormalizarParametros.normalizeParam(documento);

        if (nombreParam == null && documentoParam == null) {
            return Collections.emptyList();
        }
        if (anio == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El año de la vigencia es obligatorio");
        }

        BigDecimal valorPunto = valorPuntoVigencia(anio);
        BigDecimal valorPuntoEscalado = valorPunto.setScale(2, RoundingMode.HALF_UP);
        List<DocentePreasignacionProjection> professors =
                career
                        ? personaGeneralRepository.searchCareerProfessorsForPreassignment(nombreParam, documentoParam)
                        : personaGeneralRepository.searchProfessorsForPreassignment(nombreParam, documentoParam);

        return busquedaDocenteMapper.toDtoList(professors)
                .stream()
                .map(docente -> withSalaryAssignment(docente, valorPunto, valorPuntoEscalado))
                .toList();
    }


    @Override
    @Transactional(readOnly = true)
    public List<TipoActividadListadoDTO> listActivityTypes(Long idTipoVinculacion) {
        List<TipoActividadArbolProjection> rows = tipoActividadesRepository.findAllActividadesPermitidasPorTipoVinculacion(idTipoVinculacion);
        if (rows == null || rows.isEmpty()) {
            return List.of();
        }
        Map<Long, List<TipoActividadArbolProjection>> porPadre = new LinkedHashMap<>();
        for (TipoActividadArbolProjection row : rows) {
            porPadre.computeIfAbsent(row.getIdPadre(), key -> new ArrayList<>()).add(row);
        }
        return buildActivityTree(null, porPadre, new HashSet<>());
    }

    private List<TipoActividadListadoDTO> buildActivityTree(
            Long idPadre,
            Map<Long, List<TipoActividadArbolProjection>> porPadre,
            Set<Long> visitados) {
        List<TipoActividadArbolProjection> nodos = porPadre.getOrDefault(idPadre, List.of());
        if (nodos.isEmpty()) {
            return List.of();
        }
        List<TipoActividadListadoDTO> arbol = new ArrayList<>();
        for (TipoActividadArbolProjection nodo : nodos) {
            if (nodo.getId() == null || !visitados.add(nodo.getId())) {
                continue;
            }
            arbol.add(tipoActividadListadoMapper.toDto(
                    nodo,
                    buildActivityTree(nodo.getId(), porPadre, visitados)));
        }
        return List.copyOf(arbol);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestriccionActividadListadoDTO> listActivityRestrictions(Long idTipoVinculacion) {
        if (idTipoVinculacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de vinculación es obligatorio.");
        }
        if (!tipoVinculacionRepository.existsById(idTipoVinculacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el tipo de vinculación.");
        }
        return restriccionActividadListadoMapper.toDtoList(
                restriccionActividadesRepository.findByIdTipoVinculacion(idTipoVinculacion));
    }

    
    @Override
    @Transactional(readOnly = true)
    public ValorPuntosCargaDTO getValuePointsPreload(
            Long anio,
            Long idCategoriaCatedratico,
            Long idPersonaGeneral,
            Long idModalidadContratacion,
            Long idTipoVinculacion) {
        BigDecimal valorPunto = valorPuntoVigencia(anio);

        PuntosCategoriaEntity puntosCategoria = puntosCategoriaRepository.findByIdCategoriaCatedratico(idCategoriaCatedratico);
        BigDecimal puntosCategoriaValor = ParseUtils.parseBigDecimal(puntosCategoria.getPuntos(), "puntos de la categoria");
        BigDecimal valorHora = valorPunto.multiply(puntosCategoriaValor).setScale(2, RoundingMode.HALF_UP);
        BigDecimal valorPuntoEscalado = valorPunto.setScale(2, RoundingMode.HALF_UP);
        String formaPago = resolveFormaPago(idTipoVinculacion);

        if (idPersonaGeneral == null) {
            return new ValorPuntosCargaDTO(valorHora, valorPuntoEscalado, null, null, formaPago);
        }

        EscalafonEntity escalafon = escalafonRepository.findByIdCategoriaCatedratico(idCategoriaCatedratico, idPersonaGeneral);
        if (escalafon == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe escalafon para la persona.");
        }

        BigDecimal puntosDocente = null;
        BigDecimal asignacionSalarial = null;
        if (escalafon.getPuntos() != null && !escalafon.getPuntos().isBlank()) {
            BigDecimal puntosRaw = ParseUtils.parseBigDecimal(escalafon.getPuntos(), "puntos del docente (escalafon)");
            asignacionSalarial = asignacionSalarial(puntosRaw, valorPunto);
            puntosDocente = puntosRaw.setScale(2, RoundingMode.HALF_UP);
        }

        return new ValorPuntosCargaDTO(
                valorHora,
                valorPuntoEscalado,
                puntosDocente,
                asignacionSalarial,
                formaPago);
    }

    private BigDecimal valorPuntoVigencia(Long anio) {
        PuntosVigenciaEntity vigencia = puntosVigenciaRepository.findByAnio(anio)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe valor de puntos para la vigencia " + anio));
        return ParseUtils.parseBigDecimal(vigencia.getValorPunto(), "valor del punto de la vigencia");
    }

    private static BigDecimal asignacionSalarial(BigDecimal puntosDocente, BigDecimal valorPunto) {
        return puntosDocente.multiply(valorPunto).setScale(2, RoundingMode.HALF_UP);
    }

    private BusquedaDocenteDTO withSalaryAssignment(
            BusquedaDocenteDTO docente,
            BigDecimal valorPunto,
            BigDecimal valorPuntoEscalado) {
        BigDecimal asignacion = null;
        if (docente.escalafon() != null
                && docente.escalafon().puntos() != null
                && !docente.escalafon().puntos().isBlank()) {
            BigDecimal puntosDocente = ParseUtils.parseBigDecimal(
                    docente.escalafon().puntos(),
                    "puntos del docente (escalafon)");
            asignacion = asignacionSalarial(puntosDocente, valorPunto);
        }
        return new BusquedaDocenteDTO(
                docente.id(),
                docente.documentoIdentidad(),
                docente.nombreCompleto(),
                docente.categoriaCatedratico(),
                docente.categoriaEscalafon(),
                docente.escalafon(),
                docente.cargaDocente(),
                valorPuntoEscalado,
                asignacion);
    }

    private String resolveFormaPago(Long idTipoVinculacion) {
        if (idTipoVinculacion == null) {
            return null;
        }
        TipoVinculacionEntity tipoVinculacion = tipoVinculacionRepository.findById(idTipoVinculacion)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación."));
        return tipoVinculacion.getFormaPago();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria) {

        if (idTipoVinculacionConvocatoria == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de vinculación de la convocatoria es obligatorio.");
        }
        if (!tipoVinculacionConvocatoriaRepository.existsById(idTipoVinculacionConvocatoria)) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe el tipo de vinculación de la convocatoria.");
        }
        List<DocenteCargaDTO> docentes = docenteCargaMapper.toDtoList(
                cargaDocenteRepository.findProfessorsByTipoVinculacionConvocatoria(
                        idTipoVinculacionConvocatoria));
        return docentes;
    }

    @Override
    @Transactional
    public void addProfessor(CargaDocenteFormularioDTO dto) {
        if (dto == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }

        if (dto.idTipoVinculacionConvocatoria() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de vinculación de la convocatoria es obligatorio.");
        }
        TipoVinculacionConvocatoriaEntity tipoVinculacionConvocatoria = tipoVinculacionConvocatoriaRepository
                .findById(dto.idTipoVinculacionConvocatoria())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación de la convocatoria."));

        boolean esPlanta = esVinculacionPlanta(tipoVinculacionConvocatoria.getIdTipoVinculacion());
        validarUnicaRelacionCategoria(dto.idCategoriaCatedratico(), dto.idCategoriaEscalafon(), esPlanta);
        if (dto.idCoordinacion() != null && !coordinacionRepository.existsById(dto.idCoordinacion())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación.");
        }
        if (dto.idPersonaGeneral() != null && tipoVinculacionConvocatoria.getIdConvocatoria() != null) {
            List<CargaActivaConvocatoriaProjection> activeLoads = cargaDocenteRepository
                    .findActiveLoadsByPersonAndConvocatoria(
                            dto.idPersonaGeneral(),
                            tipoVinculacionConvocatoria.getIdConvocatoria());
            if (!activeLoads.isEmpty()) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        buildActiveLoadConflictMessage(activeLoads.get(0), dto));
            }
        }

        CargaDocenteEntity entity = new CargaDocenteEntity();
        entity.setIdPersonaGeneral(dto.idPersonaGeneral());
        entity.setIdTipoVinculacionConvocatoria(dto.idTipoVinculacionConvocatoria());
        entity.setIdCategoriaCatedratico(dto.idCategoriaCatedratico());
        entity.setIdCategoriaEscalafon(dto.idCategoriaEscalafon());
        entity.setIdCoordinacion(dto.idCoordinacion());
        entity.setFechaInicio(toDate(dto.fechaInicio()));
        entity.setFechaFin(toDate(dto.fechaFin()));
        entity.setValorContrato(dto.valorContrato());
        entity.setValorPrestaciones(dto.valorPrestaciones());
        entity.setSalario(dto.asignacionSalarial());
        entity.setTotalContrato(dto.totalContrato());
        entity.setHoras(dto.horas());
        entity.setValorHora(dto.valorHora());
        entity.setPuntos(dto.puntos());
        entity.setValorPunto(dto.valorPunto());
        entity.setSemanas(dto.semanas());
        entity.setEsNovedad(dto.esNovedad());
        entity.setIdNovedad(dto.idNovedad());
        entity.setObservacion(dto.observacion());
        Long idEstado = estadoInicialId();
        entity.setIdEstado(idEstado);
        entity.setEstado("0");
        entity.setVigente("1");
        entity.setOnceMeses(FechasConvocatoriaCalculator.calcularOnceMesesPorSemanas(dto.semanas()));
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());

        CargaDocenteEntity saved = cargaDocenteRepository.saveAndFlush(entity);
        if (saved.getId() == null) {
            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se obtuvo el identificador de la carga docente.");
        }
        estadoCargaRepository.save(estadoInicial(saved.getId(), idEstado));
    }

    private String buildActiveLoadConflictMessage(
            CargaActivaConvocatoriaProjection existing,
            CargaDocenteFormularioDTO dto) {
        boolean sameLinkage = Objects.equals(
                existing.getIdTipoVinculacionConvocatoria(),
                dto.idTipoVinculacionConvocatoria());
        boolean sameCoordination = Objects.equals(
                existing.getIdCoordinacion(),
                dto.idCoordinacion());

        if (sameLinkage && sameCoordination) {
            return "El docente ya se encuentra registrado en esta vinculación y coordinación.";
        }

        String coordinacion = formatConflictText(existing.getNombreCoordinacion());
        if (sameLinkage) {
            String coordSuffix = coordinacion.isEmpty() ? "otra coordinación" : coordinacion;
            return "El docente ya se encuentra registrado en esta vinculación en "
                    + coordSuffix
                    + ". Para asignarle horas, utilice la opción Vincular docente compartido.";
        }

        String clasificacion = formatConflictText(existing.getClasificacionDocente());
        String dedicacion = formatConflictText(existing.getDedicacionDocente());
        String vinculacion;
        if (!clasificacion.isEmpty() && !dedicacion.isEmpty()) {
            vinculacion = clasificacion + " - " + dedicacion;
        } else if (!clasificacion.isEmpty()) {
            vinculacion = clasificacion;
        } else if (!dedicacion.isEmpty()) {
            vinculacion = dedicacion;
        } else {
            vinculacion = "otro tipo de vinculación";
        }

        String coordSuffix = coordinacion.isEmpty() ? "" : " (" + coordinacion + ")";
        return "El docente ya tiene una carga activa en esta convocatoria en "
                + vinculacion
                + coordSuffix
                + ". No se permite registrarlo en múltiples vinculaciones simultáneamente.";
    }

    private String formatConflictText(String value) {
        return value == null ? "" : value.trim();
    }

    private EstadoCargaEntity estadoInicial(Long idCargaDocente, Long idEstado) {
        EstadoCargaEntity estado = new EstadoCargaEntity();
        estado.setIdCargaDocente(idCargaDocente);
        estado.setIdEstadoNuevo(idEstado);
        estado.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        estado.setFechaCambio(new Date());
        return estado;
    }

    private Long estadoInicialId() {
        EstadosEntity estado = estadosRepository.findFirstByOrden(ORDEN_ESTADO_INICIAL)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el estado con orden 1."));
        return estado.getId();
    }

    @Override
    @Transactional
    public void inheritOnceMesesProfessors(Long idCoordinacion, Long idConvocatoria) {
        if (idCoordinacion == null || idConvocatoria == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La coordinación y la convocatoria son obligatorias.");
        }
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación.");
        }
        ConvocatoriaEntity convocatoriaDestino = convocatoriaRepository.findById(idConvocatoria)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria."));

        if (cargaDocenteRepository.existsByIdCoordinacionAndIdConvocatoria(idCoordinacion, idConvocatoria)) {
            return;
        }
        if (convocatoriaDestino.getIdRelacion() == null) {
            return;
        }

        List<CargaDocenteEntity> docentesOnceMeses = cargaDocenteRepository
                .findByIdCoordinacionAndIdConvocatoriaAndOnceMeses(
                        idCoordinacion,
                        convocatoriaDestino.getIdRelacion(),
                        INDICADOR_ONCE_MESES);
        if (docentesOnceMeses.isEmpty()) {
            return;
        }

        Long idEstado = estadoInicialId();
        int heredados = 0;
        for (CargaDocenteEntity origen : docentesOnceMeses) {
            if (origen.getIdTipoVinculacionConvocatoria() == null) {
                throw new ApiException(
                        HttpStatus.NOT_FOUND,
                        "El docente de once meses no tiene tipo de vinculación.");
            }
            TipoVinculacionConvocatoriaEntity vinculacionOrigen = tipoVinculacionConvocatoriaRepository
                    .findById(origen.getIdTipoVinculacionConvocatoria())
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "No existe el tipo de vinculación de la convocatoria origen."));

            boolean esPlantaOrigen = esVinculacionPlanta(vinculacionOrigen.getIdTipoVinculacion());
            validarUnicaRelacionCategoria(origen.getIdCategoriaCatedratico(), origen.getIdCategoriaEscalafon(), esPlantaOrigen);
            TipoVinculacionConvocatoriaEntity vinculacionDestino = tipoVinculacionConvocatoriaRepository
                    .findFirstByIdConvocatoriaAndIdTipoVinculacion(
                            idConvocatoria,
                            vinculacionOrigen.getIdTipoVinculacion())
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "No existe el tipo de vinculación "
                                    + vinculacionOrigen.getIdTipoVinculacion()
                                    + " en la convocatoria destino."));
            if (origen.getIdPersonaGeneral() != null
                    && cargaDocenteRepository
                            .existsByIdPersonaGeneralAndIdTipoVinculacionConvocatoriaAndIdCoordinacion(
                                    origen.getIdPersonaGeneral(),
                                    vinculacionDestino.getId(),
                                    idCoordinacion)) {
                continue;
            }

            CargaDocenteEntity copia = cloneCargaDocenteForInheritance(
                    origen,
                    idCoordinacion,
                    vinculacionDestino.getId(),
                    idEstado);
            CargaDocenteEntity saved = cargaDocenteRepository.saveAndFlush(copia);
            if (saved.getId() == null) {
                throw new ApiException(
                        HttpStatus.INTERNAL_SERVER_ERROR,
                        "No se obtuvo el identificador de la carga docente heredada.");
            }
            estadoCargaRepository.save(estadoInicial(saved.getId(), idEstado));
            heredados++;
        }

    }

    private CargaDocenteEntity cloneCargaDocenteForInheritance(
            CargaDocenteEntity origen,
            Long idCoordinacion,
            Long idTipoVinculacionDestino,
            Long idEstado) {
        CargaDocenteEntity copia = new CargaDocenteEntity();
        copia.setIdPersonaGeneral(origen.getIdPersonaGeneral());
        copia.setIdTipoVinculacionConvocatoria(idTipoVinculacionDestino);
        copia.setIdCategoriaCatedratico(origen.getIdCategoriaCatedratico());
        copia.setIdCategoriaEscalafon(origen.getIdCategoriaEscalafon());
        copia.setIdCoordinacion(idCoordinacion);
        copia.setFechaInicio(origen.getFechaInicio());
        copia.setFechaFin(origen.getFechaFin());
        copia.setEstado("0");
        copia.setIdEstado(idEstado);
        copia.setVigente(origen.getVigente());
        copia.setHoras(origen.getHoras());
        copia.setValorHora(origen.getValorHora());
        copia.setPuntos(origen.getPuntos());
        copia.setValorPunto(origen.getValorPunto());
        copia.setSemanas(origen.getSemanas());
        copia.setOnceMeses(INDICADOR_ONCE_MESES);
        copia.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        copia.setFechaCambio(new Date());
        return copia;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listNextLoadStates(Long idEstado) {
        return transicionCargaService.listNextStates(idEstado, PERFIL_FUNCIONALIDAD_CARGA);
    }

    @Override
    @Transactional
    public void changeProfessorLoadState(CambioEstadoCargaFormularioDTO dto) {
        if (dto == null || dto.idCargaDocente() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }

        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(dto.idCargaDocente())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente."));

        validarHorasMinimas(cargaDocente);

        transicionCargaService.changeLoadState(dto, PERFIL_FUNCIONALIDAD_CARGA, this::validarAlcanceDirector);
    }

    private void validarHorasMinimas(CargaDocenteEntity cargaDocente) {
        if (cargaDocente == null || cargaDocente.getIdTipoVinculacionConvocatoria() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente no tiene un tipo de vinculación asociado.");
        }

        TipoVinculacionConvocatoriaEntity vinculacion = tipoVinculacionConvocatoriaRepository.findById(cargaDocente.getIdTipoVinculacionConvocatoria())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el tipo de vinculación de la convocatoria."));

        TipoVinculacionEntity tipo = tipoVinculacionRepository.findById(vinculacion.getIdTipoVinculacion())
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el tipo de vinculación."));

        if (tipo.getMinimo() == null || tipo.getMinimo().isBlank()) {
            return;
        }

        BigDecimal horasMinimas;

        try {
            horasMinimas = new BigDecimal(tipo.getMinimo().trim());
        } catch (NumberFormatException ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "El valor de horas mínimas del tipo de vinculación no es válido.");
        }

        BigDecimal horasAsignadas = calcularHorasRegistradas(cargaDocente.getId());

        if (horasAsignadas.compareTo(horasMinimas) < 0) {
            BigDecimal horasFaltantes = horasMinimas.subtract(horasAsignadas);

            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                String.format(
                    "La carga docente no cumple con las horas mínimas requeridas. "
                        + "Horas mínimas: %s h, "
                        + "Horas asignadas: %s h, "
                        + "Horas faltantes: %s h.",
                    horasMinimas.stripTrailingZeros().toPlainString(),
                    horasAsignadas.stripTrailingZeros().toPlainString(),
                    horasFaltantes.stripTrailingZeros().toPlainString()
                )
            );
        }
    }

    private void validarAlcanceDirector(CargaDocenteEntity carga, EstadosEntity estadoActual, Long idPersona) {
        String ordenActual = estadoActual.getOrden() == null ? "" : estadoActual.getOrden().trim();
        if (!ORDEN_ESTADO_INICIAL.equals(ordenActual) || carga.getIdCoordinacion() == null) {
            return;
        }

        boolean hasAnyCoordination = personaCoordinacionRepository.existsActiveByPersona(idPersona);
        if (!hasAnyCoordination) {
            return;
        }

        boolean esPrincipal = personaCoordinacionRepository.existsActiveByCoordinacionAndPersona(carga.getIdCoordinacion(), idPersona);

        if (!esPrincipal) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Solo la coordinación principal del docente puede aprobar o cambiar el estado de esta carga.");
        }
    }

    private static Date toDate(LocalDate fecha) {
        if (fecha == null) {
            return null;
        }
        return java.sql.Date.valueOf(fecha);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgramaDTO> listPrograms(
            Long idCoordinacion,
            Long idUnidadRegional,
            Long idPeriodoUniversidad,
            Long idCargaDocente) {
        if (idCoordinacion == null || idUnidadRegional == null || idPeriodoUniversidad == null || idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación, la unidad regional, el periodo universitario y la carga docente son obligatorios.");
        }
        CargaDocenteEntity cargaDocente = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente));
        if (cargaDocente.getIdPersonaGeneral() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente no tiene persona.");
        }
        Long idPersona = cargaDocente.getIdPersonaGeneral();
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación.");
        }
        if (!coordinacionRepository.existsByIdAndIdUnidadRegional(idCoordinacion, idUnidadRegional)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación no pertenece a la unidad regional indicada.");
        }
        if (!periodoUniversidadRepository.existsById(idPeriodoUniversidad)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el periodo universitario.");
        }
        /*if (!personaCoordinacionRepository.existsActiveByCoordinacionAndPersona(idCoordinacion, idPersona)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "La persona no está activa en la coordinación indicada.");
        }*/
        return programaListadoMapper.toDtoList(
                programaRepository.findByCoordinacionAndUnidadRegional(
                        idCoordinacion,
                        idUnidadRegional,
                        idPersona));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PensumListadoDTO> listPensums(Long idPrograma) {
        if (idPrograma == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El programa es obligatorio.");
        }
        if (!programaRepository.existsById(idPrograma)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el programa.");
        }
        
        return pensumListadoMapper.toDtoList(pensumRepository.findByIdPrograma(idPrograma));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaDTO> listSubjects(Long idPensum) {
        if (idPensum == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El pensum es obligatorio.");
        }
        if (!pensumRepository.existsById(idPensum)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el pensum.");
        }
        
        return materiaPensumMapper.toDtoList(materiaRepository.findByIdPensum(idPensum));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaDTO> listEducationalPracticeSubject(Long idPensum) {
        if (idPensum == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El pensum es obligatorio.");
        }
        if (!pensumRepository.existsById(idPensum)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el pensum.");
        }
        return materiaPensumMapper.toDtoList(materiaRepository.findEducationalPracticeByIdPensum(idPensum));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaComponenteBancoDTO> listSubjectComponents(String codigoMateria) {
        if (codigoMateria == null || codigoMateria.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El código de la materia es obligatorio.");
        }
        String codigo = codigoMateria.trim();
        if (!bancoMateriasRepository.existsById(codigo)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el banco de materias.");
        }
        return materiaComponenteBancoMapper.toDtoList(
                materiaComponenteBancoRepository.findByCodigoBanco(codigo));
    }

    @Override
    @Transactional(readOnly = true)
    public List<GrupoDTO> listSubjectGroups(Long idConvocatoria, String codigoMateria) {
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria.");
        }
        if (codigoMateria == null || codigoMateria.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El código de la materia es obligatorio.");
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria.");
        }
        return grupoCargaMapper.toDtoList(
                grupoRepository.findByMateriaAndConvocatoria(codigoMateria.trim(), idConvocatoria));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HorarioClaseDTO> listGroupSchedule(Long idGrupo) {
        if (idGrupo == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El grupo es obligatorio.");
        }
        if (!grupoRepository.existsById(idGrupo)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el grupo.");
        }
        return horarioClaseMapper.toDtoList(claseSemanalRepository.findHorarioByIdGrupo(idGrupo));
    }

    @Override
    @Transactional(readOnly = true)
    public ValidacionHorarioDTO checkScheduleConflict(Long idCargaDocente, Long idGrupo, List<Long> idsClaseSemanal) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (idGrupo == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El grupo es obligatorio.");
        }
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente.");
        }
        if (!grupoRepository.existsById(idGrupo)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el grupo.");
        }

        return validadorHorarioCargaService.validarSeleccion(idCargaDocente, idGrupo, idsClaseSemanal);
    }

    @Override
    @Transactional
    public void saveDetailProfessorPreload(DistribucionActividadFormularioDTO dto) {
        if (dto == null || dto.idCargaDocente() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (dto.detalles() == null || dto.detalles().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La distribución de actividades es obligatoria.");
        }
        CargaDocenteEntity carga = cargaDocenteRepository.findById(dto.idCargaDocente())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente."));

        validarCargaEditable(carga);

        // Consultamos una sola vez la vinculación y el resumen de detalles para reutilizarlos en tope de horas y cruce.
        TipoVinculacionConvocatoriaEntity vinculacion = resolverVinculacionConvocatoria(carga);
        List<DetalleCargaHorarioResumenProjection> detallesExistentes =
                detalleCargaDocenteRepository.findResumenHorarioYHorasByIdCargaDocente(dto.idCargaDocente());

        validarTopeHoras(carga, vinculacion, detallesExistentes, dto.detalles());
        validadorHorarioCargaService.validarDetallesAlGuardar(dto.detalles(), detallesExistentes);

        Long idConvocatoria = vinculacion.getIdConvocatoria();
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria de la carga docente.");
        }

        Set<Long> idsActividadApoyo = idsActividadesApoyo(dto.detalles());
        validarDuplicadosApoyo(dto.detalles(), detallesExistentes, idsActividadApoyo);
        Map<Long, Long> cargaTitularPorGrupo = cargaTitularPorGrupo(dto.detalles(), idConvocatoria, idsActividadApoyo);
        for (DetalleCargaDocenteFormularioDTO detalle : dto.detalles()) {
            boolean titular = !idsActividadApoyo.contains(detalle.idTipoActividad())
                    && esTitular(detalle, dto.idCargaDocente(), cargaTitularPorGrupo);
            detalleCargaDocenteRepository.save(nuevoDetalle(dto.idCargaDocente(), detalle, titular));
        }
    }

    private void validarTopeHoras(
            CargaDocenteEntity carga,
            TipoVinculacionConvocatoriaEntity vinculacion,
            List<DetalleCargaHorarioResumenProjection> detallesExistentes,
            List<DetalleCargaDocenteFormularioDTO> nuevosDetalles) {
        BigDecimal maxHoras = resolverMaximoHorasCarga(carga, vinculacion);
        if (maxHoras == null || maxHoras.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        BigDecimal horasActuales = sumarHorasResumen(detallesExistentes);
        BigDecimal horasNuevas = BigDecimal.ZERO;
        for (DetalleCargaDocenteFormularioDTO det : nuevosDetalles) {
            if (det != null && det.horas() != null) {
                horasNuevas = horasNuevas.add(det.horas());
            }
        }

        if (horasActuales.add(horasNuevas).compareTo(maxHoras) > 0) {
            BigDecimal disponibles = maxHoras.subtract(horasActuales).max(BigDecimal.ZERO);
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    String.format(
                            "La asignación supera el tope máximo de horas del docente. "
                                    + "Tope máximo: %s h, Horas ya asignadas: %s h, Horas disponibles: %s h, Horas que intenta asignar: %s h.",
                            maxHoras.stripTrailingZeros().toPlainString(),
                            horasActuales.stripTrailingZeros().toPlainString(),
                            disponibles.stripTrailingZeros().toPlainString(),
                            horasNuevas.stripTrailingZeros().toPlainString()
                    )
            );
        }
    }

    private TipoVinculacionConvocatoriaEntity resolverVinculacionConvocatoria(CargaDocenteEntity carga) {
        if (carga.getIdTipoVinculacionConvocatoria() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La carga docente no tiene tipo de vinculación.");
        }
        return tipoVinculacionConvocatoriaRepository
                .findById(carga.getIdTipoVinculacionConvocatoria())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "No existe el tipo de vinculación de la convocatoria."));
    }

    private BigDecimal resolverMaximoHorasCarga(
            CargaDocenteEntity carga,
            TipoVinculacionConvocatoriaEntity vinculacion) {
        if (vinculacion != null && vinculacion.getIdTipoVinculacion() != null) {
            TipoVinculacionEntity tipo = tipoVinculacionRepository
                    .findById(vinculacion.getIdTipoVinculacion()).orElse(null);
            BigDecimal maximoTipo = parseHorasPositivas(tipo == null ? null : tipo.getMaximo());
            if (maximoTipo != null) {
                return maximoTipo;
            }
        }
        return carga == null ? null : parseHorasPositivas(carga.getHoras());
    }

    private BigDecimal calcularHorasRegistradas(Long idCargaDocente) {
        if (idCargaDocente == null) {
            return BigDecimal.ZERO;
        }
        return sumarHorasTexto(detalleCargaDocenteRepository.findHorasByIdCargaDocente(idCargaDocente));
    }

    private static BigDecimal sumarHorasResumen(List<DetalleCargaHorarioResumenProjection> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (DetalleCargaHorarioResumenProjection d : detalles) {
            BigDecimal horas = parseHoras(d == null ? null : d.getHoras());
            if (horas != null) {
                total = total.add(horas);
            }
        }
        return total;
    }

    private static BigDecimal sumarHorasTexto(List<String> horasLista) {
        if (horasLista == null || horasLista.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal total = BigDecimal.ZERO;
        for (String valor : horasLista) {
            BigDecimal horas = parseHoras(valor);
            if (horas != null) {
                total = total.add(horas);
            }
        }
        return total;
    }

    private static BigDecimal parseHoras(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return new BigDecimal(valor.trim().replace(',', '.'));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static BigDecimal parseHorasPositivas(String valor) {
        BigDecimal parsed = parseHoras(valor);
        return parsed != null && parsed.compareTo(BigDecimal.ZERO) > 0 ? parsed : null;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DetalleCargaDocenteDTO> listDetailProfessorLoad(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente);
        }
        List<DetalleCargaDocenteCargaProjection> detalles =
                detalleCargaDocenteRepository.findDetalleByIdCargaDocente(idCargaDocente);
        List<Long> idsClase = detalleCargaDocenteMapper.idsClaseSemanal(detalles);
        Map<Long, HorarioClaseDTO> clases = new LinkedHashMap<>();
        if (!idsClase.isEmpty()) {
            for (HorarioClaseDTO clase : horarioClaseMapper.toDtoList(
                    claseSemanalRepository.findHorarioByIds(idsClase))) {
                clases.putIfAbsent(clase.id(), clase);
            }
        }
        List<Long> idsPensum = detalleCargaDocenteMapper.idsPensum(detalles);
        Map<Long, PensumDTO> pensums = new LinkedHashMap<>();
        if (!idsPensum.isEmpty()) {
            for (PensumListadoProjection p : pensumRepository.findByIds(idsPensum)) {
                if (p.getId() != null) {
                    pensums.putIfAbsent(
                            p.getId(),
                            new PensumDTO(
                                    p.getId(),
                                    p.getDescripcion(),
                                    p.getAnioInicio(),
                                    p.getPeriodoInicio(),
                                    p.getNumPeriodos()));
                }
            }
        }
        return detalleCargaDocenteMapper.toDtoList(detalles, clases, pensums);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MateriaProgramaCargaDTO> listProfessorSubjects(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (!cargaDocenteRepository.existsById(idCargaDocente)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente);
        }

        return materiaProgramaCargaMapper.toDtoList(
                detalleCargaDocenteRepository.findMateriasProgramaByIdCargaDocente(idCargaDocente));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PersonaProyectoDTO> listProfessorProjects(Long idCargaDocente) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }

        CargaDocenteEntity carga = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la carga docente con id " + idCargaDocente));

        if (carga.getIdPersonaGeneral() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente no tiene persona.");
        }

        List<PersonaProyectoCargaProjection> proyectos =
                personaProyectoRepository.findCargaByIdPersonaGeneral(carga.getIdPersonaGeneral());
        List<Long> idsGrupo = personaProyectoMapper.idsGrupoFromCarga(proyectos);
        Map<Long, String> gruposPorId = idsGrupo.isEmpty()
                ? Map.of()
                : personaProyectoMapper.buildGroupLabelMap(grupoRepository.findByIdsWithPeriodo(idsGrupo));
        return personaProyectoMapper.toDtoList(proyectos, gruposPorId);
    }

    @Override
    @Transactional(readOnly = true)
    public CoordinacionCentrosCostoDTO listCoordinationCostCenters(Long idCoordinacion) {
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }
        CoordinacionesEntity coordinacion = coordinacionRepository.findById(idCoordinacion)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND, "No existe la coordinación con id " + idCoordinacion));
        String nombre = coordinacion.getUnidadArea() == null
                ? null
                : coordinacion.getUnidadArea().getNombre();
        return coordinacionCentrosCostoMapper.toDto(
                idCoordinacion,
                nombre,
                centroCostoRepository.findByCoordinacionId(idCoordinacion),
                programaRepository.findCentrosCostoByIdCoordinacion(idCoordinacion));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CentroCostoDTO> listCostCenters(String texto) {
        String textoParam = NormalizarParametros.normalizeParam(texto);
        if (textoParam == null) {
            return List.of();
        }
        return centroCostoMapper.toDtoList(centroCostoRepository.findByTexto(textoParam));
    }

    @Override
    @Transactional(readOnly = true)
    public TotalCargaDTO getCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria) {
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }
        if (idConvocatoria == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La convocatoria es obligatoria.");
        }
        if (!coordinacionRepository.existsById(idCoordinacion)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación con id " + idCoordinacion);
        }
        if (!convocatoriaRepository.existsById(idConvocatoria)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria con id " + idConvocatoria);
        }

        TotalCargaProjection totales = cargaDocenteRepository.findTotalsByCoordinacionAndConvocatoria(
                idCoordinacion, idConvocatoria);
        List<TotalHorasCargaDTO> horasPorTipo = horasActividadArbolBuilder.construirArbolHoras(
                detalleCargaDocenteRepository.findHorasPorTipoActividadByCoordinacionAndConvocatoria(
                        idCoordinacion, idConvocatoria));
        BigDecimal sumaHoras = horasPorTipo.stream()
                .map(item -> item.horas() != null ? item.horas() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new TotalCargaDTO(
                BigDecimalUtils.toLong(totales == null ? null : totales.getTotalDocentes()),
                BigDecimalUtils.money(totales == null ? null : totales.getTotalPrestaciones()),
                BigDecimalUtils.money(totales == null ? null : totales.getTotalContratos()),
                BigDecimalUtils.money(totales == null ? null : totales.getTotalPreasignacion()),
                horasPorTipo,
                sumaHoras);
    }

    @Override
    @Transactional
    public void deleteDetailProfessorLoad(Long idDetalleCargaDocente) {
        if (idDetalleCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El detalle de carga docente es obligatorio.");
        }
        DetalleCargaDocenteEntity detalle = detalleCargaDocenteRepository.findById(idDetalleCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el detalle de carga docente con id " + idDetalleCargaDocente));

        if (detalle.getIdCargaDocente() != null) {
            cargaDocenteRepository.findById(detalle.getIdCargaDocente())
                    .ifPresent(this::validarCargaEditable);
        }
        validarPermisoCoordinacionDetalle(detalle.getIdCoordinacion());

        int eliminados = detalleCargaDocenteRepository.deleteByIdDetalle(idDetalleCargaDocente);
        if (eliminados == 0) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe el detalle de carga docente con id " + idDetalleCargaDocente);
        }
    }

    @Override
    @Transactional
    public void deleteDetailProfessorLoadBulk(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Los detalles de carga docente son obligatorios.");
        }
        if (ids.stream().anyMatch(Objects::isNull)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El detalle de carga docente es obligatorio.");
        }
        List<Long> unicos = ids.stream().distinct().toList();
        for (Long id : unicos) {
            DetalleCargaDocenteEntity detalle = detalleCargaDocenteRepository.findById(id)
                    .orElseThrow(() -> new ApiException(
                            HttpStatus.NOT_FOUND,
                            "No existe el detalle de carga docente con id " + id));
            validarPermisoCoordinacionDetalle(detalle.getIdCoordinacion());
        }
        for (Long id : unicos) {
            deleteDetailProfessorLoad(id);
        }
    }

    @Override
    @Transactional
    public void deleteProfessorLoad(Long idCargaDocente, Long idCoordinacion) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador de la carga docente es obligatorio.");
        }
        CargaDocenteEntity carga = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente));

        validarCargaEditable(carga);

        if (idCoordinacion != null && carga.getIdCoordinacion() != null
                && !carga.getIdCoordinacion().equals(idCoordinacion)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "No tiene permisos para eliminar la carga docente de otra coordinación.");
        }

        if (carga.getIdCoordinacion() != null
                && detalleCargaDocenteRepository.existsOtherCoordinationDetails(idCargaDocente, carga.getIdCoordinacion())) {
            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "No es posible eliminar el docente porque tiene actividades asignadas por otra coordinación.");
        }

        detalleCargaDocenteRepository.deleteByIdCargaDocente(idCargaDocente);
        estadoCargaRepository.deleteByIdCargaDocente(idCargaDocente);
        cargaDocenteRepository.deleteByIdCargaDocente(idCargaDocente);
        
    }

    @Override
    @Transactional
    public void unlinkSharedProfessor(Long idCargaDocente, Long idCoordinacion) {
        if (idCargaDocente == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador de la carga docente es obligatorio.");
        }
        if (idCoordinacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El identificador de la coordinación es obligatorio.");
        }

        CargaDocenteEntity carga = cargaDocenteRepository.findById(idCargaDocente)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la carga docente con id " + idCargaDocente));

        validarCargaEditable(carga);
        validarPermisoCoordinacionDetalle(idCoordinacion);

        int eliminados = detalleCargaDocenteRepository.deleteByIdCargaDocenteAndIdCoordinacion(
                idCargaDocente, idCoordinacion);
    }

    private void validarCargaEditable(CargaDocenteEntity carga) {
        if (carga == null || carga.getIdEstado() == null) {
            return;
        }
        EstadosEntity estado = estadosRepository.findById(carga.getIdEstado()).orElse(null);
        if (estado != null) {
            String orden = estado.getOrden() == null ? "" : estado.getOrden().trim();
            if (!ORDEN_ESTADO_INICIAL.equals(orden)) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "No es posible modificar o eliminar una carga docente que ya no se encuentra en estado Registrado.");
            }
        }
    }

    private void validarAccesoCoordinacionListado(Long idCoordinacion) {
        Long idPersona = SecurityUtils.currentIdPersona().orElse(null);
        if (idPersona == null) {
            return;
        }
        boolean hasAnyCoordination = personaCoordinacionRepository.existsActiveByPersona(idPersona);
        if (hasAnyCoordination
                && !personaCoordinacionRepository.existsActiveByCoordinacionAndPersona(
                        idCoordinacion, idPersona)) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "No tiene permisos para consultar la carga de esta coordinación.");
        }
    }

    private void validarPermisoCoordinacionDetalle(Long idCoordinacionDetalle) {
        if (idCoordinacionDetalle == null) {
            return;
        }
        Long idPersona = SecurityUtils.currentIdPersona().orElse(null);
        if (idPersona == null) {
            return;
        }
        boolean hasAnyCoordination = personaCoordinacionRepository.existsActiveByPersona(idPersona);
        if (hasAnyCoordination) {
            boolean esGestionable = personaCoordinacionRepository.existsActiveByCoordinacionAndPersona(
                    idCoordinacionDetalle, idPersona);
            if (!esGestionable) {
                throw new ApiException(
                        HttpStatus.FORBIDDEN,
                        "No tiene permisos para modificar o eliminar actividades registradas por otra coordinación.");
            }
        }
    }

    private Set<Long> idsActividadesApoyo(List<DetalleCargaDocenteFormularioDTO> detalles) {
        if (detalles == null || detalles.isEmpty()) {
            return Set.of();
        }
        Set<Long> ids = new LinkedHashSet<>();
        for (DetalleCargaDocenteFormularioDTO detalle : detalles) {
            if (detalle != null && detalle.idTipoActividad() != null) {
                ids.add(detalle.idTipoActividad());
            }
        }
        if (ids.isEmpty()) {
            return Set.of();
        }
        Set<Long> apoyo = new LinkedHashSet<>();
        for (TipoActividadesEntity tipo : tipoActividadesRepository.findAllById(ids)) {
            if (tipo.getComponente() != null && "APOYO".equalsIgnoreCase(tipo.getComponente().trim())) {
                apoyo.add(tipo.getId());
            }
        }
        return apoyo;
    }

    private void validarDuplicadosApoyo(
            List<DetalleCargaDocenteFormularioDTO> nuevosDetalles,
            List<DetalleCargaHorarioResumenProjection> detallesExistentes,
            Set<Long> idsActividadApoyo) {
        if (idsActividadApoyo.isEmpty()) {
            return;
        }

        Set<String> clavesExistentes = new LinkedHashSet<>();
        for (DetalleCargaHorarioResumenProjection existente : detallesExistentes) {
            if (existente == null
                    || existente.getComponenteTipoActividad() == null
                    || !"APOYO".equalsIgnoreCase(existente.getComponenteTipoActividad().trim())) {
                continue;
            }
            String clave = claveDetalleApoyo(
                    existente.getIdTipoActividad(),
                    existente.getIdPrograma(),
                    existente.getCodigoMateria(),
                    existente.getIdGrupo());
            if (clave != null) {
                clavesExistentes.add(clave);
            }
        }

        for (DetalleCargaDocenteFormularioDTO nuevo : nuevosDetalles) {
            if (nuevo == null || !idsActividadApoyo.contains(nuevo.idTipoActividad())) {
                continue;
            }
            String clave = claveDetalleApoyo(
                    nuevo.idTipoActividad(),
                    nuevo.idPrograma(),
                    codigoMateria(nuevo.materia()),
                    nuevo.idGrupo());
            if (clave != null && !clavesExistentes.add(clave)) {
                throw new ApiException(
                        HttpStatus.CONFLICT,
                        "La materia y grupo seleccionados ya se encuentran registrados en esta actividad.");
            }
        }
    }

    private static String claveDetalleApoyo(
            Long idTipoActividad,
            Long idPrograma,
            String codigoMateria,
            Long idGrupo) {
        if (idTipoActividad == null || idPrograma == null || codigoMateria == null || codigoMateria.isBlank()) {
            return null;
        }
        String codigoNormalizado = codigoMateria.trim().toUpperCase();
        String grupoTexto = idGrupo == null ? "NULL" : String.valueOf(idGrupo);
        return idTipoActividad + "|" + idPrograma + "|" + codigoNormalizado + "|" + grupoTexto;
    }

    private Map<Long, Long> cargaTitularPorGrupo(
            List<DetalleCargaDocenteFormularioDTO> detalles,
            Long idConvocatoria,
            Set<Long> idsActividadApoyo) {
        Set<Long> idsGrupo = new LinkedHashSet<>();
        for (DetalleCargaDocenteFormularioDTO detalle : detalles) {
            if (detalle != null
                    && detalle.idGrupo() != null
                    && !idsActividadApoyo.contains(detalle.idTipoActividad())) {
                idsGrupo.add(detalle.idGrupo());
            }
        }
        if (idsGrupo.isEmpty()) {
            return Map.of();
        }
        Map<Long, Long> cargaTitularPorGrupo = new LinkedHashMap<>();
        for (TitularGrupoProjection titular : detalleCargaDocenteRepository.findCargaTitularByGrupos(
                List.copyOf(idsGrupo), idConvocatoria)) {
            if (titular.getIdGrupo() != null) {
                cargaTitularPorGrupo.put(titular.getIdGrupo(), titular.getIdCargaDocente());
            }
        }
        return cargaTitularPorGrupo;
    }

    private boolean esVinculacionPlanta(Long idTipoVinculacion) {
        if (idTipoVinculacion == null) {
            return false;
        }
        return tipoVinculacionRepository.findById(idTipoVinculacion)
                .map(tipo -> Integer.valueOf(1).equals(tipo.getEsPlanta()))
                .orElse(false);
    }

    private void validarUnicaRelacionCategoria(Long idCategoriaCatedratico, Long idCategoriaEscalafon, boolean esPlanta) {
        boolean tieneCategoriaCatedratico = idCategoriaCatedratico != null;
        boolean tieneCategoriaEscalafon = idCategoriaEscalafon != null;

        if (tieneCategoriaCatedratico && tieneCategoriaEscalafon) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El docente no puede tener simultáneamente categoría de catedrático y de escalafón.");
        }

        if (!esPlanta && !tieneCategoriaCatedratico && !tieneCategoriaEscalafon) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El docente debe tener una sola categoría registrada.");
        }

        if (tieneCategoriaCatedratico && !categoriaCatedraticoRepository.existsById(idCategoriaCatedratico)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la categoría de catedrático.");
        }

        if (tieneCategoriaEscalafon && !categoriaEscalafonRepository.existsById(idCategoriaEscalafon)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la categoría de escalafón.");
        }
    }

    private static boolean esTitular(
            DetalleCargaDocenteFormularioDTO detalle,
            Long idCargaDocente,
            Map<Long, Long> cargaTitularPorGrupo) {
        if (detalle == null || detalle.idGrupo() == null) {
            return false;
        }
        Long cargaTitular = cargaTitularPorGrupo.get(detalle.idGrupo());
        return cargaTitular == null || cargaTitular.equals(idCargaDocente);
    }

    private DetalleCargaDocenteEntity nuevoDetalle(
            Long idCargaDocente,
            DetalleCargaDocenteFormularioDTO detalle,
            boolean titular) {
        if (detalle == null || detalle.idTipoActividad() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de actividad es obligatorio.");
        }
        if (detalle.horas() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Las horas son obligatorias.");
        }
        if (detalle.idCoordinacion() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La coordinación es obligatoria.");
        }

        
        if (!tipoActividadesRepository.existsById(detalle.idTipoActividad())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el tipo de actividad.");
        }
        if (!coordinacionRepository.existsById(detalle.idCoordinacion())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la coordinación.");
        }
        validarPermisoCoordinacionDetalle(detalle.idCoordinacion());
        if (detalle.idPrograma() != null && !programaRepository.existsById(detalle.idPrograma())) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe el programa.");
        }

        DetalleCargaDocenteEntity entity = new DetalleCargaDocenteEntity();
        entity.setIdCargaDocente(idCargaDocente);
        entity.setIdTipoActividad(detalle.idTipoActividad());
        entity.setHoras(detalle.horas().stripTrailingZeros().toPlainString());
        entity.setIdCoordinacion(detalle.idCoordinacion());
        entity.setIdPrograma(detalle.idPrograma());
        entity.setIdGrupo(detalle.idGrupo());
        entity.setCodigoMateria(codigoMateria(detalle.materia()));
        entity.setMateriaBanco(codigoMateria(detalle.materiaBanco()));
        entity.setIdCentroCosto(centroCosto(detalle.materia()));
        entity.setExtras(detalle.extras());
        entity.setDescripcion(descripcion(detalle.descripcion()));
        entity.setData(dataConTitular(detalle.data(), titular));
        entity.setRegistradoPor(RegistradoPorUtils.value(Accion.INSERT));
        entity.setFechaCambio(new Date());
        return entity;
    }

    private static String codigoMateria(DetalleMateriaFormularioDTO materia) {
        if (materia == null || materia.codigoMateria() == null || materia.codigoMateria().isBlank()) {
            return null;
        }
        String codigo = materia.codigoMateria().trim();
        if (codigo.length() > 30) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El código de la materia admite hasta 30 caracteres.");
        }
        return codigo;
    }

    private static Long centroCosto(DetalleMateriaFormularioDTO materia) {
        return materia == null ? null : materia.idCentroCosto();
    }

    private static String descripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }
        String valor = descripcion.trim();
        if (valor.length() > 250) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La descripción admite hasta 250 caracteres.");
        }
        return valor;
    }

    private static String dataConTitular(String data, boolean titular) {
        ObjectNode nodo = leerData(data);
        nodo.remove(TIPO_DOCENTE);
        if (titular) {
            nodo.put(TIPO_DOCENTE, TITULAR);
        }
        if (nodo.isEmpty()) {
            return null;
        }
        try {
            return JSON.writeValueAsString(nodo);
        } catch (JsonProcessingException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "No se pudo guardar el data del detalle.");
        }
    }

    private static ObjectNode leerData(String data) {
        if (data == null || data.isBlank()) {
            return JSON.createObjectNode();
        }
        try {
            JsonNode leido = JSON.readTree(data);
            if (!leido.isObject()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "El data del detalle debe ser un objeto JSON.");
            }
            return (ObjectNode) leido;
        } catch (JsonProcessingException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El data del detalle no es un JSON válido.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicHiringRecordDTO> findPublicHiringRecords(
            Long idPersonaGeneral
    ) {

        if (idPersonaGeneral == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El id de la persona es obligatorio."
            );
        }

        PerfilEntity perfilDocente = perfilRepository
                .findByNombreIgnoreCase(PERFIL_FUNCIONALIDAD_PUBLICA)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el perfil DOCENTE."
                ));

        List<Long> idsEstadosVisibles = perfilEstadoRepository
                .findAllByIdPerfil(perfilDocente.getId())
                .stream()
                .filter(relacion ->
                        ESTADO_PERFIL_PUBLICO_ACTIVO.equals(
                                relacion.getEstado()
                        )
                )
                .map(PerfilEstadoEntity::getIdEstado)
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (idsEstadosVisibles.isEmpty()) {
            return List.of();
        }

        List<PublicHiringRecordProjection> registros =
                cargaDocenteRepository.findPublicHiringRecordsByProfessor(
                        idPersonaGeneral,
                        idsEstadosVisibles
                );

        Map<Long, List<EstadoDestinoProjection>> permisosPorEstado =
                new LinkedHashMap<>();

        return registros.stream()
                .map(registro -> {

                    List<EstadoDestinoProjection> destinosPermitidos =
                            permisosPorEstado.computeIfAbsent(
                                    registro.getIdEstado(),
                                    idEstado -> permisoRepository
                                            .findDestinosPermitidos(
                                                    idEstado,
                                                    PERFIL_FUNCIONALIDAD_PUBLICA,
                                                    idPersonaGeneral,
                                                    ESTADO_PERFIL_PUBLICO_ACTIVO
                                            )
                            );

                    boolean puedeGestionar =
                            !destinosPermitidos.isEmpty();

                    return publicHiringRecordMapper.toDto(
                            registro,
                            puedeGestionar
                    );

                })
                .toList();
    }

    

    private PublicHiringRecordDTO requirePublicHiringRecord(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        if (idCargaDocente == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La contratación seleccionada es obligatoria.");
        }

        if (idPersonaGeneral == null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "No autenticado.");
        }

        return findPublicHiringRecords(idPersonaGeneral)
                .stream()
                .filter(registro -> Objects.equals(
                        registro.idCargaDocente(),
                        idCargaDocente))
                .findFirst()
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe la contratación seleccionada."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EstadoDTO> listPublicNextStates(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        PublicHiringRecordDTO contratacion =
                requirePublicHiringRecord(
                        idCargaDocente,
                        idPersonaGeneral);

        List<EstadoDestinoProjection> destinosPermitidos =
                permisoRepository.findDestinosPermitidos(
                        contratacion.idEstado(),
                        PERFIL_FUNCIONALIDAD_PUBLICA,
                        idPersonaGeneral,
                        ESTADO_PERFIL_PUBLICO_ACTIVO
                );

        if (destinosPermitidos.isEmpty()) {
            return List.of();
        }

        if (!hasMandatorySupportDocuments(
                idCargaDocente,
                idPersonaGeneral)) {

            return List.of();
        }

        return destinosPermitidos.stream()
                .map(estado -> new EstadoDTO(
                        estado.getId(),
                        estado.getNombre(),
                        estado.getDescripcion(),
                        estado.getTipo(),
                        estado.getOrden()
                ))
                .toList();
    }

    @Override
    @Transactional
    public void changePublicProfessorLoadState(
            CambioEstadoCargaFormularioDTO dto,
            Long idPersonaGeneral) {

        if (dto == null || dto.idCargaDocente() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La contratación seleccionada es obligatoria.");
        }

        if (idPersonaGeneral == null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "No autenticado.");
        }

        transicionCargaService.changePublicLoadState(
                dto,
                (carga, estadoActual, idPersona) -> {

                    if (!Objects.equals(
                            carga.getIdPersonaGeneral(),
                            idPersona)
                            || !Objects.equals(
                                    idPersonaGeneral,
                                    idPersona)) {

                        throw new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe la contratación seleccionada.");
                    }

                    requirePublicHiringRecord(
                            carga.getId(),
                            idPersonaGeneral);

                    validateMandatorySupportDocuments(
                            carga.getId(),
                            idPersonaGeneral);
                }
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PublicBasicInformationDTO getBasicInformation(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        if (idCargaDocente == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La contratación seleccionada es obligatoria");
        }

        if (idPersonaGeneral == null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "No autenticado");
        }

        boolean contratacionPermitida =
                findPublicHiringRecords(idPersonaGeneral)
                        .stream()
                        .anyMatch(registro -> Objects.equals(
                                registro.idCargaDocente(),
                                idCargaDocente));

        if (!contratacionPermitida) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "La contratación seleccionada no está disponible "
                            + "para el docente autenticado");
        }

        PersonaGeneralEntity persona = personaGeneralRepository
                .findGeneralPersonById(idPersonaGeneral)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró la información del docente"));

        PersonaNaturalGeneralEntity natural =
                persona.getPersonaNaturalGeneral();

        if (natural == null) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No se encontró la información personal del docente");
        }

        return new PublicBasicInformationDTO(

                persona.getId(),

                persona.getIdTipoDocumentoIdentidad(),

                persona.getTipoDocumentoIdentidad() != null
                        ? persona.getTipoDocumentoIdentidad()
                                .getDescripcion()
                        : null,

                persona.getTipoDocumentoIdentidad() != null
                        ? persona.getTipoDocumentoIdentidad()
                                .getAbreviatura()
                        : null,

                persona.getDocumentoIdentidad(),

                persona.getLugarExpedicion(),

                toLocalDate(persona.getFechaExpedicion()),

                buildFullName(natural),

                natural.getSexo(),

                toLocalDate(natural.getFechaNacimiento()),

                natural.getIdEstadoCivil(),

                natural.getEstadoCivil() != null
                        ? natural.getEstadoCivil()
                                .getDescripcion()
                        : null,

                natural.getIdLugarNacimiento(),

                natural.getLugarNacimiento() != null
                        ? natural.getLugarNacimiento()
                                .getNombre()
                        : null,

                natural.getIdNacionalidad(),

                natural.getNacionalidad() != null
                        ? natural.getNacionalidad()
                                .getNombre()
                        : null,

                natural.getIdNacimiento(),

                natural.getNacimiento() != null
                        ? natural.getNacimiento()
                                .getNombre()
                        : null,

                natural.getRh(),

                persona.getDireccion(),

                persona.getTelefonoCelular(),

                persona.getTelefono(),

                persona.getMail(),

                natural.getEmailInstitucional(),

                natural.getFax(),

                natural.getLibretaMilitar(),

                natural.getClaseLibretaMilitar(),

                natural.getDistritoMilitar(),

                natural.getNumeroPasaporte(),

                toLocalDate(natural.getFechaVigenciaPasaporte()),

                natural.getOtraNacionalidad(),

                natural.getVive(),

                natural.getUbicacionFisicaHojavida()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PublicActivitiesDTO getActivities(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        PublicHiringRecordDTO contratacion =
                requirePublicHiringRecord(
                        idCargaDocente,
                        idPersonaGeneral);

        Long idTipoVinculacion =
                contratacion.idTipoVinculacion();

        TipoVinculacionEntity tipoVinculacion =
                tipoVinculacionRepository
                        .findById(idTipoVinculacion)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe el tipo de vinculación."
                        ));

        List<TipoActividadListadoDTO> tiposActividades =
                listActivityTypes(idTipoVinculacion);

        List<RestriccionActividadListadoDTO> restricciones =
                listActivityRestrictions(idTipoVinculacion);

        List<DetalleCargaDocenteDTO> detalles =
                listDetailProfessorLoad(idCargaDocente);

        Map<Long, Long> proyectosPorDetalle =
                new LinkedHashMap<>();

        for (DetalleCargaDocenteEntity detalle :
                detalleCargaDocenteRepository
                        .findAllByIdCargaDocente(idCargaDocente)) {

            if (detalle.getId() != null
                    && detalle.getIdPersonaProyecto() != null) {

                proyectosPorDetalle.put(
                        detalle.getId(),
                        detalle.getIdPersonaProyecto()
                );
            }
        }

        List<PersonaProyectoDTO> proyectos =
                proyectosPorDetalle.isEmpty()
                        ? List.of()
                        : listProfessorProjects(idCargaDocente)
                                .stream()
                                .filter(proyecto ->
                                        proyectosPorDetalle
                                                .containsValue(proyecto.id()))
                                .toList();

        return new PublicActivitiesDTO(

                verificacionCargaHelper
                        .buildProfessorLoadActivities(idCargaDocente),

                tiposActividades,

                restricciones,

                detalles,

                proyectos,

                proyectosPorDetalle,

                tipoVinculacion.getMinimo(),

                tipoVinculacion.getMaximo(),

                tipoVinculacion.getTipoHoras()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<PublicSupportDocumentCategoryDTO> getSupportDocumentCategories(
            Long idPersonaGeneral) {

        if (idPersonaGeneral == null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "No autenticado");
        }

        return tipoDocumentoContratacionRepository
                .findAllActiveDocumentTypes()
                .stream()
                .map(tipo -> new PublicSupportDocumentCategoryDTO(

                        String.valueOf(tipo.getId()),

                        tipo.getNombre(),

                        "1".equals(tipo.getObligatorio()),

                        List.of()

                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PublicSupportDocumentsDTO getSupportDocuments(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        if (idCargaDocente == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La contratación seleccionada es obligatoria");
        }

        if (idPersonaGeneral == null) {
            throw new ApiException(
                    HttpStatus.UNAUTHORIZED,
                    "No autenticado");
        }

        boolean contratacionPermitida =
                findPublicHiringRecords(idPersonaGeneral)
                        .stream()
                        .anyMatch(registro -> Objects.equals(
                                registro.idCargaDocente(),
                                idCargaDocente));

        if (!contratacionPermitida) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "La contratación seleccionada no está disponible "
                            + "para el docente autenticado");
        }

       return documentosContratacionHelper
        .listarDocumentosRegistrados(idCargaDocente);
    }

    @Override
    @Transactional
    public PublicSupportDocumentsDTO uploadSupportDocuments(
            Long idCargaDocente,
            Long idPersonaGeneral,
            String codigoCategoria,
            List<MultipartFile> archivos) {

        if (codigoCategoria == null || codigoCategoria.isBlank()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de documento es obligatorio");
        }

        Long idTipoDocumentoContratacion;

        try {

            idTipoDocumentoContratacion =
                    Long.valueOf(codigoCategoria.trim());

        } catch (NumberFormatException ex) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de documento no es válido");
        }

        if (idTipoDocumentoContratacion <= 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El tipo de documento no es válido");
        }

        if (archivos == null || archivos.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Debe seleccionar al menos un archivo");
        }

        if (archivos.size() > 10) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Solo se permiten 10 archivos por solicitud");
        }

        validateSupportDocumentManagement(
                idCargaDocente,
                idPersonaGeneral);

        CargaDocenteEntity carga =
                cargaDocenteRepository
                        .findByIdForUpdate(idCargaDocente)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe la contratación seleccionada"));

        if (!Objects.equals(
                carga.getIdPersonaGeneral(),
                idPersonaGeneral)) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la contratación seleccionada");
        }

        validateSupportDocumentManagement(
                idCargaDocente,
                idPersonaGeneral);

        TipoDocumentoContratacionEntity tipoDocumento =
                tipoDocumentoContratacionRepository
                        .findById(idTipoDocumentoContratacion)
                        .filter(tipo -> "1".equals(tipo.getEstado()))
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.BAD_REQUEST,
                                "El tipo de documento no existe o está inactivo"));

        List<Path> archivosCreados = new ArrayList<>();

        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {

                    @Override
                    public void afterCompletion(int status) {

                        if (status == STATUS_ROLLED_BACK) {

                            cleanupCreatedSupportDocuments(
                                    archivosCreados);

                        } else if (status != STATUS_COMMITTED) {

                            log.warn(
                                    "No fue posible confirmar la transacción de documentos de la carga {}",
                                    idCargaDocente);
                        }
                    }
                });

        try {

            String registradoPor =
                    RegistradoPorUtils.valueDocente(
                            RegistradoPorUtils.Accion.INSERT);

            for (MultipartFile archivo : archivos) {

                CargaDocumentoAdjuntoDTO adjunto =
                        savePhysicalSupportDocument(
                                archivo,
                                idCargaDocente,
                                idTipoDocumentoContratacion,
                                archivosCreados);

                CargaDocumentoEntity documento =
                        new CargaDocumentoEntity();

                documento.setIdCargaDocente(
                        idCargaDocente);

                documento.setIdTipoDocumentoContratacion(
                        idTipoDocumentoContratacion);

                documento.setTipoDocumentoContratacion(
                        tipoDocumento);

                documento.setAdjunto(
                        JSON.writeValueAsString(adjunto));

                documento.setFechaCambio(new Date());

                documento.setRegistradoPor(registradoPor);

                cargaDocumentoRepository.save(documento);
            }

            cargaDocumentoRepository.flush();

            return getSupportDocuments(
                    idCargaDocente,
                    idPersonaGeneral);

        } catch (IOException ex) {

            log.error(
                    "uploadSupportDocuments ===> Error guardando documentos de la carga {}",
                    idCargaDocente,
                    ex);

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible guardar los documentos");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
            Long idCargaDocente,
            Long idPersonaGeneral,
            String fileId) {

        boolean contratacionPermitida =
                findPublicHiringRecords(idPersonaGeneral)
                        .stream()
                        .anyMatch(registro ->
                                Objects.equals(
                                        registro.idCargaDocente(),
                                        idCargaDocente));

        if (!contratacionPermitida) {
            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la contratación seleccionada");
        }

        return documentosContratacionHelper
        .getSupportDocumentFile(
                idCargaDocente,
                fileId);
    }


    @Override
    @Transactional
    public PublicSupportDocumentsDTO deleteSupportDocumentFile(
            Long idCargaDocente,
            Long idPersonaGeneral,
            String fileId) {

        validateSupportDocumentManagement(
                idCargaDocente,
                idPersonaGeneral);

        CargaDocenteEntity carga =
                cargaDocenteRepository
                        .findByIdForUpdate(idCargaDocente)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe la contratación seleccionada"));

        if (!Objects.equals(
                carga.getIdPersonaGeneral(),
                idPersonaGeneral)) {

            throw new ApiException(
                    HttpStatus.NOT_FOUND,
                    "No existe la contratación seleccionada");
        }

        validateSupportDocumentManagement(
                idCargaDocente,
                idPersonaGeneral);

        Long idDocumento;

        try {

            idDocumento = Long.valueOf(fileId);

        } catch (NumberFormatException ex) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El identificador del documento no es válido");
        }

        CargaDocumentoEntity documento =
                cargaDocumentoRepository
                        .findByIdAndIdCargaDocente(
                                idDocumento,
                                idCargaDocente)
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe el documento solicitado"));

        if (documento.getEstado() != null
                && !documento.getEstado().isBlank()) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "El documento ya tiene un estado de revisión "
                    + "y no puede eliminarse");
        }

        try {

            CargaDocumentoAdjuntoDTO adjunto =
                    JSON.readValue(
                            documento.getAdjunto(),
                            CargaDocumentoAdjuntoDTO.class);

            Path archivo = documentosContratacionHelper
            .resolveSupportDocumentPath(
                    documento,
                    adjunto);

            cargaDocumentoRepository.delete(documento);

            cargaDocumentoRepository.flush();

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {

                            deletePhysicalSupportDocument(archivo);
                        }
                    });

            return getSupportDocuments(
                    idCargaDocente,
                    idPersonaGeneral);

        } catch (IOException ex) {

            log.error(
                    "deleteSupportDocumentFile ===> Error eliminando documento {}",
                    idDocumento,
                    ex);

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "No fue posible eliminar el documento");
        }
    }

    private LocalDate toLocalDate(Date value) {

        if (value == null) {
            return null;
        }

        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }

        return value.toInstant()
                .atZone(ZoneId.of("America/Bogota"))
                .toLocalDate();
    }

    private String buildFullName(
            PersonaNaturalGeneralEntity natural) {

        return String.join(
                " ",
                valueOrEmpty(natural.getPrimerNombre()),
                valueOrEmpty(natural.getSegundoNombre()),
                valueOrEmpty(natural.getPrimerApellido()),
                valueOrEmpty(natural.getSegundoApellido()))
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String valueOrEmpty(String value) {

        return value == null
                ? ""
                : value.trim();
    }

    private Path buildSupportDocumentStorageDirectory(
            Long idCargaDocente,
            Long idTipoDocumentoContratacion) throws IOException {

        Path root = Paths.get(cdocStoragePath)
                .toAbsolutePath()
                .normalize();

        Path directory = root
                .resolve(idCargaDocente.toString())
                .resolve(idTipoDocumentoContratacion.toString())
                .normalize();

        if (!directory.startsWith(root)) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La ruta de almacenamiento no es válida");
        }

        Files.createDirectories(directory);

        if (!directory.toRealPath().startsWith(root.toRealPath())) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La ruta de almacenamiento no está autorizada");
        }

        return directory;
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

        String extension = adjunto.extension()
                .toLowerCase(Locale.ROOT);

        if (!Set.of("pdf", "png", "jpg", "jpeg")
                .contains(extension)) {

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

        String nombreFisico = adjunto.path()
                .substring(prefijoEsperado.length());

        if (!nombreFisico.matches(
                "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-"
                + "[0-9a-f]{4}-[0-9a-f]{12}\\."
                + extension)) {

            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "El nombre físico del archivo no es válido");
        }

        Path root = Paths.get(cdocStoragePath)
                .toAbsolutePath()
                .normalize();

        Path directorio = root
                .resolve(documento.getIdCargaDocente().toString())
                .resolve(documento.getIdTipoDocumentoContratacion().toString())
                .normalize();

        Path archivo = directorio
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

    private boolean isValidSupportDocumentFormat(
            String extension,
            byte[] header) {

        return switch (extension) {

            case "pdf" -> header.length >= 5
                    && header[0] == '%'
                    && header[1] == 'P'
                    && header[2] == 'D'
                    && header[3] == 'F'
                    && header[4] == '-';

            case "jpg", "jpeg" -> header.length >= 3
                    && header[0] == (byte) 0xFF
                    && header[1] == (byte) 0xD8
                    && header[2] == (byte) 0xFF;

            case "png" -> Arrays.equals(
                    header,
                    new byte[] {
                            (byte) 0x89, 0x50, 0x4E, 0x47,
                            0x0D, 0x0A, 0x1A, 0x0A
                    });

            default -> false;
        };
    }

    private CargaDocumentoAdjuntoDTO savePhysicalSupportDocument(
            MultipartFile archivo,
            Long idCargaDocente,
            Long idTipoDocumentoContratacion,
            List<Path> archivosCreados) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo está vacío");
        }

        if (archivo.getSize() > cdocMaxSizeBytes) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo supera el tamaño máximo permitido");
        }

        String nombreOriginal = archivo.getOriginalFilename();

        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo no tiene un nombre válido");
        }

        String nombreSeguro = Paths.get(
                nombreOriginal.replace('\\', '/'))
                .getFileName()
                .toString();

        int lastDot = nombreSeguro.lastIndexOf('.');

        if (lastDot <= 0 || lastDot == nombreSeguro.length() - 1) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "El archivo no tiene una extensión válida");
        }

        String extension = nombreSeguro
                .substring(lastDot + 1)
                .toLowerCase(Locale.ROOT);

        String nombreFisico = UUID.randomUUID().toString()
                + "." + extension;

        try (var inputStream = archivo.getInputStream()) {

            byte[] header = inputStream.readNBytes(8);

            if (!isValidSupportDocumentFormat(extension, header)) {
                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "El formato del archivo no está permitido");
            }

            Path storageDirectory = buildSupportDocumentStorageDirectory(
                    idCargaDocente,
                    idTipoDocumentoContratacion);

            Path destino = storageDirectory
                    .resolve(nombreFisico)
                    .normalize();

            try (var outputStream = Files.newOutputStream(
                    destino,
                    StandardOpenOption.CREATE_NEW,
                    StandardOpenOption.WRITE)) {

                archivosCreados.add(destino);

                outputStream.write(header);
                inputStream.transferTo(outputStream);
            }
        }

        String pathRelativo = CDOC_RELATIVE_ROOT
                + "/" + idCargaDocente
                + "/" + idTipoDocumentoContratacion
                + "/" + nombreFisico;

        return new CargaDocumentoAdjuntoDTO(
                nombreSeguro,
                pathRelativo,
                extension,
                archivo.getSize());
    }

    private List<String> findMissingMandatorySupportDocuments(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        List<PublicSupportDocumentCategoryDTO> categorias =
                getSupportDocumentCategories(idPersonaGeneral);

        PublicSupportDocumentsDTO documentos =
                getSupportDocuments(
                        idCargaDocente,
                        idPersonaGeneral);

        return categorias.stream()
                .filter(PublicSupportDocumentCategoryDTO::obligatorio)
                .filter(categoria ->
                        documentos.categorias()
                                .stream()
                                .noneMatch(registro ->
                                        Objects.equals(
                                                registro.codigo(),
                                                categoria.codigo())
                                        && !registro.archivos().isEmpty()))
                .map(PublicSupportDocumentCategoryDTO::nombre)
                .toList();
    }

    private boolean hasMandatorySupportDocuments(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        return findMissingMandatorySupportDocuments(
                idCargaDocente,
                idPersonaGeneral)
                .isEmpty();
    }

    private void validateMandatorySupportDocuments(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        List<String> documentosFaltantes =
                findMissingMandatorySupportDocuments(
                        idCargaDocente,
                        idPersonaGeneral);

        if (!documentosFaltantes.isEmpty()) {

            throw new ApiException(
                    HttpStatus.CONFLICT,
                    "Debe cargar los siguientes documentos obligatorios: "
                            + String.join(", ", documentosFaltantes));
        }
    }

    private PublicHiringRecordDTO validateSupportDocumentManagement(
            Long idCargaDocente,
            Long idPersonaGeneral) {

        PublicHiringRecordDTO contratacion =
                findPublicHiringRecords(idPersonaGeneral)
                        .stream()
                        .filter(registro ->
                                Objects.equals(
                                        registro.idCargaDocente(),
                                        idCargaDocente))
                        .findFirst()
                        .orElseThrow(() -> new ApiException(
                                HttpStatus.NOT_FOUND,
                                "No existe la contratación seleccionada"));

        if (!contratacion.puedeGestionar()) {
            throw new ApiException(
                    HttpStatus.FORBIDDEN,
                    "La contratación no permite modificaciones");
        }

        return contratacion;
    }

    private void cleanupCreatedSupportDocuments(
            List<Path> archivosCreados) {

        for (Path archivo : archivosCreados) {

            try {

                Files.deleteIfExists(archivo);

            } catch (IOException ex) {

                log.warn(
                        "cleanupCreatedSupportDocuments ===> No fue posible eliminar el archivo {}",
                        archivo,
                        ex);
            }
        }
    }

    private void deletePhysicalSupportDocument(
            Path archivo) {

        try {

            Files.deleteIfExists(archivo);

        } catch (IOException | SecurityException ex) {

            log.warn(
                    "deletePhysicalSupportDocument ===> "
                    + "No fue posible eliminar el archivo físico {}",
                    archivo,
                    ex);
        }
    }

}
