package com.gestionmedicale.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Utilitaires de gestion des dates pour l'application.
 */
public class DateUtils {

    public static final DateTimeFormatter FMT_DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FMT_DATETIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    public static final DateTimeFormatter FMT_DB = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    public static final DateTimeFormatter FMT_DB_DATETIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateUtils() {}

    /** Formate une date pour affichage (dd/MM/yyyy) */
    public static String formatDate(LocalDate date) {
        if (date == null) return "";
        return date.format(FMT_DATE);
    }

    /** Formate une date SQLite (yyyy-MM-dd) pour affichage */
    public static String formatDateSQLite(String sqlDate) {
        if (sqlDate == null || sqlDate.isBlank()) return "";
        try {
            // Gère les formats "yyyy-MM-dd" et "yyyy-MM-dd HH:mm:ss"
            if (sqlDate.length() > 10) {
                LocalDateTime dt = LocalDateTime.parse(sqlDate.substring(0, 19), FMT_DB_DATETIME);
                return dt.format(FMT_DATETIME);
            }
            return LocalDate.parse(sqlDate, FMT_DB).format(FMT_DATE);
        } catch (Exception e) {
            return sqlDate;
        }
    }

    /** Convertit une date d'affichage (dd/MM/yyyy) en format SQLite (yyyy-MM-dd) */
    public static String toSQLite(String displayDate) {
        if (displayDate == null || displayDate.isBlank()) return null;
        try {
            return LocalDate.parse(displayDate, FMT_DATE).format(FMT_DB);
        } catch (Exception e) {
            return displayDate;
        }
    }

    /** Retourne la date du jour au format SQLite */
    public static String aujourdhuiSQLite() {
        return LocalDate.now().format(FMT_DB);
    }

    /** Retourne la date+heure actuelle au format SQLite */
    public static String maintenant() {
        return LocalDateTime.now().format(FMT_DB_DATETIME);
    }

    /** Retourne le début de l'année courante */
    public static String debutAnnee() {
        return LocalDate.now().withDayOfYear(1).format(FMT_DB);
    }

    /** Retourne le début du mois courant */
    public static String debutMois() {
        return LocalDate.now().withDayOfMonth(1).format(FMT_DB);
    }
}
