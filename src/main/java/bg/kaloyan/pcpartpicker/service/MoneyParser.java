package bg.kaloyan.pcpartpicker.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;
import java.util.Optional;

@Component
public class MoneyParser {

    public Optional<Long> parseMinor(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }

        String cleaned = text.replace('\u00A0', ' ');
        int hyphenIndex = cleaned.indexOf('-');
        if (hyphenIndex > 0) {
            cleaned = cleaned.substring(0, hyphenIndex);
        }
        int doIndex = cleaned.toLowerCase().indexOf(" до");
        if (doIndex > 0) {
            cleaned = cleaned.substring(0, doIndex);
        }

        String normalized = cleaned
                .replaceAll("[^0-9,.]", "")
                .replaceAll("^[,.]+|[,.]+$", "")
                .trim();
        if (normalized.isBlank()) {
            return Optional.empty();
        }

        int lastComma = normalized.lastIndexOf(',');
        int lastDot = normalized.lastIndexOf('.');
        char decimalSeparator = decimalSeparator(normalized, lastComma, lastDot);
        String decimal = normalizeDecimal(normalized, decimalSeparator);
        if (decimal.isBlank()) {
            return Optional.empty();
        }

        try {
            BigDecimal value = new BigDecimal(decimal);
            return Optional.of(value.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).longValueExact());
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private char decimalSeparator(String normalized, int lastComma, int lastDot) {
        if (lastComma >= 0 && lastDot >= 0) {
            return lastComma > lastDot ? ',' : '.';
        }
        if (lastComma >= 0) {
            return looksLikeDecimal(normalized, lastComma) ? ',' : 0;
        }
        if (lastDot >= 0) {
            return looksLikeDecimal(normalized, lastDot) ? '.' : 0;
        }
        return 0;
    }

    private boolean looksLikeDecimal(String normalized, int separatorIndex) {
        int digitsAfter = normalized.length() - separatorIndex - 1;
        return digitsAfter > 0 && digitsAfter <= 2;
    }

    private String normalizeDecimal(String normalized, char decimalSeparator) {
        if (decimalSeparator == 0) {
            return normalized.replaceAll("[^0-9]", "");
        }
        StringBuilder builder = new StringBuilder();
        for (int index = 0; index < normalized.length(); index++) {
            char character = normalized.charAt(index);
            if (Character.isDigit(character)) {
                builder.append(character);
            } else if (character == decimalSeparator) {
                builder.append('.');
            }
        }
        return builder.toString();
    }

    public String formatBgn(Long minorUnits) {
        if (minorUnits == null) {
            Locale locale = org.springframework.context.i18n.LocaleContextHolder.getLocale();
            if ("en".equalsIgnoreCase(locale.getLanguage())) {
                return "no price";
            }
            return "няма цена";
        }
        BigDecimal value = BigDecimal.valueOf(minorUnits, 2);
        Locale locale = org.springframework.context.i18n.LocaleContextHolder.getLocale();
        if ("en".equalsIgnoreCase(locale.getLanguage())) {
            return String.format(Locale.US, "%,.2f BGN", value);
        }
        return String.format(Locale.forLanguageTag("bg-BG"), "%,.2f лв.", value);
    }

    public String formatEur(Long minorUnits) {
        if (minorUnits == null) {
            return "";
        }
        BigDecimal value = BigDecimal.valueOf(minorUnits, 2);
        return String.format(Locale.GERMANY, "%.2f €", value);
    }
}
