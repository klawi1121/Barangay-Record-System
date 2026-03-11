package utils;

import java.time.format.*;
import java.time.*;

public class DateUtils {
// Formatter for display purposes (MM-DD-YYYY) - getter through public access
    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("MM-dd-yyyy");
    // Formatter for display with time - getter through public access
    private static final DateTimeFormatter DISPLAY_FORMAT_TIME = DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm");
    // Formatter for storage (ISO format) - getter through public access
    private static final DateTimeFormatter STORAGE_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE;
    
    // Method to format LocalDate for display
    public static String formatDisplay(LocalDate date) {
        return date != null ? date.format(DISPLAY_FORMAT) : "";
    }
    
    // Method to format LocalDateTime for display
    public static String formatDisplay(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DISPLAY_FORMAT_TIME) : "";
    }
    
    // Method to parse date string from display format
    // Includes error handling and fallback to storage format
    public static LocalDate parseDisplay(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) return null;
        try {
            return LocalDate.parse(dateStr, DISPLAY_FORMAT);
        } catch (DateTimeParseException e) {
            try {
                return LocalDate.parse(dateStr, STORAGE_FORMAT);
            } catch (DateTimeParseException ex) {
                throw new DateTimeParseException("Invalid date format. Please use MM-DD-YYYY", dateStr, 0);
            }
        }
    }
    
    // Method to format LocalDate for storage
    public static String formatStorage(LocalDate date) {
        return date != null ? date.format(STORAGE_FORMAT) : "";
    }
}
