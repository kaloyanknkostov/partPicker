package bg.kaloyan.pcpartpicker.domain;

import java.util.Arrays;

public enum PartCategory {
    CPU("Процесори", "CPU", "/images/placeholder-cpu.svg"),
    MOTHERBOARD("Дънни платки", "Motherboard", "/images/placeholder-motherboard.svg"),
    GPU("Видео карти", "GPU", "/images/placeholder-gpu.svg"),
    RAM("RAM памет", "RAM", "/images/placeholder-ram.svg"),
    STORAGE("SSD и дискове", "Storage", "/images/placeholder-storage.svg"),
    PSU("Захранвания", "PSU", "/images/placeholder-psu.svg"),
    CASE("Кутии", "Case", "/images/placeholder-case.svg"),
    COOLER("Охлаждане", "Cooler", "/images/placeholder-cooler.svg"),
    MONITOR("Монитори", "Monitor", "/images/placeholder-monitor.svg");

    private final String labelBg;
    private final String labelEn;
    private final String placeholderImage;

    PartCategory(String labelBg, String labelEn, String placeholderImage) {
        this.labelBg = labelBg;
        this.labelEn = labelEn;
        this.placeholderImage = placeholderImage;
    }

    public String labelBg() {
        return labelBg;
    }

    public String labelEn() {
        return labelEn;
    }

    public String label() {
        java.util.Locale locale = org.springframework.context.i18n.LocaleContextHolder.getLocale();
        if ("en".equalsIgnoreCase(locale.getLanguage())) {
            return labelEn;
        }
        return labelBg;
    }

    public String placeholderImage() {
        return placeholderImage;
    }

    public static PartCategory fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Arrays.stream(values())
                .filter(category -> category.name().equalsIgnoreCase(value)
                        || category.labelEn.equalsIgnoreCase(value)
                        || category.labelBg.equalsIgnoreCase(value))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown part category: " + value));
    }
}
