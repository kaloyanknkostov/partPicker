package bg.kaloyan.pcpartpicker.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class ManufacturerNormalizer {

    private static final List<String> KNOWN_MANUFACTURERS = List.of(
            "AMD", "Intel", "NVIDIA", "ASUS", "MSI", "Gigabyte", "ASRock",
            "Sapphire", "PowerColor", "Kingston", "Corsair", "G.Skill",
            "Samsung", "Crucial", "Western Digital", "WD", "Seagate",
            "Seasonic", "be quiet!", "Cooler Master", "DeepCool", "Noctua",
            "Fractal", "NZXT", "Lian Li", "LG", "Dell", "AOC", "Acer"
    );

    public String detect(String name) {
        if (name == null) {
            return null;
        }
        String lower = name.toLowerCase(Locale.ROOT);
        return KNOWN_MANUFACTURERS.stream()
                .filter(manufacturer -> lower.startsWith(manufacturer.toLowerCase(Locale.ROOT) + " ")
                        || lower.contains(" " + manufacturer.toLowerCase(Locale.ROOT) + " "))
                .findFirst()
                .orElse(firstToken(name));
    }

    public String modelFrom(String name, String manufacturer) {
        if (name == null || manufacturer == null) {
            return name;
        }
        return name.replaceFirst("(?i)^" + java.util.regex.Pattern.quote(manufacturer) + "\\s+", "").trim();
    }

    private String firstToken(String name) {
        String trimmed = name.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }
}
