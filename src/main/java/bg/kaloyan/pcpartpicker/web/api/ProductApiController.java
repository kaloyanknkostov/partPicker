package bg.kaloyan.pcpartpicker.web.api;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.service.ProductCatalogService;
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
        return catalogService.search(category, q, PageRequest.of(Math.max(page, 0), 20, Sort.by(Sort.Order.asc("lowestPriceBgnMinor").nullsLast())))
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
                    product.getSourceUrl(),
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
                    offer.getOfferUrl()
            );
        }
    }
}
