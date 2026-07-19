package bg.kaloyan.pcpartpicker.web.api;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.service.ProductCatalogService;
import bg.kaloyan.pcpartpicker.service.UrlPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class ProductApiController {
    private static final int MAX_PAGE = 500;
    private static final int MAX_QUERY_LENGTH = 120;

    private final ProductCatalogService catalogService;

    public ProductApiController(ProductCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/api/parts")
    public Page<ProductSummaryDto> parts(
            @RequestParam(required = false) PartCategory category,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page
    ) {
        return catalogService.search(category, cleanQuery(q), PageRequest.of(clampPage(page), 20, Sort.by(Sort.Order.asc("lowestPriceBgnMinor").nullsLast())))
                .map(ProductSummaryDto::from);
    }

    @GetMapping("/api/parts/{id}")
    public ProductDetailDto product(@PathVariable Long id) {
        return ProductDetailDto.from(catalogService.getProduct(id));
    }

    public record ProductSummaryDto(
            Long id,
            PartCategory category,
            String name,
            String manufacturer,
            Long lowestPriceBgnMinor,
            String sourceUrl,
            String imageUrl
    ) {
        static ProductSummaryDto from(Product product) {
            return new ProductSummaryDto(
                    product.getId(),
                    product.getCategory(),
                    product.getName(),
                    product.getManufacturer(),
                    product.getLowestPriceBgnMinor(),
                    UrlPolicy.safeHttpUrl(product.getSourceUrl()).orElse(null),
                    product.imageOrPlaceholder()
            );
        }
    }

    public record ProductDetailDto(
            Long id,
            PartCategory category,
            String name,
            String manufacturer,
            String model,
            Long lowestPriceBgnMinor,
            Map<String, String> specs,
            List<OfferDto> offers
    ) {
        static ProductDetailDto from(Product product) {
            return new ProductDetailDto(
                    product.getId(),
                    product.getCategory(),
                    product.getName(),
                    product.getManufacturer(),
                    product.getModel(),
                    product.getLowestPriceBgnMinor(),
                    product.specMap(),
                    product.getOffers().stream().map(OfferDto::from).toList()
            );
        }
    }

    public record OfferDto(String merchant, Long priceBgnMinor, Long priceEurMinor, String offerUrl) {
        static OfferDto from(bg.kaloyan.pcpartpicker.domain.Offer offer) {
            return new OfferDto(
                    offer.getMerchant().getName(),
                    offer.getPriceBgnMinor(),
                    offer.getPriceEurMinor(),
                    offer.safeOfferUrl().orElse(null)
            );
        }
    }

    private int clampPage(int page) {
        return Math.max(0, Math.min(page, MAX_PAGE));
    }

    private String cleanQuery(String query) {
        if (query == null) {
            return "";
        }
        String trimmed = query.trim();
        return trimmed.length() <= MAX_QUERY_LENGTH ? trimmed : trimmed.substring(0, MAX_QUERY_LENGTH);
    }
}
