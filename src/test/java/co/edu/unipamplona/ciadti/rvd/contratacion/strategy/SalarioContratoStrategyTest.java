package co.edu.unipamplona.ciadti.rvd.contratacion.strategy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import co.edu.unipamplona.ciadti.rvd.model.dto.ContratoCalculoContext;
import co.edu.unipamplona.ciadti.rvd.model.dto.ValorContratacionDTO;
import co.edu.unipamplona.ciadti.rvd.model.entity.CargaDocenteEntity;

class SalarioContratoStrategyTest {

    private static final LocalDate INICIO = LocalDate.of(2026, 2, 1);
    private static final LocalDate FIN = LocalDate.of(2026, 6, 30);

    private final SalarioContratoStrategy strategy = new SalarioContratoStrategy();

    @Test
    void tiempoCompletoCalculaConElCienPorCientoDePuntosPorValorPunto() {
        ContratoCalculoContext context = new ContratoCalculoContext(
                null,
                null,
                null,
                null,
                new BigDecimal("20000"),
                "200",
                INICIO,
                FIN,
                false);

        ValorContratacionDTO valor = strategy.calculate(context);

        assertNotNull(valor);
        assertMoney("4000000.00", valor.salario());
        assertMoney("20000000.00", valor.valorContrato());
        assertMoney("1666666.67", valor.valorCesantias());
        assertMoney("83333.33", valor.valorIntereses());
        assertMoney("1666666.67", valor.valorPrimaLegal());
        assertMoney("833333.33", valor.valorVacaciones());
        assertMoney("4250000.00", valor.totalPrestaciones());
        assertMoney("24250000.00", valor.totalContrato());
    }

    @Test
    void medioTiempoDivideAsignacionPorDosYCalculaPrestacionesSobreLaMitad() {
        ContratoCalculoContext context = new ContratoCalculoContext(
                null,
                null,
                null,
                null,
                new BigDecimal("20000"),
                "200",
                INICIO,
                FIN,
                true);

        ValorContratacionDTO valor = strategy.calculate(context);
        CargaDocenteEntity carga = new CargaDocenteEntity();
        strategy.apply(carga, valor);

        assertNotNull(valor);
        assertMoney("2000000.00", valor.salario());
        assertMoney("10000000.00", valor.valorContrato());
        assertMoney("833333.33", valor.valorCesantias());
        assertMoney("41666.67", valor.valorIntereses());
        assertMoney("833333.33", valor.valorPrimaLegal());
        assertMoney("416666.67", valor.valorVacaciones());
        assertMoney("2125000.00", valor.totalPrestaciones());
        assertMoney("12125000.00", valor.totalContrato());
        assertMoney("2000000.00", carga.getSalario());
        assertMoney("10000000.00", carga.getValorContrato());
        assertMoney("2125000.00", carga.getValorPrestaciones());
        assertMoney("12125000.00", carga.getTotalContrato());
    }

    @Test
    void medioTiempoNoDivideDosVecesCuandoFrontendEnviaSalarioYaDivididoYPuntos() {
        ContratoCalculoContext context = new ContratoCalculoContext(
                null,
                null,
                null,
                new BigDecimal("2000000.00"),
                new BigDecimal("20000"),
                "200",
                INICIO,
                FIN,
                true);

        ValorContratacionDTO valor = strategy.calculate(context);

        assertNotNull(valor);
        assertMoney("2000000.00", valor.salario());
        assertMoney("10000000.00", valor.valorContrato());
        assertMoney("2125000.00", valor.totalPrestaciones());
        assertMoney("12125000.00", valor.totalContrato());
    }

    @Test
    void medioTiempoConSoloSalarioSinPuntosDivideSalarioPorDos() {
        ContratoCalculoContext context = new ContratoCalculoContext(
                null,
                null,
                null,
                new BigDecimal("4000000"),
                null,
                null,
                INICIO,
                FIN,
                true);

        ValorContratacionDTO valor = strategy.calculate(context);

        assertNotNull(valor);
        assertMoney("2000000.00", valor.salario());
        assertMoney("10000000.00", valor.valorContrato());
        assertMoney("2125000.00", valor.totalPrestaciones());
        assertMoney("12125000.00", valor.totalContrato());
    }

    @Test
    void medioTiempoConPuntosDecimalesYRedondeoImparCalculaCorrectamente() {
        ContratoCalculoContext context = new ContratoCalculoContext(
                null,
                null,
                null,
                null,
                new BigDecimal("21800"),
                "215,5",
                LocalDate.of(2026, 6, 8),
                LocalDate.of(2026, 11, 10),
                true);

        ValorContratacionDTO valor = strategy.calculate(context);

        assertNotNull(valor);
        assertMoney("2348950.00", valor.salario());
        assertMoney("12214540.00", valor.valorContrato());
        assertMoney("1017878.33", valor.valorCesantias());
        assertMoney("52929.67", valor.valorIntereses());
        assertMoney("1017878.33", valor.valorPrimaLegal());
        assertMoney("508939.17", valor.valorVacaciones());
        assertMoney("2597625.50", valor.totalPrestaciones());
        assertMoney("14812165.50", valor.totalContrato());
    }

    @Test
    void sinPuntosNiSalarioRetornaNull() {
        ContratoCalculoContext context = new ContratoCalculoContext(
                null,
                null,
                null,
                null,
                new BigDecimal("20000"),
                "invalido",
                INICIO,
                FIN,
                true);

        assertNull(strategy.calculate(context));
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(
                0,
                new BigDecimal(expected).compareTo(actual),
                () -> "esperado " + expected + " pero fue " + actual);
    }
}
