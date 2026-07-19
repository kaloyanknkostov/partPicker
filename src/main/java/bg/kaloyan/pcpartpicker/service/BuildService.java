package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.AppUser;
import bg.kaloyan.pcpartpicker.domain.Offer;
import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.PcBuild;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.repository.OfferRepository;
import bg.kaloyan.pcpartpicker.repository.PcBuildRepository;
import bg.kaloyan.pcpartpicker.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuildService {
    private static final int MAX_BUILD_NAME_LENGTH = 160;

    private final PcBuildRepository buildRepository;
    private final ProductRepository productRepository;
    private final OfferRepository offerRepository;
    private final CompatibilityService compatibilityService;

    public BuildService(PcBuildRepository buildRepository, ProductRepository productRepository, OfferRepository offerRepository, CompatibilityService compatibilityService) {
        this.buildRepository = buildRepository;
        this.productRepository = productRepository;
        this.offerRepository = offerRepository;
        this.compatibilityService = compatibilityService;
    }

    @Transactional
    public PcBuild currentBuild(String sessionId) {
        PcBuild build = buildRepository.findFirstBySessionIdOrderByUpdatedAtDesc(sessionId)
                .orElseGet(() -> buildRepository.save(new PcBuild(sessionId)));
        build.getItems().forEach(item -> {
            item.getProduct().getSpecs().size();
            if (item.getPreferredOffer() != null) {
                item.getPreferredOffer().getMerchant().getName();
            }
        });
        return build;
    }

    @Transactional
    public PcBuild addProduct(String sessionId, Long productId) {
        PcBuild build = currentBuild(sessionId);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));
        build.replaceCategory(product);
        return buildRepository.save(build);
    }

    @Transactional
    public PcBuild addOffer(String sessionId, Long offerId) {
        PcBuild build = currentBuild(sessionId);
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new IllegalArgumentException("Offer not found: " + offerId));
        Product product = offerProduct(offer);
        product.getSpecs().size();
        build.replaceCategory(product, offer);
        return buildRepository.save(build);
    }

    @Transactional
    public PcBuild removeCategory(String sessionId, PartCategory category) {
        PcBuild build = currentBuild(sessionId);
        build.removeCategory(category);
        return buildRepository.save(build);
    }

    @Transactional
    public BuildSummary currentSummary(String sessionId) {
        return summarize(currentBuild(sessionId));
    }

    @Transactional(readOnly = true)
    public BuildSummary summaryByPublicId(String publicId) {
        return summarize(byPublicId(publicId));
    }

    private BuildSummary summarize(PcBuild build) {
        build.getItems().forEach(item -> {
            item.getProduct().getSpecs().size();
            item.getProduct().getOffers().size();
            if (item.getPreferredOffer() != null) {
                item.getPreferredOffer().getMerchant().getName();
            }
        });
        Long totalBgn = build.getItems().stream()
                .map(bg.kaloyan.pcpartpicker.domain.BuildItem::priceBgnMinor)
                .filter(price -> price != null && price > 0)
                .reduce(0L, Long::sum);
        Long totalEur = build.getItems().stream()
                .map(bg.kaloyan.pcpartpicker.domain.BuildItem::priceEurMinor)
                .filter(price -> price != null && price > 0)
                .reduce(0L, Long::sum);
        return new BuildSummary(build, totalBgn, totalEur,
                compatibilityService.inspect(build),
                compatibilityService.estimatePower(build));
    }

    @Transactional(readOnly = true)
    public PcBuild byPublicId(String publicId) {
        return buildRepository.findByPublicId(publicId)
                .orElseThrow(() -> new IllegalArgumentException("Build not found: " + publicId));
    }

    @Transactional(readOnly = true)
    public List<BuildSummary> userBuilds(Long userId) {
        return buildRepository.findByUserIdOrderByUpdatedAtDesc(userId)
                .stream()
                .map(this::summarize)
                .toList();
    }

    @Transactional
    public void saveCurrentBuildForUser(String sessionId, AppUser user, String buildName) {
        String cleanName = cleanBuildName(buildName);
        PcBuild sessionBuild = currentBuild(sessionId);
        // Create a new named build for the user, copying the items
        PcBuild savedBuild = new PcBuild(user);
        savedBuild.setName(cleanName);
        for (var item : sessionBuild.getItems()) {
            savedBuild.replaceCategory(item.getProduct(), item.getPreferredOffer());
        }
        buildRepository.save(savedBuild);
    }

    @Transactional
    public void deleteUserBuild(Long userId, String publicId) {
        PcBuild build = buildRepository.findByPublicId(publicId)
                .orElseThrow(() -> new IllegalArgumentException("Build not found"));
        if (build.getUser() == null || !build.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Not your build");
        }
        buildRepository.delete(build);
    }

    @Transactional
    public void loadBuildToSession(Long userId, String publicId, String sessionId) {
        PcBuild savedBuild = buildRepository.findByPublicId(publicId)
                .orElseThrow(() -> new IllegalArgumentException("Build not found"));
        if (savedBuild.getUser() == null || !savedBuild.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException("Not your build");
        }
        PcBuild sessionBuild = currentBuild(sessionId);
        // Clear current session build and copy saved items
        for (var cat : bg.kaloyan.pcpartpicker.domain.PartCategory.values()) {
            sessionBuild.removeCategory(cat);
        }
        for (var item : savedBuild.getItems()) {
            sessionBuild.replaceCategory(item.getProduct(), item.getPreferredOffer());
        }
        sessionBuild.setName(savedBuild.getName());
        buildRepository.save(sessionBuild);
    }

    private String cleanBuildName(String buildName) {
        if (buildName == null || buildName.isBlank()) {
            return "Saved Build";
        }
        String cleanName = buildName.trim();
        if (cleanName.length() > MAX_BUILD_NAME_LENGTH) {
            throw new IllegalArgumentException("Build name must be " + MAX_BUILD_NAME_LENGTH + " characters or fewer");
        }
        return cleanName;
    }

    private Product offerProduct(Offer offer) {
        Product product = offer.getProduct();
        product.getOffers().size();
        return product;
    }
}
