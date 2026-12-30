/**
 * Aplicación: rvd
 * Archivo: CargaService.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.controller
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 10/06/2026
 * Modificaciones:
 * 05/11/2026 - Forma de pago desde el tipo de vinculación.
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
 * 17/11/2026 - Materias de la carga con programa y centro de costo.
 * 17/11/2026 - Borrado de los detalles de una carga docente.
 * 17/11/2026 - Proyectos de la persona de la carga docente.
 * 19/11/2026 - Centros de costo de la coordinación y de sus programas.
 * 19/11/2026 - Listado de todos los centros de costo.
 * 26/11/2026 - Totales de la coordinación en una convocatoria.
 * 30/11/2026 - Cambio de estado de la carga según RVDIES.ESTADOSIGUIENTE.
 * 30/11/2026 - Listado de estados siguientes y destino elegido por el front.
 * 01/12/2026 - Los estados siguientes se agrupan por el perfil del estado actual.
 * 01/12/2026 - Las salidas se filtran con RVDIES.PERMISOS.
 * 02/12/2026 - Tipos de vinculación con docentes anidados por convocatoria.
 * 02/12/2026 - El cambio de estado exige un perfil RVD de la persona con permiso.
 * 02/12/2026 - El listado de estados siguientes no filtra por el perfil de la persona.
 * 02/12/2026 - La funcionalidad de carga usa el perfil Director en estados siguientes y cambio.
 * 03/12/2026 - Los estados siguientes salen de una consulta por perfil y persona en sesión.
 * 03/12/2026 - La transición de estado delega en el servicio compartido por perfil.
 * 07/12/2026 - Herencia de docentes de once meses al abrir la coordinación en el segundo periodo.
 * 20/12/2026 - Tipos con docentes filtrados por coordinación.
 */
package co.edu.unipamplona.ciadti.rvd.model.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import co.edu.unipamplona.ciadti.rvd.model.dto.CambioEstadoCargaFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.EstadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocenteFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CentroCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionCentrosCostoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DetalleCargaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DistribucionActividadFormularioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.DocenteCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CoordinacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.GrupoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.HorarioClaseDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValidacionHorarioDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.RestriccionActividadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoActividadListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionConDocentesListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TipoVinculacionListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.TotalCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.BusquedaDocenteDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaComponenteBancoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.MateriaProgramaCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PensumListadoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PersonaProyectoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ProgramaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorPuntosCargaDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicHiringRecordDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicBasicInformationDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicActivitiesDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentCategoryDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.PublicSupportDocumentsDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.CargaDocumentoArchivoDescargaDTO;


public interface CargaService {

    List<CoordinacionDTO> findCoordinationsByPerson(Long idConvocatoria, Long idPeriodoUniversidad);

    TipoVinculacionListadoDTO findLinkageTypesByCall(Long idConvocatoria);

    TipoVinculacionConDocentesListadoDTO findLinkageTypesWithProfessorsByCall(
            Long idConvocatoria, Long idCoordinacion);

    List<BusquedaDocenteDTO> searchProfessor(String nombre, String documento, Long anio);

    List<BusquedaDocenteDTO> searchCareerProfessor(String nombre, String documento, Long anio);

    List<DocenteCargaDTO> listProfessors(Long idTipoVinculacionConvocatoria);

    List<TipoActividadListadoDTO> listActivityTypes(Long idTipoVinculacion);

    List<RestriccionActividadListadoDTO> listActivityRestrictions(Long idTipoVinculacion);

    List<ProgramaDTO> listPrograms(Long idCoordinacion, Long idUnidadRegional, Long idPeriodoUniversidad, Long idCargaDocente);

    List<PensumListadoDTO> listPensums(Long idPrograma);

    List<MateriaDTO> listSubjects(Long idPensum);

    List<MateriaDTO> listEducationalPracticeSubject(Long idPensum);

    List<MateriaComponenteBancoDTO> listSubjectComponents(String codigoMateria);

    List<GrupoDTO> listSubjectGroups(Long idConvocatoria, String codigoMateria);

    List<HorarioClaseDTO> listGroupSchedule(Long idGrupo);

    ValidacionHorarioDTO checkScheduleConflict(Long idCargaDocente, Long idGrupo, List<Long> idsClaseSemanal);

    void saveDetailProfessorPreload(DistribucionActividadFormularioDTO dto);

    List<DetalleCargaDocenteDTO> listDetailProfessorLoad(Long idCargaDocente);

    List<MateriaProgramaCargaDTO> listProfessorSubjects(Long idCargaDocente);

    List<PersonaProyectoDTO> listProfessorProjects(Long idCargaDocente);

    CoordinacionCentrosCostoDTO listCoordinationCostCenters(Long idCoordinacion);

    List<CentroCostoDTO> listCostCenters(String texto);

    void deleteDetailProfessorLoad(Long idDetalleCargaDocente);

    void deleteDetailProfessorLoadBulk(List<Long> ids);

    void deleteProfessorLoad(Long idCargaDocente, Long idCoordinacion);

    void unlinkSharedProfessor(Long idCargaDocente, Long idCoordinacion);

    void addProfessor(CargaDocenteFormularioDTO dto);

    void inheritOnceMesesProfessors(Long idCoordinacion, Long idConvocatoria);

    List<EstadoDTO> listNextLoadStates(Long idEstado);

    void changeProfessorLoadState(CambioEstadoCargaFormularioDTO dto);

    TotalCargaDTO getCoordinationLoadTotal(Long idCoordinacion, Long idConvocatoria);

    ValorPuntosCargaDTO getValuePointsPreload(
            Long anio,
            Long idCategoriaCatedratico,
            Long idPersona,
            Long idModalidadContratacion,
            Long idTipoVinculacion);

    List<PublicHiringRecordDTO> findPublicHiringRecords(Long idPersonaGeneral); 
    
    List<EstadoDTO> listPublicNextStates(
        Long idCargaDocente,
        Long idPersonaGeneral);

    void changePublicProfessorLoadState(
            CambioEstadoCargaFormularioDTO dto,
            Long idPersonaGeneral);
    

    PublicBasicInformationDTO getBasicInformation(Long idCargaDocente,Long idPersonaGeneral);

    PublicActivitiesDTO getActivities(Long idCargaDocente, Long idPersonaGeneral);

    List<PublicSupportDocumentCategoryDTO> getSupportDocumentCategories(Long idPersonaGeneral);

    PublicSupportDocumentsDTO getSupportDocuments(Long idCargaDocente, Long idPersonaGeneral);

    PublicSupportDocumentsDTO uploadSupportDocuments(
        Long idCargaDocente,
        Long idPersonaGeneral,
        String codigoCategoria,
        List<MultipartFile> archivos);

    CargaDocumentoArchivoDescargaDTO getSupportDocumentFile(
        Long idCargaDocente,
        Long idPersonaGeneral,
        String fileId);  
        
    PublicSupportDocumentsDTO deleteSupportDocumentFile(
        Long idCargaDocente,
        Long idPersonaGeneral,
        String fileId);    

}
