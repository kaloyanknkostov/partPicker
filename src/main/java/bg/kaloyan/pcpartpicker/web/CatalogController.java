package bg.kaloyan.pcpartpicker.web;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.service.BuildService;
import bg.kaloyan.pcpartpicker.service.ProductCatalogService;
import jakarta.servlet.http.HttpSession;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class CatalogController {

    private final ProductCatalogService catalogService;
    private final BuildService buildService;

    public CatalogController(ProductCatalogService catalogService, BuildService buildService) {
        this.catalogService = catalogService;
        this.buildService = buildService;
    }



    @GetMapping("/parts")
    public String parts(
            @RequestParam(required = false) PartCategory category,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "price") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "false") boolean compatible,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam org.springframework.util.MultiValueMap<String, String> allParams,
            @RequestHeader(name = "HX-Request", required = false) String hxRequest,
            HttpSession session,
            Model model
    ) {
        // Strip 'lang' from allParams so it is not treated as a product spec filter
        MultiValueMap<String, String> filteredParams = new LinkedMultiValueMap<>(allParams);
        filteredParams.remove("lang");

        bg.kaloyan.pcpartpicker.domain.PcBuild build = buildService.currentBuild(session.getId());
        Page<Product> products = catalogService.search(
                category, q, PageRequest.of(Math.max(page, 0), 12, sort(sort)),
                compatible, build, filteredParams, minPrice, maxPrice, sort
        );
        model.addAttribute("products", products);
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("query", q);
        model.addAttribute("sort", sort);
        model.addAttribute("compatible", compatible);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("allParams", filteredParams);
        model.addAttribute("buildSummary", buildService.currentSummary(session.getId()));

        if (category != null) {
            model.addAttribute("availableFilters", catalogService.getAvailableFilters(category));
            model.addAttribute("filterService", catalogService);
        }

        if ("true".equalsIgnoreCase(hxRequest)) {
            return "fragments/product-list :: productList";
        }
        return "parts";
    }

    @GetMapping("/parts/{id}")
    public String product(@PathVariable Long id, HttpSession session, Model model) {
        model.addAttribute("product", catalogService.getProduct(id));
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("buildSummary", buildService.currentSummary(session.getId()));
        return "product-detail";
    }

    private Sort sort(String sort) {
        if (sort == null) {
            return Sort.by(Sort.Order.asc("lowestPriceBgnMinor").nullsLast(), Sort.Order.asc("name"));
        }
        return switch (sort) {
            case "name", "name_asc" -> Sort.by("name").ascending();
            case "name_desc" -> Sort.by("name").descending();
            case "rating", "rating_asc" -> Sort.by(Sort.Order.desc("rating").nullsLast());
            case "rating_desc" -> Sort.by(Sort.Order.asc("rating").nullsLast());
            case "price", "price_asc" -> Sort.by(Sort.Order.asc("lowestPriceBgnMinor").nullsLast(), Sort.Order.asc("name"));
            case "price_desc" -> Sort.by(Sort.Order.desc("lowestPriceBgnMinor").nullsLast(), Sort.Order.asc("name"));
            case "newest" -> Sort.by("lastImportedAt").descending();
            default -> Sort.by(Sort.Order.asc("lowestPriceBgnMinor").nullsLast(), Sort.Order.asc("name"));
        };
    }
}
