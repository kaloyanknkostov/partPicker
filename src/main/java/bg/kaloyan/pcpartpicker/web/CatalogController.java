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
    private static final int MAX_PAGE = 500;
    private static final int MAX_QUERY_LENGTH = 120;
    private static final int MAX_FILTER_VALUES = 20;
    private static final int MAX_FILTER_VALUE_LENGTH = 120;
    private static final java.util.Set<String> ALLOWED_SORTS = java.util.Set.of(
            "name", "name_asc", "name_desc",
            "rating", "rating_asc", "rating_desc",
            "price", "price_asc", "price_desc",
            "newest", "socket_asc", "socket_desc",
            "cores_asc", "cores_desc",
            "tdp_watts_asc", "tdp_watts_desc",
            "tdp_asc", "tdp_desc"
    );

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
        String cleanQuery = cleanQuery(q);
        String cleanSort = cleanSort(sort);
        int cleanPage = clampPage(page);
        Double cleanMinPrice = cleanPrice(minPrice);
        Double cleanMaxPrice = cleanPrice(maxPrice);
        MultiValueMap<String, String> filteredParams = safeParams(allParams, category, cleanQuery, cleanSort, compatible, cleanMinPrice, cleanMaxPrice);

        bg.kaloyan.pcpartpicker.domain.PcBuild build = buildService.currentBuild(session.getId());
        Page<Product> products = catalogService.search(
                category, cleanQuery, PageRequest.of(cleanPage, 12, sort(cleanSort)),
                compatible, build, filteredParams, cleanMinPrice, cleanMaxPrice, cleanSort
        );
        model.addAttribute("products", products);
        model.addAttribute("categories", PartCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("query", cleanQuery);
        model.addAttribute("sort", cleanSort);
        model.addAttribute("compatible", compatible);
        model.addAttribute("minPrice", cleanMinPrice);
        model.addAttribute("maxPrice", cleanMaxPrice);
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

    private String cleanSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return "price";
        }
        return ALLOWED_SORTS.contains(sort) ? sort : "price";
    }

    private Double cleanPrice(Double price) {
        if (price == null || price.isNaN() || price.isInfinite() || price < 0) {
            return null;
        }
        return Math.min(price, 1_000_000D);
    }

    private MultiValueMap<String, String> safeParams(
            MultiValueMap<String, String> params,
            PartCategory category,
            String query,
            String sort,
            boolean compatible,
            Double minPrice,
            Double maxPrice
    ) {
        MultiValueMap<String, String> safe = new LinkedMultiValueMap<>();
        if (category != null) {
            safe.add("category", category.name());
        }
        if (query != null && !query.isBlank()) {
            safe.add("q", query);
        }
        if (sort != null && !sort.isBlank()) {
            safe.add("sort", sort);
        }
        if (compatible) {
            safe.add("compatible", "true");
        }
        if (minPrice != null) {
            safe.add("minPrice", minPrice.toString());
        }
        if (maxPrice != null) {
            safe.add("maxPrice", maxPrice.toString());
        }
        if (category == null || params == null) {
            return safe;
        }

        java.util.Set<String> allowedFilters = new java.util.HashSet<>(catalogService.getFilterKeysForCategory(category));
        allowedFilters.add("manufacturer");
        for (var entry : params.entrySet()) {
            if (!allowedFilters.contains(entry.getKey())) {
                continue;
            }
            int added = 0;
            for (String value : entry.getValue()) {
                if (value == null || value.isBlank() || value.length() > MAX_FILTER_VALUE_LENGTH) {
                    continue;
                }
                safe.add(entry.getKey(), value.trim());
                added++;
                if (added >= MAX_FILTER_VALUES) {
                    break;
                }
            }
        }
        return safe;
    }
}
