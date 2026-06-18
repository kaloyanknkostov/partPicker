package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.SourceType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ExternalProductCandidate(
        SourceType source,
        String sourceProductId,
        PartCategory category,
        String name,
        String manufacturer,
        String model,
        String sourceUrl,
        String imageUrl,
        Long priceBgnMinor,
        Long priceEurMinor,
        BigDecimal rating,
        Integer shopCount,
        Map<String, String> specs,
        List<ExternalOfferCandidate> offers
) {
}
