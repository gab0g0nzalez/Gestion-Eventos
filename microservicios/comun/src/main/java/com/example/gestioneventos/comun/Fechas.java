package com.example.gestioneventos.comun;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Fechas como texto ISO (AAAA-MM-DD y HH:MM), igual que en la app móvil. */
public final class Fechas {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Pattern HORARIO =
            Pattern.compile("^([01]\\d|2[0-3]):[0-5]\\d\\s*-\\s*([01]\\d|2[0-3]):[0-5]\\d$");

    private Fechas() {
    }

    public static String hoy() {
        return LocalDate.now().toString();
    }

    public static String ahora() {
        return LocalDateTime.now().format(FECHA_HORA);
    }

    public static String sumarDias(String fecha, int dias) {
        return LocalDate.parse(fecha).plusDays(dias).toString();
    }

    public static boolean esValida(String fecha) {
        if (fecha == null) {
            return false;
        }
        try {
            LocalDate.parse(fecha);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    public static boolean esHorarioValido(String horario) {
        return horario != null && HORARIO.matcher(horario.trim()).matches();
    }
}
