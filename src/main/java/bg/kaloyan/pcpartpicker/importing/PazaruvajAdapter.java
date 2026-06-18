package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import bg.kaloyan.pcpartpicker.service.ManufacturerNormalizer;
import bg.kaloyan.pcpartpicker.service.MoneyParser;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PazaruvajAdapter implements SourceAdapter {

    private static final Pattern PRODUCT_ID_PATTERN = Pattern.compile("pP(\\d+)");
    private static final Pattern RATING_PATTERN = Pattern.compile("[0-9]+(?:[.,][0-9]+)?");
    private static final Pattern INTEGER_PATTERN = Pattern.compile("[0-9]+");

    private final PazaruvajSourceProperties properties;
    private final MoneyParser moneyParser;
    private final ManufacturerNormalizer manufacturerNormalizer;
    private final SpecKeyNormalizer specKeyNormalizer;

    public PazaruvajAdapter(
            PazaruvajSourceProperties properties,
            MoneyParser moneyParser,
            ManufacturerNormalizer manufacturerNormalizer,
            SpecKeyNormalizer specKeyNormalizer
    ) {
        this.properties = properties;
        this.moneyParser = moneyParser;
        this.manufacturerNormalizer = manufacturerNormalizer;
        this.specKeyNormalizer = specKeyNormalizer;
    }

    @Override
    public SourceType sourceType() {
        return SourceType.PAZARUVAJ;
    }

    @Override
    public List<ExternalProductCandidate> fetchProducts(PartCategory category, int limit) throws IOException, InterruptedException {
        String categoryUrl = properties.getCategoryUrls().get(category);
        if (categoryUrl == null || categoryUrl.isBlank()) {
            return List.of();
        }
        
        List<ExternalProductCandidate> allProducts = new ArrayList<>();
        int currentPage = 1;
        
        while (allProducts.size() < limit) {
            String url = categoryUrl;
            if (currentPage > 1) {
                String separator = categoryUrl.endsWith("/") ? "" : "/";
                url = categoryUrl + separator + "f:p:" + (currentPage - 1) + "/";
            }
            
            Document document;
            try {
                document = Jsoup.connect(url)
                        .userAgent(properties.getUserAgent())
                        .referrer("https://www.pazaruvaj.com/")
                        .timeout((int) properties.getTimeout().toMillis())
                        .get();
            } catch (IOException e) {
                // Out of bounds page or network issue - stop pagination
                break;
            }
            
            int needed = limit - allProducts.size();
            List<ExternalProductCandidate> pageProducts = parseCategory(document, category, needed);
            if (pageProducts.isEmpty()) {
                break;
            }
            
            allProducts.addAll(pageProducts);
            currentPage++;
            
            sleepPolitely(properties.getDelay());
        }
        
        return allProducts;
    }

    List<ExternalProductCandidate> parseCategory(Document document, PartCategory category, int limit) {
        List<ExternalProductCandidate> candidates = new ArrayList<>();
        for (Element card : candidateCards(document)) {
            parseCard(card, category, document.baseUri()).ifPresent(candidates::add);
            if (candidates.size() >= limit) {
                break;
            }
        }
        return candidates;
    }

    private Elements candidateCards(Document document) {
        Elements cards = document.select("[data-product-id], article, .product-box, .product-card, .product-list-item, li:has(a[href*=pP])");
        if (!cards.isEmpty()) {
            return cards;
        }
        Elements links = document.select("a[href*=pP]");
        Elements parents = new Elements();
        for (Element link : links) {
            Element parent = link.parent();
            for (int depth = 0; parent != null && depth < 3; depth++) {
                if (parent.text().matches(".*\\d+[\\s,.]*\\d*\\s*(лв\\.|лв|BGN|€).*")) {
                    parents.add(parent);
                    break;
                }
                parent = parent.parent();
            }
        }
        return parents;
    }

    private Optional<ExternalProductCandidate> parseCard(Element card, PartCategory category, String baseUri) {
        String name = firstText(card,
                "[itemprop=name]",
                ".product-name",
                ".name",
                "h2",
                "h3",
                "a[title]");
        if (name.isBlank()) {
            Element linkWithTitle = card.selectFirst("a[title]");
            name = linkWithTitle == null ? "" : linkWithTitle.attr("title").trim();
        }
        if (name.isBlank()) {
            return Optional.empty();
        }

        Element link = card.selectFirst("a[href*=pP], a[href*=/p/], a[href]");
        String sourceUrl = link == null ? baseUri : link.absUrl("href");
        String sourceProductId = productId(card, sourceUrl);
        String imageUrl = imageUrl(card);
        Long priceBgn = moneyParser.parseMinor(firstText(card, ".price", "[class*=price]", "[itemprop=price]")).orElse(null);
        Integer shopCount = parseInteger(firstText(card, ".shop-count", ".offers-count", "[class*=shop]")).orElse(null);
        BigDecimal rating = parseRating(firstText(card, ".rating", "[class*=rating]", "[itemprop=ratingValue]")).orElse(null);
        Map<String, String> specs = parseSpecs(card);
        String manufacturer = manufacturerNormalizer.detect(name);
        String model = manufacturerNormalizer.modelFrom(name, manufacturer);
        List<ExternalOfferCandidate> offers = priceBgn == null
                ? List.of()
                : List.of(new ExternalOfferCandidate("Pazaruvaj", "https://www.pazaruvaj.com/", name, priceBgn, null, "импортирана цена", null, sourceUrl));

        return Optional.of(new ExternalProductCandidate(
                SourceType.PAZARUVAJ,
                sourceProductId,
                category,
                name,
                manufacturer,
                model,
                sourceUrl,
                imageUrl,
                priceBgn,
                null,
                rating,
                shopCount,
                specs,
                offers
        ));
    }

    private String firstText(Element card, String... selectors) {
        for (String selector : selectors) {
            Element element = card.selectFirst(selector);
            if (element != null) {
                String text = element.hasAttr("content") ? element.attr("content") : element.text();
                if (text != null && !text.isBlank()) {
                    return text.trim();
                }
            }
        }
        return "";
    }

    private String productId(Element card, String sourceUrl) {
        String dataProductId = card.attr("data-product-id");
        if (!dataProductId.isBlank()) {
            return dataProductId;
        }
        Matcher matcher = PRODUCT_ID_PATTERN.matcher(Objects.toString(sourceUrl, ""));
        if (matcher.find()) {
            return matcher.group(1);
        }
        return Integer.toUnsignedString(Objects.hash(sourceUrl));
    }

    private String imageUrl(Element card) {
        Element image = card.selectFirst("img[src], img[data-src], img[data-lazy-src]");
        if (image == null) {
            return null;
        }
        for (String attribute : List.of("data-src", "data-lazy-src", "src")) {
            String value = image.absUrl(attribute);
            if (!value.isBlank()) {
                return value;
            }
        }
        return null;
    }

    private Map<String, String> parseSpecs(Element card) {
        Map<String, String> specs = new LinkedHashMap<>();
        for (Element row : card.select(".spec, .param, tr")) {
            String key = firstText(row, "dt", "th", ".key", ".name");
            String value = firstText(row, "dd", "td:last-child", ".value");
            if (!key.isBlank() && !value.isBlank()) {
                specs.put(specKeyNormalizer.normalize(key), value.trim());
            }
        }
        return specs;
    }

    private Optional<Integer> parseInteger(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        Matcher matcher = INTEGER_PATTERN.matcher(text);
        if (matcher.find()) {
            try {
                return Optional.of(Integer.parseInt(matcher.group()));
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private Optional<BigDecimal> parseRating(String text) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        Matcher matcher = RATING_PATTERN.matcher(text);
        if (matcher.find()) {
            String value = matcher.group().replace(',', '.');
            try {
                BigDecimal rating = new BigDecimal(value);
                if (rating.compareTo(BigDecimal.valueOf(5)) > 0) {
                    rating = rating.divide(BigDecimal.valueOf(20), 2, java.math.RoundingMode.HALF_UP);
                }
                return Optional.of(rating);
            } catch (NumberFormatException e) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private void sleepPolitely(Duration delay) throws InterruptedException {
        if (delay != null && !delay.isZero() && !delay.isNegative()) {
            Thread.sleep(delay.toMillis());
        }
    }
}
