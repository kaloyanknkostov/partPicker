package bg.kaloyan.pcpartpicker.importing;

import bg.kaloyan.pcpartpicker.domain.ImportRun;
import bg.kaloyan.pcpartpicker.domain.ImportStatus;
import bg.kaloyan.pcpartpicker.domain.Merchant;
import bg.kaloyan.pcpartpicker.domain.Offer;
import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.PriceSnapshot;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import bg.kaloyan.pcpartpicker.repository.ImportRunRepository;
import bg.kaloyan.pcpartpicker.repository.MerchantRepository;
import bg.kaloyan.pcpartpicker.repository.PriceSnapshotRepository;
import bg.kaloyan.pcpartpicker.repository.ProductRepository;
import bg.kaloyan.pcpartpicker.service.UrlPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.OffsetDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class ImportService {
    private static final Logger log = LoggerFactory.getLogger(ImportService.class);

    private final Map<SourceType, SourceAdapter> adapters = new EnumMap<>(SourceType.class);
    private final ImportRunRepository importRunRepository;
    private final ProductRepository productRepository;
    private final MerchantRepository merchantRepository;
    private final PriceSnapshotRepository priceSnapshotRepository;
    private final TransactionTemplate transactionTemplate;

    public ImportService(
            List<SourceAdapter> sourceAdapters,
            ImportRunRepository importRunRepository,
            ProductRepository productRepository,
            MerchantRepository merchantRepository,
            PriceSnapshotRepository priceSnapshotRepository,
            TransactionTemplate transactionTemplate
    ) {
        sourceAdapters.forEach(adapter -> adapters.put(adapter.sourceType(), adapter));
        this.importRunRepository = importRunRepository;
        this.productRepository = productRepository;
        this.merchantRepository = merchantRepository;
        this.priceSnapshotRepository = priceSnapshotRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public ImportRun runImport(SourceType source, PartCategory category, int limit) {
        SourceAdapter adapter = adapters.get(source);
        if (adapter == null) {
            throw new IllegalArgumentException("No adapter registered for " + source);
        }

        ImportRun run = importRunRepository.save(new ImportRun(source, category, limit));
        try {
            List<ExternalProductCandidate> candidates = adapter.fetchProducts(category, limit);
            ImportResult result = upsertCandidates(candidates);
            ImportStatus status = result.failed() > 0 ? ImportStatus.PARTIAL : ImportStatus.SUCCESS;
            String message = candidates.isEmpty()
                    ? "No products returned. Source may be protected or category URL may need updating."
                    : "Imported " + result.processed() + " products.";
            run.finish(status, result.processed(), result.created(), result.updated(), result.failed(), message);
        } catch (Exception exception) {
            run.finish(ImportStatus.FAILED, 0, 0, 0, 1, exception.getMessage());
        }
        return importRunRepository.save(run);
    }

    public ImportResult upsertCandidates(List<ExternalProductCandidate> candidates) {
        int processed = 0;
        int created = 0;
        int updated = 0;
        int failed = 0;
        for (ExternalProductCandidate candidate : candidates) {
            try {
                Boolean wasCreated = transactionTemplate.execute(status -> upsertCandidate(candidate));
                processed++;
                if (Boolean.TRUE.equals(wasCreated)) {
                    created++;
                } else {
                    updated++;
                }
            } catch (RuntimeException exception) {
                log.error("Failed to import product candidate: {}", candidate.name(), exception);
                failed++;
            }
        }
        return new ImportResult(processed, created, updated, failed);
    }

    private boolean upsertCandidate(ExternalProductCandidate candidate) {
        Product product = productRepository.findBySourceAndSourceProductId(candidate.source(), candidate.sourceProductId())
                .orElseGet(() -> new Product(candidate.category(), candidate.name(), candidate.source(), candidate.sourceProductId()));
        boolean created = product.getId() == null;
        OffsetDateTime importedAt = OffsetDateTime.now();
        product.updateCatalogData(
                candidate.name(),
                candidate.manufacturer(),
                candidate.model(),
                safeUrl(candidate.sourceUrl()),
                safeUrl(candidate.imageUrl()),
                candidate.rating(),
                candidate.shopCount(),
                importedAt
        );
        product.replaceSpecs(candidate.specs() == null ? Map.of() : candidate.specs());
        List<ExternalOfferCandidate> offers = candidate.offers() == null ? List.of() : candidate.offers();
        product.replaceOffers(offers.stream()
                .map(offer -> toOffer(candidate.source(), offer))
                .toList());
        if (candidate.priceBgnMinor() != null && product.getOffers().isEmpty()) {
            Merchant merchant = merchant(candidate.source(), candidate.source().label(), safeUrl(candidate.sourceUrl()));
            product.replaceOffers(List.of(new Offer(merchant, candidate.name(), candidate.priceBgnMinor(), candidate.priceEurMinor(), "импортирана цена", null, safeUrl(candidate.sourceUrl()))));
        }
        product = productRepository.save(product);
        if (product.getLowestPriceBgnMinor() != null || product.getLowestPriceEurMinor() != null) {
            priceSnapshotRepository.save(new PriceSnapshot(product, candidate.source(), product.getLowestPriceBgnMinor(), product.getLowestPriceEurMinor()));
        }
        return created;
    }

    private Offer toOffer(SourceType source, ExternalOfferCandidate candidate) {
        String merchantName = candidate.merchantName() == null || candidate.merchantName().isBlank() ? source.label() : candidate.merchantName();
        Merchant merchant = merchant(source, merchantName, safeUrl(candidate.merchantUrl()));
        return new Offer(merchant, candidate.title(), candidate.priceBgnMinor(), candidate.priceEurMinor(), candidate.availability(), candidate.deliveryInfo(), safeUrl(candidate.offerUrl()));
    }

    private Merchant merchant(SourceType source, String name, String websiteUrl) {
        return merchantRepository.findBySourceAndName(source, name)
                .map(existing -> {
                    existing.updateWebsiteUrl(websiteUrl);
                    return existing;
                })
                .orElseGet(() -> merchantRepository.save(new Merchant(source, name, websiteUrl)));
    }

    public List<ImportRun> recentRuns() {
        return importRunRepository.findTop20ByOrderByStartedAtDesc();
    }

    private String safeUrl(String url) {
        return UrlPolicy.safeHttpUrl(url).orElse(null);
    }
}
