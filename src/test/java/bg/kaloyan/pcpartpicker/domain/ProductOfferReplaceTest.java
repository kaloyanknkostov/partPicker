package bg.kaloyan.pcpartpicker.domain;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProductOfferReplaceTest {

    @Test
    void replaceOffersUpdatesMatchingMerchantInPlace() throws Exception {
        Merchant merchant = new Merchant(SourceType.SEED, "JAR Computers", "https://www.jarcomputers.com");
        setId(merchant, 11L);

        Product product = new Product(PartCategory.CPU, "AMD Ryzen 5 7600", SourceType.SEED, "seed-cpu");
        product.updateCatalogData("AMD Ryzen 5 7600", "AMD", "7600", null, null, null, null, OffsetDateTime.now());

        Offer original = new Offer(merchant, "old title", 10000L, 5000L, "old", null, "https://example.com/old");
        setId(original, 8546L);
        product.replaceOffers(List.of(original));

        Offer replacement = new Offer(merchant, "new title", 12000L, 6000L, "наличен", "доставка", "https://example.com/new");
        product.replaceOffers(List.of(replacement));

        assertThat(product.getOffers()).hasSize(1);
        Offer kept = product.getOffers().getFirst();
        assertThat(kept.getId()).isEqualTo(8546L);
        assertThat(kept.getTitle()).isEqualTo("new title");
        assertThat(kept.getPriceBgnMinor()).isEqualTo(12000L);
        assertThat(kept.getPriceEurMinor()).isEqualTo(6000L);
        assertThat(kept.getAvailability()).isEqualTo("наличен");
        assertThat(product.getLowestPriceBgnMinor()).isEqualTo(12000L);
    }

    private static void setId(Object entity, Long id) throws Exception {
        Field field = entity.getClass().getDeclaredField("id");
        field.setAccessible(true);
        field.set(entity, id);
    }
}
