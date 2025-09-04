package org.example.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Slf4j
@Component
public class DateUtils {

    private static final String DEFAULT_DATE_FORMAT = "yyyy-MM-dd";
    private static final String DEFAULT_DATETIME_FORMAT = "yyyy-MM-dd HH:mm:ss";

    public static Instant now() {
        return Instant.now();
    }

    public static LocalDate today() {
        return LocalDate.now();
    }

    public static LocalDateTime nowLocal() {
        return LocalDateTime.now();
    }

    public static LocalDateTime instantToLocalDateTime(Instant instant) {
        return instant != null ? LocalDateTime.ofInstant(instant, ZoneId.systemDefault()) : null;
    }

    public static Instant localDateTimeToInstant(LocalDateTime localDateTime) {
        return localDateTime != null ? localDateTime.atZone(ZoneId.systemDefault()).toInstant() : null;
    }

    public static Instant dateToInstant(Date date) {
        return date != null ? date.toInstant() : null;
    }

    public static Date instantToDate(Instant instant) {
        return instant != null ? Date.from(instant) : null;
    }

    public static String formatInstant(Instant instant, String pattern) {
        if (instant == null) return null;
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern).withZone(ZoneId.systemDefault());
            return formatter.format(instant);
        } catch (Exception e) {
            log.warn("Failed to format instant with pattern: {}", pattern, e);
            return instant.toString();
        }
    }

    public static String formatInstantToDate(Instant instant) {
        return formatInstant(instant, DEFAULT_DATE_FORMAT);
    }

    public static String formatInstantToDateTime(Instant instant) {
        return formatInstant(instant, DEFAULT_DATETIME_FORMAT);
    }

    public static LocalDate parseLocalDate(String dateString, String pattern) {
        if (dateString == null || dateString.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateString, DateTimeFormatter.ofPattern(pattern));
        } catch (Exception e) {
            log.warn("Failed to parse date string: {} with pattern: {}", dateString, pattern, e);
            return null;
        }
    }

    public static long daysBetween(Instant startInstant, Instant endInstant) {
        return (startInstant == null || endInstant == null) ? 0 : ChronoUnit.DAYS.between(startInstant, endInstant);
    }
}