package bg.kaloyan.pcpartpicker.service;

import bg.kaloyan.pcpartpicker.domain.PartCategory;
import bg.kaloyan.pcpartpicker.domain.PcBuild;
import bg.kaloyan.pcpartpicker.domain.Product;
import bg.kaloyan.pcpartpicker.domain.SourceType;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class CompatibilityServiceTest {

    private final CompatibilityService compatibilityService = new CompatibilityService();

    // ── CPU ↔ Motherboard socket tests ────────────────────────────────

    @Test
    void warnsWhenCpuAndMotherboardSocketsDiffer() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CPU, "AMD Ryzen", Map.of("socket", "AM5")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "Intel board", Map.of("socket", "LGA1700", "memory_type", "DDR5")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).contains("Сокетът");
                });
    }

    @Test
    void noWarningWhenSocketsMatch() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CPU, "AMD Ryzen 7 7700", Map.of("socket", "AM5", "tdp_watts", "65")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "MSI B650", Map.of("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX")));

        assertThat(compatibilityService.inspect(build))
                .noneSatisfy(issue -> assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING));
    }

    @Test
    void socketMatchingIsNormalizedIgnoringSpaces() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CPU, "Intel i5", Map.of("socket", "LGA 1700")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "Board", Map.of("socket", "LGA1700", "memory_type", "DDR5")));

        assertThat(compatibilityService.inspect(build))
                .noneSatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("сокет");
                });
    }

    // ── RAM ↔ Motherboard memory type tests ───────────────────────────

    @Test
    void warnsWhenRamTypeDoesNotMatchMotherboard() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.RAM, "DDR4 RAM", Map.of("memory_type", "DDR4")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "DDR5 Board", Map.of("socket", "AM5", "memory_type", "DDR5")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).contains("DDR");
                });
    }

    @Test
    void noWarningWhenRamTypeMatchesMotherboard() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.RAM, "DDR5 RAM", Map.of("memory_type", "DDR5")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "DDR5 Board", Map.of("socket", "AM5", "memory_type", "DDR5")));

        assertThat(compatibilityService.inspect(build))
                .noneSatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("ram");
                });
    }

    // ── Case ↔ Motherboard form factor tests ──────────────────────────

    @Test
    void warnsWhenCaseDoesNotSupportFormFactor() {
        PcBuild build = new PcBuild("session");
        // Case only supports Mini-ITX, motherboard is ATX
        build.replaceCategory(product(PartCategory.CASE, "ITX Case", Map.of("motherboard_support", "Mini-ITX")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "ATX Board", Map.of("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).contains("Кутията");
                });
    }

    @Test
    void noWarningWhenCaseSupportsFormFactor() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CASE, "Mid Tower", Map.of("motherboard_support", "ATX, Micro-ATX, Mini-ITX")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "Micro-ATX Board", Map.of("socket", "AM5", "memory_type", "DDR5", "form_factor", "Micro-ATX")));

        assertThat(compatibilityService.inspect(build))
                .noneSatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("кутия");
                });
    }

    @Test
    void microAtxFormFactorDoesNotFalselyMatchAtxSubstring() {
        // This was a bug in the old implementation: containsToken("atx") matched "micro-atx"
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CASE, "mATX Case", Map.of("motherboard_support", "Micro-ATX, Mini-ITX")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "ATX Board", Map.of("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).contains("Кутията");
                });
    }

    // ── Cooler ↔ CPU socket tests ─────────────────────────────────────

    @Test
    void warnsWhenCoolerDoesNotSupportCpuSocket() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CPU, "Intel CPU", Map.of("socket", "LGA1851")));
        build.replaceCategory(product(PartCategory.COOLER, "Old Cooler", Map.of("supported_sockets", "AM4, LGA1200")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).contains("Охлаждането");
                });
    }

    @Test
    void noWarningWhenCoolerSupportsCpuSocket() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CPU, "AMD CPU", Map.of("socket", "AM5")));
        build.replaceCategory(product(PartCategory.COOLER, "Good Cooler", Map.of("supported_sockets", "AM5, AM4, LGA1700, LGA1200")));

        assertThat(compatibilityService.inspect(build))
                .noneSatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("охлаждане");
                });
    }

    // ── PSU wattage tests ─────────────────────────────────────────────

    @Test
    void warnsWhenPowerSupplyIsBelowGpuRecommendation() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.PSU, "550W PSU", Map.of("wattage", "550")));
        build.replaceCategory(product(PartCategory.GPU, "RX 7800 XT", Map.of("recommended_psu_watts", "700", "tdp_watts", "263")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("захранването");
                });
    }

    @Test
    void noWarningWhenPsuIsAdequate() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.PSU, "850W PSU", Map.of("wattage", "850")));
        build.replaceCategory(product(PartCategory.GPU, "RTX 4060", Map.of("recommended_psu_watts", "550", "tdp_watts", "115")));
        build.replaceCategory(product(PartCategory.CPU, "Ryzen 5", Map.of("socket", "AM5", "tdp_watts", "65")));

        assertThat(compatibilityService.inspect(build))
                .noneSatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("захранването");
                });
    }

    @Test
    void suggestsHeadroomWhenPsuIsJustEnough() {
        PcBuild build = new PcBuild("session");
        // 550W PSU, GPU needs 550 recommended
        build.replaceCategory(product(PartCategory.PSU, "550W PSU", Map.of("wattage", "550")));
        build.replaceCategory(product(PartCategory.GPU, "RTX 4060", Map.of("recommended_psu_watts", "550", "tdp_watts", "115")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    // Should be UNKNOWN (suggestion), not WARNING (error)
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.UNKNOWN);
                    assertThat(issue.message()).contains("запас");
                });
    }

    // ── RAM speed & capacity limit tests ──────────────────────────────

    @Test
    void warnsWhenRamSpeedExceedsMotherboardLimit() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.RAM, "DDR5-8000 RAM", Map.of("memory_type", "DDR5", "speed_mhz", "8000")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "Motherboard max 6400", Map.of("socket", "AM5", "memory_type", "DDR5", "max_memory_speed_mhz", "6400")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.UNKNOWN);
                    assertThat(issue.message()).containsIgnoringCase("по-бърза от поддържаната");
                });
    }

    @Test
    void warnsWhenRamCapacityExceedsMotherboardLimit() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.RAM, "64GB RAM", Map.of("memory_type", "DDR5", "capacity", "64GB")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "Motherboard max 32", Map.of("socket", "AM5", "memory_type", "DDR5", "max_memory_gb", "32")));

        assertThat(compatibilityService.inspect(build))
                .anySatisfy(issue -> {
                    assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.WARNING);
                    assertThat(issue.message()).containsIgnoringCase("надвишава максималния капацитет");
                });
    }

    // ── Full compatible build test ────────────────────────────────────

    @Test
    void fullCompatibleBuildReportsOk() {
        PcBuild build = new PcBuild("session");
        build.replaceCategory(product(PartCategory.CPU, "AMD Ryzen 7 7700", Map.of("socket", "AM5", "tdp_watts", "65")));
        build.replaceCategory(product(PartCategory.MOTHERBOARD, "MSI B650", Map.of("socket", "AM5", "memory_type", "DDR5", "form_factor", "ATX")));
        build.replaceCategory(product(PartCategory.RAM, "Kingston DDR5", Map.of("memory_type", "DDR5")));
        build.replaceCategory(product(PartCategory.GPU, "RTX 4060", Map.of("tdp_watts", "115", "recommended_psu_watts", "550")));
        build.replaceCategory(product(PartCategory.PSU, "850W PSU", Map.of("wattage", "850")));
        build.replaceCategory(product(PartCategory.CASE, "Mid Tower", Map.of("motherboard_support", "ATX, Micro-ATX, Mini-ITX")));
        build.replaceCategory(product(PartCategory.COOLER, "Good Cooler", Map.of("supported_sockets", "AM5, AM4, LGA1700")));

        var issues = compatibilityService.inspect(build);
        assertThat(issues)
                .hasSize(1)
                .allSatisfy(issue -> assertThat(issue.severity()).isEqualTo(CompatibilitySeverity.OK));
    }

    // ── Helper ────────────────────────────────────────────────────────

    private Product product(PartCategory category, String name, Map<String, String> specs) {
        Product product = new Product(category, name, SourceType.SEED, "test-" + category.name() + "-" + name.hashCode());
        product.updateCatalogData(name, null, null, null, category.placeholderImage(), null, null, java.time.OffsetDateTime.now());
        product.replaceSpecs(specs);
        return product;
    }
}
