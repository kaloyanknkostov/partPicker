package bg.kaloyan.pcpartpicker.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Entity
@Table(name = "pc_builds")
public class PcBuild {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String publicId = UUID.randomUUID().toString();

    @Column(length = 120)
    private String sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @Column(nullable = false, length = 160)
    private String name = "Нова конфигурация";

    @Column(nullable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "build", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("category asc")
    private List<BuildItem> items = new ArrayList<>();

    protected PcBuild() {
    }

    public PcBuild(String sessionId) {
        this.sessionId = sessionId;
    }

    public PcBuild(AppUser user) {
        this.user = user;
    }

    public void replaceCategory(Product product) {
        replaceCategory(product, null);
    }

    public void replaceCategory(Product product, Offer preferredOffer) {
        productFor(product.getCategory())
                .ifPresentOrElse(
                        existingProduct -> items.stream()
                                .filter(item -> item.getCategory() == product.getCategory())
                                .findFirst()
                                .ifPresent(item -> item.replaceProduct(product, preferredOffer)),
                        () -> items.add(new BuildItem(this, product.getCategory(), product, preferredOffer))
                );
        updatedAt = OffsetDateTime.now();
    }

    public void removeCategory(PartCategory category) {
        items.removeIf(item -> item.getCategory() == category);
        updatedAt = OffsetDateTime.now();
    }

    public Optional<Product> productFor(PartCategory category) {
        return items.stream()
                .filter(item -> item.getCategory() == category)
                .map(BuildItem::getProduct)
                .findFirst();
    }

    public Optional<BuildItem> itemFor(PartCategory category) {
        return items.stream()
                .filter(item -> item.getCategory() == category)
                .findFirst();
    }

    public Long getId() {
        return id;
    }

    public String getPublicId() {
        return publicId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public AppUser getUser() {
        return user;
    }

    public void setUser(AppUser user) {
        this.user = user;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public List<BuildItem> getItems() {
        return items;
    }
}
