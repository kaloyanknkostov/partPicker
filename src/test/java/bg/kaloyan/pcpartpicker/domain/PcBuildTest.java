package bg.kaloyan.pcpartpicker.domain;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PcBuildTest {

    @Test
    void replacingCategoryUpdatesExistingBuildItem() {
        PcBuild build = new PcBuild("session");
        Product firstCpu = product("AMD Ryzen 5 7600");
        Product secondCpu = product("AMD Ryzen 7 7800X3D");

        build.replaceCategory(firstCpu);
        build.replaceCategory(secondCpu);

        assertThat(build.getItems()).hasSize(1);
        assertThat(build.productFor(PartCategory.CPU)).contains(secondCpu);
    }

    @Test
    void replacingCategoryWithOfferKeepsPreferredStorePrice() {
        PcBuild build = new PcBuild("session");
        Product cpu = product("AMD Ryzen 5 7600");
        Offer offer = new Offer(
                new Merchant(SourceType.PAZARUVAJ, "Pazaruvaj", "https://www.pazaruvaj.com"),
                cpu.getName(),
                39999L,
                20451L,
                "available",
                null,
                "https://www.pazaruvaj.com/cpu"
        );
        cpu.replaceOffers(List.of(offer));

        build.replaceCategory(cpu, offer);

        BuildItem item = build.itemFor(PartCategory.CPU).orElseThrow();
        assertThat(item.getPreferredOffer()).isSameAs(offer);
        assertThat(item.priceBgnMinor()).isEqualTo(39999L);
        assertThat(item.priceEurMinor()).isEqualTo(20451L);
    }

    private Product product(String name) {
        Product product = new Product(PartCategory.CPU, name, SourceType.SEED, name.replaceAll("\\s+", "-").toLowerCase());
        product.updateCatalogData(name, "AMD", name, null, null, null, null, OffsetDateTime.now());
        return product;
    }
}
