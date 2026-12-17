package com.mipedido.escritorio.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Formatos de moneda (pesos colombianos) y fecha que usa toda la app. */
public final class Formato {

    private static final Locale ES_CO = Locale.of("es", "CO");
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", ES_CO);
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm", ES_CO);

    private Formato() {
    }

    /** 9000.00 → "$ 9.000". Sin decimales, como el panel web. */
    public static String moneda(BigDecimal valor) {
        if (valor == null) {
            return "$ 0";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(ES_CO);
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("#,##0", simbolos);
        return "$ " + formato.format(valor.setScale(0, RoundingMode.HALF_UP));
    }

    /** "2026-12-07T10:15:00-05:00" → "07 dic 2026, 10:15" en la zona horaria del equipo. */
    public static String fecha(String iso) {
        return conFormato(iso, FECHA);
    }

    public static String hora(String iso) {
        return conFormato(iso, HORA);
    }

    private static String conFormato(String iso, DateTimeFormatter formato) {
        if (iso == null || iso.isBlank()) {
            return "";
        }
        try {
            return OffsetDateTime.parse(iso)
                    .atZoneSameInstant(ZoneId.systemDefault())
                    .format(formato)
                    .replace(".", "");
        } catch (DateTimeParseException e) {
            return iso;
        }
    }
}
