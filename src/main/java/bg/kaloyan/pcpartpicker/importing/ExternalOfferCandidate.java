package bg.kaloyan.pcpartpicker.importing;

public record ExternalOfferCandidate(
        String merchantName,
        String merchantUrl,
        String title,
        Long priceBgnMinor,
        Long priceEurMinor,
        String availability,
        String deliveryInfo,
        String offerUrl
) {
}
