
package co.edu.unipamplona.ciadti.rvd.report;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ResolucionVinculacionPdfFormat {

    private static final Locale LOCALE_ES = Locale.forLanguageTag("es-CO");

    private static final DateTimeFormatter DATE_HEADER = DateTimeFormatter.ofPattern("dd MMM. yyyy", LOCALE_ES);

    private static final DateTimeFormatter DATE_LONG = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", LOCALE_ES);

    private static final DecimalFormat NUMBER;

    static {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(LOCALE_ES);
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');

        NUMBER = new DecimalFormat("#,##0.##", symbols);
    }

    public String text(String value) {
        return value != null ? value : "";
    }

    public String dateHeader(LocalDate value) {
        return value != null
            ? value.format(DATE_HEADER).toUpperCase(LOCALE_ES)
            : "";
    }

    public String dateLong(LocalDate value) {
        return value != null
            ? value.format(DATE_LONG)
            : "";
    }

    public String dayOfMonth(LocalDate value) {
        if (value == null) {
            return "";
        }

        return value.getDayOfMonth() == 1
            ? "al primer día"
            : "a los " + value.getDayOfMonth() + " días";
    }

    public String number(BigDecimal value) {
        return value != null ? NUMBER.format(value) : "";
    }

    public String entero(Number value) {
        return value != null ? String.valueOf(value.longValue()) : "0";
    }
}