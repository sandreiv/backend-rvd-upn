/**
 * Aplicación: rvd
 * Archivo: ContratoCargaServiceImpl.java
 * Paquete: co.edu.unipamplona.ciadti.rvd.model.service.impl
 * Autor: GRUPO DE DESARROLLO ESPECÍFICO - CIADTI - Universidad de Pamplona
 * Fecha de creación: 05/11/2026
 * Modificaciones:
 * 05/11/2026 - Creación inicial
 * 05/11/2026 - Cálculo previo según tipo de vinculación.
 * 05/11/2026 - Horas mínima y máxima del tipo de vinculación.
 * 03/12/2026 - Liquidación de cátedra al salir de Registrado.
 * 07/12/2026 - La cátedra de once meses no se liquida en el segundo periodo.
 */
package co.edu.unipamplona.ciadti.rvd.model.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.unipamplona.ciadti.rvd.contratacion.ContratoFormaPagoFactory;
import co.edu.unipamplona.ciadti.rvd.contratacion.strategy.ContratoFormaPagoStrategy;
import co.edu.unipamplona.ciadti.rvd.exception.ApiException;
import co.edu.unipamplona.ciadti.rvd.model.dto.ContratoCalculoContext;
import co.edu.unipamplona.ciadti.rvd.model.dto.HorasContratoDTO;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorContratacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.ConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PeriodoUniversidadEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosCategoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.PuntosVigenciaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionConvocatoriaEntity;
import co.edu.unipamplona.ciadti.rvd.model.entity.TipoVinculacionEntity;
import co.edu.unipamplona.ciadti.rvd.model.enums.FormaPago;
import co.edu.unipamplona.ciadti.rvd.model.repository.ConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.DetalleCargaDocenteRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PeriodoUniversidadRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosCategoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.PuntosVigenciaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionConvocatoriaRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TipoVinculacionRepository;
import co.edu.unipamplona.ciadti.rvd.model.repository.TrabajadorLaborRepository;
import co.edu.unipamplona.ciadti.rvd.model.service.ContratoCargaService;
import co.edu.unipamplona.ciadti.rvd.util.ParseUtils;
import co.edu.unipamplona.ciadti.rvd.util.ResumenCargaAssembler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratoCargaServiceImpl implements ContratoCargaService {

    private final ContratoFormaPagoFactory contratoFormaPagoFactory;
    private final TrabajadorLaborRepository trabajadorLaborRepository;
    private final TipoVinculacionConvocatoriaRepository tipoVinculacionConvocatoriaRepository;
    private final TipoVinculacionRepository tipoVinculacionRepository;
    private final DetalleCargaDocenteRepository detalleCargaDocenteRepository;
    private final PuntosCategoriaRepository puntosCategoriaRepository;
    private final PuntosVigenciaRepository puntosVigenciaRepository;
    private final ConvocatoriaRepository convocatoriaRepository;
    private final PeriodoUniversidadRepository periodoUniversidadRepository;

    @Override
    @Transactional
    public ValorContratacionDTO liquidar(CargaDocenteEntity carga) {
        if (carga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (isPlanta(carga.getIdPersonaGeneral())) {
            return null;
        }

        TipoVinculacionEntity tipoVinculacion = resolveTipoVinculacion(carga);
        FormaPago formaPago = FormaPago.from(tipoVinculacion.getFormaPago());
        boolean esMedioTiempo = isMedioTiempo(tipoVinculacion);
        ContratoFormaPagoStrategy strategy = contratoFormaPagoFactory.get(formaPago);
        ValorContratacionDTO valor = strategy.calculate(toContext(carga, esMedioTiempo));
        strategy.apply(carga, valor);

        return valor;
    }

    /**
     * Cátedra no se liquida en el alta: CADO_HORAS es el tope del tipo y CADO_VALORHORA
     * llega vacío. Al salir de Registrado las actividades ya no cambian, así que las horas
     * son la suma de DETALLECARGADOCENTE y el valor hora es puntos de la categoría × valor
     * del punto de la vigencia del periodo de la convocatoria.
     * Muta la carga. El cambio de estado la persiste.
     */
    @Override
    @Transactional
    public void liquidarCatedra(CargaDocenteEntity carga) {
        if (carga == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga docente es obligatoria.");
        }
        if (resolveFormaPago(carga) != FormaPago.CATEDRA) {
            return;
        }
        if (isPlanta(carga.getIdPersonaGeneral())) {
  
            return;
        }
        if (esOnceMesesSegundoPeriodo(carga)) {
            return;
        }

        BigDecimal horasActividades = sumarHorasActividades(carga.getId());
        if (horasActividades.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La cátedra no tiene horas de actividades para liquidar el contrato.");
        }

        BigDecimal valorHora = valorHoraCategoria(carga, anioConvocatoria(carga));
        ContratoCalculoContext context = new ContratoCalculoContext(
                horasActividades,
                ResumenCargaAssembler.parseHoras(carga.getSemanas()),
                valorHora,
                null,
                null,
                null,
                toLocalDate(carga.getFechaInicio()),
                toLocalDate(carga.getFechaFin()));
        ContratoFormaPagoStrategy strategy = contratoFormaPagoFactory.get(FormaPago.CATEDRA);
        ValorContratacionDTO valor = strategy.calculate(context);
        if (valor == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, missingInputsMessage(FormaPago.CATEDRA));
        }
        strategy.apply(carga, valor);
        // apply escribe contrato, prestaciones, total y promedio mensual. El valor hora no.
        carga.setValorHora(valorHora);
    }

    @Override
    public ValorContratacionDTO calculate(FormaPago formaPago, ContratoCalculoContext context) {
        return contratoFormaPagoFactory.get(formaPago).calculate(context);
    }

    @Override
    @Transactional(readOnly = true)
    public ValorContratacionDTO calculateByLinkageType(Long idTipoVinculacion, ContratoCalculoContext context) {
        if (idTipoVinculacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de vinculación es obligatorio.");
        }
        if (context == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Los datos del cálculo son obligatorios.");
        }

        TipoVinculacionEntity tipoVinculacion = tipoVinculacionRepository.findById(idTipoVinculacion)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación."));
        FormaPago formaPago = FormaPago.from(tipoVinculacion.getFormaPago());
        boolean esMedioTiempo = isMedioTiempo(tipoVinculacion);

        ValorContratacionDTO valor = contratoFormaPagoFactory
                .get(formaPago)
                .calculate(context.withEsMedioTiempo(esMedioTiempo));
        if (valor == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, missingInputsMessage(formaPago));
        }
        return valor;
    }

    @Override
    @Transactional(readOnly = true)
    public HorasContratoDTO findContractHours(Long idTipoVinculacion) {
        if (idTipoVinculacion == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "El tipo de vinculación es obligatorio.");
        }
        TipoVinculacionEntity tipoVinculacion = tipoVinculacionRepository.findById(idTipoVinculacion)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación."));
        return new HorasContratoDTO(tipoVinculacion.getMinimo(), tipoVinculacion.getMaximo());
    }

    private static String missingInputsMessage(FormaPago formaPago) {
        if (formaPago == FormaPago.CATEDRA) {
            return "La cátedra requiere fecha inicio, fecha fin, horas semanales, semanas y valor hora.";
        }
        return "El salario requiere fecha inicio, fecha fin y asignación salarial, o puntos del docente y valor del punto. Sin puntos no se calcula.";
    }

    private boolean isPlanta(Long idPersonaGeneral) {
        if (idPersonaGeneral == null) {
            return false;
        }
        return trabajadorLaborRepository.existsVigenteByIdPersonaGeneral(idPersonaGeneral);
    }

    private BigDecimal sumarHorasActividades(Long idCargaDocente) {
        List<String> horas = detalleCargaDocenteRepository.findHorasByIdCargaDocente(idCargaDocente);
        BigDecimal total = BigDecimal.ZERO;
        if (horas == null) {
            return total;
        }
        for (String hora : horas) {
            total = total.add(ResumenCargaAssembler.parseHoras(hora));
        }
        return total;
    }

    private BigDecimal valorHoraCategoria(CargaDocenteEntity carga, Long anio) {
        if (carga.getIdCategoriaCatedratico() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La carga de cátedra no tiene categoría.");
        }
        PuntosCategoriaEntity puntosCategoria = puntosCategoriaRepository
                .findByIdCategoriaCatedratico(carga.getIdCategoriaCatedratico());
        if (puntosCategoria == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existen puntos para la categoría del catedrático.");
        }
        BigDecimal puntos = ParseUtils.parseBigDecimal(puntosCategoria.getPuntos(), "puntos de la categoria");
        return valorPuntoVigencia(anio).multiply(puntos).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal valorPuntoVigencia(Long anio) {
        PuntosVigenciaEntity vigencia = puntosVigenciaRepository.findByAnio(anio)
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe valor de puntos para la vigencia " + anio));
        return ParseUtils.parseBigDecimal(vigencia.getValorPunto(), "valor del punto de la vigencia");
    }

    private Long anioConvocatoria(CargaDocenteEntity carga) {
        PeriodoUniversidadEntity periodo = periodoDeCarga(carga);
        if (periodo.getAno() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "El periodo universitario no tiene año.");
        }
        return periodo.getAno();
    }

    private boolean esOnceMesesSegundoPeriodo(CargaDocenteEntity carga) {
        if (carga.getOnceMeses() == null || !"1".equals(carga.getOnceMeses().trim())) {
            return false;
        }
        String periodo = periodoDeCarga(carga).getPeriodo();
        return periodo != null && "2".equals(periodo.trim());
    }

    private PeriodoUniversidadEntity periodoDeCarga(CargaDocenteEntity carga) {
        if (carga.getIdTipoVinculacionConvocatoria() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La carga docente no tiene tipo de vinculación.");
        }
        TipoVinculacionConvocatoriaEntity relacion = tipoVinculacionConvocatoriaRepository
                .findById(carga.getIdTipoVinculacionConvocatoria())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación de la convocatoria."));
        if (relacion.getIdConvocatoria() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria de la carga docente.");
        }
        ConvocatoriaEntity convocatoria = convocatoriaRepository.findById(relacion.getIdConvocatoria())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe la convocatoria."));
        if (convocatoria.getIdPeriodoUniversidad() == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "La convocatoria no tiene periodo universitario.");
        }
        return periodoUniversidadRepository
                .findById(convocatoria.getIdPeriodoUniversidad())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "No existe el periodo universitario."));
    }

    private FormaPago resolveFormaPago(CargaDocenteEntity carga) {
        return FormaPago.from(resolveTipoVinculacion(carga).getFormaPago());
    }

    private TipoVinculacionEntity resolveTipoVinculacion(CargaDocenteEntity carga) {
        if (carga.getIdTipoVinculacionConvocatoria() == null) {
            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "La carga docente no tiene tipo de vinculación.");
        }
        TipoVinculacionConvocatoriaEntity relacion = tipoVinculacionConvocatoriaRepository
                .findById(carga.getIdTipoVinculacionConvocatoria())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación de la convocatoria."));
        return tipoVinculacionRepository
                .findById(relacion.getIdTipoVinculacion())
                .orElseThrow(() -> new ApiException(
                        HttpStatus.NOT_FOUND,
                        "No existe el tipo de vinculación."));
    }

    private static boolean isMedioTiempo(TipoVinculacionEntity tipoVinculacion) {
        return tipoVinculacion != null
                && Integer.valueOf(1).equals(tipoVinculacion.getEsMedioTiempo());
    }

    private static ContratoCalculoContext toContext(
            CargaDocenteEntity carga,
            boolean esMedioTiempo) {
        return new ContratoCalculoContext(
                ResumenCargaAssembler.parseHoras(carga.getHoras()),
                ResumenCargaAssembler.parseHoras(carga.getSemanas()),
                carga.getValorHora(),
                carga.getSalario(),
                carga.getValorPunto(),
                carga.getPuntos(),
                toLocalDate(carga.getFechaInicio()),
                toLocalDate(carga.getFechaFin()),
                esMedioTiempo);
    }

    private static LocalDate toLocalDate(Date fecha) {
        if (fecha == null) {
            return null;
        }
        if (fecha instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return fecha.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }
}
