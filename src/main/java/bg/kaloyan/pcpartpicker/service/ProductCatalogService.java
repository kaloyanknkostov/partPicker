package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.BuildItem;
import bg.kaloyan.pcpartpicker.domain.PcBuild;
import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.TreeMap;

@Service
public class ProductCatalogService {
    private static final int MAX_QUERY_LENGTH = 120;

    private final ProductRepository productRepository;
    private final CompatibilityService compatibilityService;

    public ProductCatalogService(ProductRepository productRepository, CompatibilityService compatibilityService) {
        this.productRepository = productRepository;
        this.compatibilityService = compatibilityService;
    }

    @Transactional(readOnly = true)
    public Page<Product> search(PartCategory category, String query, Pageable pageable) {
        return productRepository.findAll((root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (category != null) {
                predicates.add(criteriaBuilder.equal(root.get("category"), category));
            }
            if (query != null && !query.isBlank()) {
                String like = "%" + normalizeQuery(query) + "%";
                Predicate nameMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), like);
                Predicate manufacturerMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("manufacturer")), like);
                Predicate modelMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), like);
                predicates.add(criteriaBuilder.or(nameMatches, manufacturerMatches, modelMatches));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        }, pageable);
    }
 
    @Transactional(readOnly = true)
    public Page<Product> search(PartCategory category, String query, Pageable pageable, boolean compatibleOnly, PcBuild build) {
        return search(category, query, pageable, compatibleOnly, build, null, null, null, null);
    }
 
    @Transactional(readOnly = true)
    public Page<Product> search(
            PartCategory category,
            String query,
            Pageable pageable,
            boolean compatibleOnly,
            PcBuild build,
            org.springframework.util.MultiValueMap<String, String> filters,
            Double minPrice,
            Double maxPrice,
            String sort
    ) {
        if (category == null) {
            return search(category, query, pageable);
        }

        List<Product> candidates = productRepository.findAll((root, criteriaQuery, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("category"), category));
            if (query != null && !query.isBlank()) {
                String like = "%" + normalizeQuery(query) + "%";
                Predicate nameMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), like);
                Predicate manufacturerMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("manufacturer")), like);
                Predicate modelMatches = criteriaBuilder.like(criteriaBuilder.lower(root.get("model")), like);
                predicates.add(criteriaBuilder.or(nameMatches, manufacturerMatches, modelMatches));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        }, pageable.getSort());

        List<Product> filtered = new ArrayList<>();
        Long minBgn = minPrice != null ? Math.round(minPrice * 100) : null;
        Long maxBgn = maxPrice != null ? Math.round(maxPrice * 100) : null;

        for (Product product : candidates) {
            product.getSpecs().size();

            if (minBgn != null && (product.getLowestPriceBgnMinor() == null || product.getLowestPriceBgnMinor() < minBgn)) {
                continue;
            }
            if (maxBgn != null && (product.getLowestPriceBgnMinor() == null || product.getLowestPriceBgnMinor() > maxBgn)) {
                continue;
            }

            if (compatibleOnly && build != null && !build.getItems().isEmpty()) {
                if (!isCompatible(build, product)) {
                    continue;
                }
            }

            boolean matchesFilters = true;
            if (filters != null) {
                for (Map.Entry<String, List<String>> entry : filters.entrySet()) {
                    String key = entry.getKey();
                    List<String> values = entry.getValue();
                    if (values == null || values.isEmpty()) {
                        continue;
                    }
                    if (List.of("q", "category", "sort", "page", "compatible", "minPrice", "maxPrice").contains(key)) {
                        continue;
                    }

                    if (key.equals("manufacturer")) {
                        String m = product.getManufacturer();
                        if (m == null || !containsIgnoreCase(values, m)) {
                            matchesFilters = false;
                            break;
                        }
                    } else {
                        String specVal = product.specValue(key).orElse(null);
                        if (specVal == null || !matchesSpec(specVal, values)) {
                            matchesFilters = false;
                            break;
                        }
                    }
                }
            }

            if (matchesFilters) {
                filtered.add(product);
            }
        }

        if (sort != null) {
            switch (sort) {
                case "socket_asc" -> filtered.sort(java.util.Comparator.comparing(
                        p -> p.specValue("socket").orElse(""),
                        String.CASE_INSENSITIVE_ORDER
                ));
                case "socket_desc" -> filtered.sort(java.util.Comparator.comparing(
                        (Product p) -> p.specValue("socket").orElse(""),
                        String.CASE_INSENSITIVE_ORDER
                ).reversed());
                case "cores_asc" -> filtered.sort(java.util.Comparator.comparingInt(
                        p -> parseIntegerSpec(p.specValue("cores").orElse(""))
                ));
                case "cores_desc" -> filtered.sort(java.util.Comparator.comparingInt(
                        (Product p) -> parseIntegerSpec(p.specValue("cores").orElse(""))
                ).reversed());
                case "tdp_watts_asc", "tdp_asc" -> filtered.sort(java.util.Comparator.comparingInt(
                        p -> parseIntegerSpec(p.specValue("tdp_watts").orElse(""))
                ));
                case "tdp_watts_desc", "tdp_desc" -> filtered.sort(java.util.Comparator.comparingInt(
                        (Product p) -> parseIntegerSpec(p.specValue("tdp_watts").orElse(""))
                ).reversed());
            }
        }

        long offset = pageable.getOffset();
        if (offset >= filtered.size()) {
            return new org.springframework.data.domain.PageImpl<>(
                    List.of(),
                    pageable,
                    filtered.size()
            );
        }
        int start = (int) offset;
        int end = Math.min((start + pageable.getPageSize()), filtered.size());

        List<Product> pageList = List.of();
        if (start < filtered.size()) {
            pageList = filtered.subList(start, end);
        }

        return new org.springframework.data.domain.PageImpl<>(
                pageList,
                pageable,
                filtered.size()
        );
    }
 
    private boolean isCompatible(PcBuild build, Product candidate) {
        PcBuild tempBuild = new PcBuild(build.getSessionId());
        for (BuildItem item : build.getItems()) {
            if (item.getCategory() != candidate.getCategory()) {
                item.getProduct().getSpecs().size();
                tempBuild.replaceCategory(item.getProduct());
            }
        }
        tempBuild.replaceCategory(candidate);
 
        List<CompatibilityIssue> issues = compatibilityService.inspect(tempBuild);
        for (CompatibilityIssue issue : issues) {
            if (issue.severity() == CompatibilitySeverity.WARNING) {
                return false;
            }
        }
        return true;
    }

    private boolean containsIgnoreCase(List<String> list, String value) {
        String lower = value.toLowerCase(Locale.ROOT).trim();
        for (String item : list) {
            if (item.toLowerCase(Locale.ROOT).trim().equals(lower)) {
                return true;
            }
        }
        return false;
    }

    private boolean matchesSpec(String productSpecValue, List<String> selectedValues) {
        if (productSpecValue == null) {
            return false;
        }
        String normalizedProduct = productSpecValue.toLowerCase(Locale.ROOT);
        for (String sel : selectedValues) {
            String normalizedSel = sel.toLowerCase(Locale.ROOT);
            if (normalizedProduct.contains(normalizedSel)) {
                return true;
            }
        }
        return false;
    }

    @Transactional(readOnly = true)
    public Map<String, Map<String, Integer>> getAvailableFilters(PartCategory category) {
        List<Product> allProducts = productRepository.findAll((root, criteriaQuery, criteriaBuilder) ->
            criteriaBuilder.equal(root.get("category"), category)
        );

        Map<String, Map<String, Integer>> filters = new LinkedHashMap<>();
        List<String> specKeys = getFilterKeysForCategory(category);

        Map<String, Integer> manufacturerCounts = new TreeMap<>();
        for (Product p : allProducts) {
            String m = p.getManufacturer();
            if (m != null && !m.isBlank()) {
                manufacturerCounts.put(m, manufacturerCounts.getOrDefault(m, 0) + 1);
            }
        }
        if (!manufacturerCounts.isEmpty()) {
            filters.put("manufacturer", manufacturerCounts);
        }

        for (String specKey : specKeys) {
            Map<String, Integer> specCounts = new TreeMap<>(new NumericStringComparator());
            for (Product p : allProducts) {
                p.getSpecs().size();
                String val = p.specValue(specKey).orElse(null);
                if (val != null && !val.isBlank()) {
                    if (specKey.equals("supported_sockets") || specKey.equals("motherboard_support")) {
                        for (String subVal : val.split("[,;/]+")) {
                            String trimmed = subVal.trim();
                            if (!trimmed.isBlank()) {
                                specCounts.put(trimmed, specCounts.getOrDefault(trimmed, 0) + 1);
                            }
                        }
                    } else {
                        specCounts.put(val, specCounts.getOrDefault(val, 0) + 1);
                    }
                }
            }
            if (!specCounts.isEmpty()) {
                filters.put(specKey, specCounts);
            }
        }

        return filters;
    }

    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.context.MessageSource messageSource;

    public List<String> getFilterKeysForCategory(PartCategory category) {
        return switch (category) {
            case CPU -> List.of("socket", "cores", "tdp_watts");
            case GPU -> List.of("memory", "tdp_watts");
            case MOTHERBOARD -> List.of("socket", "form_factor", "memory_type");
            case RAM -> List.of("memory_type", "capacity", "speed_mhz");
            case STORAGE -> List.of("capacity", "interface");
            case PSU -> List.of("wattage", "efficiency");
            case CASE -> List.of("motherboard_support");
            case COOLER -> List.of("supported_sockets");
            case MONITOR -> List.of("resolution", "refresh_rate");
        };
    }

    public String getFilterLabel(String key) {
        try {
            return messageSource.getMessage("spec." + key, null, org.springframework.context.i18n.LocaleContextHolder.getLocale());
        } catch (org.springframework.context.NoSuchMessageException e) {
            return switch (key) {
                case "manufacturer" -> org.springframework.context.i18n.LocaleContextHolder.getLocale().getLanguage().equalsIgnoreCase("en") ? "Manufacturer" : "Производител";
                case "socket" -> "Сокет";
                case "cores" -> "Ядра";
                case "tdp_watts" -> "TDP (W)";
                case "memory" -> "Памет";
                case "form_factor" -> "Форм-фактор";
                case "memory_type" -> "Тип памет";
                case "capacity" -> "Капацитет";
                case "speed_mhz" -> "Честота (MHz)";
                case "interface" -> "Интерфейс";
                case "wattage" -> "Мощност (W)";
                case "efficiency" -> "Ефективност";
                case "motherboard_support" -> "Поддържани дънни платки";
                case "supported_sockets" -> "Поддържани сокети";
                case "resolution" -> "Резолюция";
                case "refresh_rate" -> "Честота на опресняване";
                default -> key;
            };
        }
    }

    private static class NumericStringComparator implements java.util.Comparator<String> {
        @Override
        public int compare(String s1, String s2) {
            try {
                double d1 = Double.parseDouble(s1.replaceAll("[^0-9.]", ""));
                double d2 = Double.parseDouble(s2.replaceAll("[^0-9.]", ""));
                return Double.compare(d1, d2);
            } catch (Exception e) {
                return s1.compareTo(s2);
            }
        }
    }

    private int parseIntegerSpec(String val) {
        if (val == null || val.isBlank()) {
            return 0;
        }
        try {
            String digits = val.replaceAll("[^0-9]", "");
            if (digits.isEmpty()) {
                return 0;
            }
            return Integer.parseInt(digits);
        } catch (Exception e) {
            return 0;
        }
    }

    private String normalizeQuery(String query) {
        String normalized = query.toLowerCase(Locale.ROOT).trim();
        return normalized.length() <= MAX_QUERY_LENGTH ? normalized : normalized.substring(0, MAX_QUERY_LENGTH);
    }

    @Transactional(readOnly = true)
    public Product getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));
        product.getSpecs().size();
        product.getOffers().size();
        product.getOffers().forEach(offer -> offer.getMerchant().getName());
        return product;
    }
}
