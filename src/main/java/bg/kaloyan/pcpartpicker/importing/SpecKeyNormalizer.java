package bg.kaloyan.pcpartpicker.importing;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;

@Component
public class SpecKeyNormalizer {

    private static final Map<String, String> KNOWN_KEYS = Map.ofEntries(
            Map.entry("socket", "socket"),
            Map.entry("сокет", "socket"),
            Map.entry("processor socket", "socket"),
            Map.entry("memory type", "memory_type"),
            Map.entry("тип памет", "memory_type"),
            Map.entry("ram type", "memory_type"),
            Map.entry("form factor", "form_factor"),
            Map.entry("форм фактор", "form_factor"),
            Map.entry("motherboard support", "motherboard_support"),
            Map.entry("поддържани дънни платки", "motherboard_support"),
            Map.entry("tdp", "tdp_watts"),
            Map.entry("tdp watts", "tdp_watts"),
            Map.entry("консумация", "tdp_watts"),
            Map.entry("recommended psu", "recommended_psu_watts"),
            Map.entry("препоръчително захранване", "recommended_psu_watts"),
            Map.entry("wattage", "wattage"),
            Map.entry("мощност", "wattage"),
            Map.entry("interface", "interface"),
            Map.entry("интерфейс", "interface"),
            Map.entry("supported sockets", "supported_sockets"),
            Map.entry("поддържани сокети", "supported_sockets")
    );

    public String normalize(String rawKey) {
        String cleaned = rawKey == null ? "" : rawKey.toLowerCase(Locale.ROOT)
                .replace(':', ' ')
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isBlank()) {
            return "";
        }
        return KNOWN_KEYS.getOrDefault(cleaned, cleaned.replaceAll("[^a-zа-я0-9]+", "_").replaceAll("^_|_$", ""));
    }
}
