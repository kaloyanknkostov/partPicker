package bg.kaloyan.pcpartpicker.domain;

import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;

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

    private Product product(String name) {
        Product product = new Product(PartCategory.CPU, name, SourceType.SEED, name.replaceAll("\\s+", "-").toLowerCase());
        product.updateCatalogData(name, "AMD", name, null, null, null, null, OffsetDateTime.now());
        return product;
    }
}
